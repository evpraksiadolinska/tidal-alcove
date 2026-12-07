package com.Bidcofa6.Dabnez.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.domain.model.RouteOutcome
import com.Bidcofa6.Dabnez.domain.repository.LevelRepository
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import com.Bidcofa6.Dabnez.domain.repository.SettingsRepository
import com.Bidcofa6.Dabnez.domain.usecase.EvaluateDriftUseCase
import com.Bidcofa6.Dabnez.domain.usecase.GenerateLevelUseCase
import com.Bidcofa6.Dabnez.domain.usecase.TideHintUseCase
import com.Bidcofa6.Dabnez.domain.usecase.TraceCurrentUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val levelRepository: LevelRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateLevel: GenerateLevelUseCase,
    private val traceCurrent: TraceCurrentUseCase,
    private val evaluateDrift: EvaluateDriftUseCase,
    private val tideHint: TideHintUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private var board: BoardState? = null
    private var releaseJob: Job? = null
    private var bannerJob: Job? = null
    private var loadedLevel = -1
    private var loadedAttempt = -1

    fun startDrift(levelIndex: Int, attempt: Int) {
        if (loadedLevel == levelIndex && loadedAttempt == attempt) {
            _state.update { it.copy(paused = false) }
            return
        }
        loadedLevel = levelIndex
        loadedAttempt = attempt
        releaseJob?.cancel()
        _state.value = GameUiState(phase = GamePhase.LOADING)
        viewModelScope.launch {
            val spec = levelRepository.spec(levelIndex)
            val settings = settingsRepository.load()
            val progress = progressRepository.load()
            progressRepository.rememberLevel(levelIndex)
            val generated = withContext(Dispatchers.Default) {
                var produced: BoardState? = null
                var tries = 0
                while (produced == null && tries < GameConfig.GENERATION_ATTEMPTS) {
                    produced = generateLevel(spec, attempt * GameConfig.GENERATION_ATTEMPTS + tries)
                    tries++
                }
                produced ?: levelRepository.fallback(spec)
            }
            board = generated
            val par = generated.plans.size
            _state.value = GameUiState(
                phase = GamePhase.IDLE,
                levelIndex = spec.index,
                levelNameRes = spec.nameRes,
                gyre = spec.gyre,
                seed = generated.seed,
                tiles = generated.tiles,
                fish = generated.fish,
                trace = traceCurrent(generated.tiles),
                par = par,
                pellets = par + 2,
                releases = 0,
                refundsLeft = GameConfig.MAX_GYRE_REFUNDS,
                settings = settings,
                tutorialVisible = !progress.tutorialSeen,
                tutorialStep = 0
            )
        }
    }

    fun rotateTile(cell: Int) {
        val current = _state.value
        if (!current.ready) return
        val tile = current.tiles.getOrNull(cell) ?: return
        if (!tile.rotatable) return
        val tiles = current.tiles.toMutableList()
        tiles[cell] = tile.copy(turns = tile.turns + 1)
        _state.update {
            it.copy(
                tiles = tiles,
                trace = traceCurrent(tiles),
                hintCell = null,
                banner = BannerKind.NONE
            )
        }
    }

    fun dropPellet() {
        val current = _state.value
        if (!current.canDrop) return
        val route = current.trace
        val stepMs = if (current.settings.slowPellet) {
            GameConfig.PELLET_STEP_SLOW_MS
        } else {
            GameConfig.PELLET_STEP_MS
        }
        releaseJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    phase = GamePhase.RELEASING,
                    pellets = it.pellets - 1,
                    releases = it.releases + 1,
                    banner = BannerKind.NONE,
                    hintCell = null
                )
            }
            val laps = if (route.outcome == RouteOutcome.GYRE) 2 else 1
            for (lap in 0 until laps) {
                val from = if (lap == 0) 0 else route.loopStart.coerceAtLeast(0)
                for (index in from until route.steps.size) {
                    _state.update { it.copy(pelletIndex = index) }
                    sweep(route.steps[index].cell)
                    delay(stepMs)
                }
            }
            _state.update { it.copy(pelletIndex = -1, phase = GamePhase.RESOLVING) }
            when (route.outcome) {
                RouteOutcome.GYRE -> {
                    val refunds = _state.value.refundsLeft
                    if (refunds > 0) {
                        _state.update {
                            it.copy(
                                pellets = it.pellets + 1,
                                refundsLeft = refunds - 1,
                                banner = BannerKind.GYRE
                            )
                        }
                    }
                }
                RouteOutcome.DEAD_END -> {
                    _state.update { it.copy(banner = BannerKind.LOST) }
                    delay(GameConfig.DEAD_END_MS)
                }
                RouteOutcome.COMPLETE -> Unit
            }
            settle()
        }
    }

    fun useHint() {
        val current = _state.value
        if (!current.canHint) return
        val source = board ?: return
        val cell = tideHint(source, current.tiles, current.fish) ?: return
        _state.update { it.copy(pellets = it.pellets - 1, hintCell = cell) }
        viewModelScope.launch {
            delay(GameConfig.HINT_FLASH_MS)
            _state.update { if (it.hintCell == cell) it.copy(hintCell = null) else it }
        }
    }

    fun resetCurrents() {
        val source = board ?: return
        val current = _state.value
        if (!current.ready) return
        val tiles = current.tiles.mapIndexed { index, tile ->
            if (tile.rotatable) tile.copy(turns = source.tiles[index].turns) else tile
        }
        _state.update {
            it.copy(
                tiles = tiles,
                trace = traceCurrent(tiles),
                hintCell = null,
                banner = BannerKind.NONE
            )
        }
    }

    fun setPaused(value: Boolean) {
        _state.update { it.copy(paused = value) }
    }

    fun pause() {
        releaseJob?.cancel()
        _state.update {
            if (it.phase == GamePhase.RELEASING) {
                it.copy(phase = GamePhase.IDLE, pelletIndex = -1, paused = true)
            } else {
                it.copy(paused = true)
            }
        }
    }

    fun advanceTutorial() {
        val current = _state.value
        if (!current.tutorialVisible) return
        if (current.tutorialStep >= TUTORIAL_STEPS - 1) {
            dismissTutorial()
        } else {
            _state.update { it.copy(tutorialStep = it.tutorialStep + 1) }
        }
    }

    fun dismissTutorial() {
        _state.update { it.copy(tutorialVisible = false) }
        viewModelScope.launch { progressRepository.markTutorialSeen() }
    }

    private fun sweep(cell: Int) {
        _state.update { current ->
            val fish = current.fish.map {
                if (it.cell == cell && !it.fed) it.copy(fed = true) else it
            }
            val tile = current.tiles.getOrNull(cell)
            val tiles = if (tile != null && tile.frozen) {
                current.tiles.toMutableList().also { it[cell] = tile.copy(frozen = false) }
            } else {
                current.tiles
            }
            current.copy(fish = fish, tiles = tiles)
        }
    }

    private suspend fun settle() {
        val current = _state.value
        when {
            current.fishTotal > 0 && current.fishFed >= current.fishTotal -> {
                delay(GameConfig.WIN_CELEBRATION_MS)
                complete(true)
            }
            current.pellets <= 0 -> {
                delay(GameConfig.LOSE_DIMOUT_MS)
                complete(false)
            }
            else -> {
                _state.update { it.copy(phase = GamePhase.IDLE, trace = traceCurrent(it.tiles)) }
                scheduleBannerClear()
            }
        }
    }

    private fun scheduleBannerClear() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(GameConfig.BANNER_HOLD_MS)
            _state.update { it.copy(banner = BannerKind.NONE) }
        }
    }

    private suspend fun complete(won: Boolean) {
        val current = _state.value
        val marks = evaluateDrift(won, current.releases, current.par)
        val playedAttempt = loadedAttempt.coerceAtLeast(0)
        val result = DriftResult(
            levelIndex = current.levelIndex,
            attempt = playedAttempt,
            won = won,
            releases = current.releases,
            par = current.par,
            fishFed = current.fishFed,
            fishTotal = current.fishTotal,
            marks = marks
        )
        progressRepository.record(result)
        loadedLevel = -1
        loadedAttempt = -1
        eventChannel.send(GameEvent.Finished(result))
    }

    companion object {
        const val TUTORIAL_STEPS = 3
    }
}
