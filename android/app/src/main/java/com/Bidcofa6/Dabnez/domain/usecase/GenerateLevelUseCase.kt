package com.Bidcofa6.Dabnez.domain.usecase

import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.Depth
import com.Bidcofa6.Dabnez.domain.model.Direction
import com.Bidcofa6.Dabnez.domain.model.FishMarker
import com.Bidcofa6.Dabnez.domain.model.LevelSpec
import com.Bidcofa6.Dabnez.domain.model.RouteOutcome
import com.Bidcofa6.Dabnez.domain.model.RoutePlan
import com.Bidcofa6.Dabnez.domain.model.Tile
import com.Bidcofa6.Dabnez.domain.model.TileMath
import com.Bidcofa6.Dabnez.domain.model.TileType
import kotlin.random.Random

private const val CARVE_BUDGET = 9000
private const val CARVE_RETRIES = 10
private const val CARVE_PASSES = 10
private const val MAX_PATH = 18
private const val MIN_PATH = 6

private data class CarveStep(
    val cell: Int,
    val col: Int,
    val row: Int,
    val incoming: Direction,
    val outgoing: Direction?
)

class GenerateLevelUseCase(private val trace: TraceCurrentUseCase) {

    operator fun invoke(spec: LevelSpec, attempt: Int): BoardState? {
        val seed = spec.index.toLong() * 7919L xor (attempt.toLong() + 1L) * 104729L
        val rng = Random(seed)
        val cols = GameConfig.COLS
        val rows = GameConfig.ROWS
        val surface = GameConfig.SURFACE_ROWS

        val intakeRow = 1 + rng.nextInt(surface - 1)
        val outletRow = rng.nextInt(surface)
        val intakeCell = intakeRow * cols
        val outletCell = outletRow * cols + (cols - 1)

        var shapes = HashMap<Int, Boolean>()
        var shafts = HashMap<Int, TileType>()
        var paths: List<List<CarveStep>> = emptyList()

        for (pass in 0 until CARVE_PASSES) {
            val passShapes = HashMap<Int, Boolean>()
            val passShafts = HashMap<Int, TileType>()
            val globalUsed = HashSet<Int>()
            val passPaths = ArrayList<List<CarveStep>>()
            for (routeIndex in 0 until spec.par) {
                var chosen: List<CarveStep>? = null
                var tries = 0
                while (chosen == null && tries < CARVE_RETRIES) {
                    tries++
                    val localShapes = HashMap<Int, Boolean>()
                    val localShafts = HashMap<Int, TileType>()
                    val path = ArrayList<CarveStep>()
                    path.add(CarveStep(intakeCell, 0, intakeRow, Direction.WEST, Direction.EAST))
                    val used = HashSet<Int>()
                    used.add(intakeCell)
                    val carver = Carver(
                        rng = rng,
                        cols = cols,
                        rows = rows,
                        surface = surface,
                        intakeCell = intakeCell,
                        outletCell = outletCell,
                        shapes = passShapes,
                        shafts = passShafts,
                        globalUsed = globalUsed,
                        localShapes = localShapes,
                        localShafts = localShafts,
                        requireDeep = spec.requireDeep && routeIndex == 0
                    )
                    if (!carver.walk(0, intakeRow, Direction.EAST, path, used)) continue
                    val fresh = path.any {
                        it.cell !in globalUsed && it.cell != intakeCell && it.cell != outletCell
                    }
                    if (routeIndex > 0 && !fresh) continue
                    passShapes.putAll(localShapes)
                    passShafts.putAll(localShafts)
                    chosen = path
                }
                if (chosen == null) break
                globalUsed.addAll(chosen.map { it.cell })
                passPaths.add(chosen)
            }
            if (passPaths.size > paths.size) {
                paths = passPaths
                shapes = passShapes
                shafts = passShafts
            }
            if (paths.size >= spec.par) break
        }

        if (paths.isEmpty()) return null

        val types = arrayOfNulls<TileType>(cols * rows)
        types[intakeCell] = TileType.INTAKE
        types[outletCell] = TileType.OUTLET
        shafts.forEach { (cell, type) -> types[cell] = type }
        shapes.forEach { (cell, elbow) ->
            if (types[cell] == null) types[cell] = if (elbow) TileType.ELBOW else TileType.STRAIGHT
        }
        for (cell in types.indices) {
            if (types[cell] != null) continue
            types[cell] = when {
                rng.nextInt(100) < 12 -> TileType.ICE_BLOCK
                rng.nextBoolean() -> TileType.STRAIGHT
                else -> TileType.ELBOW
            }
        }

        val plans = paths.map { path ->
            val turns = HashMap<Int, Int>()
            path.forEach { step ->
                val type = types[step.cell]
                val out = step.outgoing
                if (out != null && (type == TileType.STRAIGHT || type == TileType.ELBOW)) {
                    turns[step.cell] = TileMath.turnsFor(type, step.incoming, out)
                }
            }
            RoutePlan(turns = turns, cells = path.map { it.cell })
        }

        val fishCells = pickFish(spec, paths, types, plans, rng, intakeCell, outletCell, cols)
        if (fishCells.isEmpty()) return null

        val frozenCells = pickFrozen(spec, paths.first(), types, fishCells, rng)

        val tiles = (0 until cols * rows).map { cell ->
            val col = cell % cols
            val row = cell / cols
            val type = types[cell] ?: TileType.STRAIGHT
            val planned = plans.firstNotNullOfOrNull { it.turns[cell] }
            val frozen = cell in frozenCells
            val turns = when {
                type != TileType.STRAIGHT && type != TileType.ELBOW -> 0
                frozen -> plans.first().turns[cell] ?: 0
                planned != null && type == TileType.STRAIGHT -> planned + 1
                planned != null -> planned + 1 + rng.nextInt(3)
                else -> rng.nextInt(4)
            }
            Tile(
                cell = cell,
                col = col,
                row = row,
                type = type,
                turns = turns,
                frozen = frozen,
                port = when (cell) {
                    intakeCell -> Direction.EAST
                    outletCell -> Direction.WEST
                    else -> Direction.EAST
                }
            )
        }

        val covered = HashSet<Int>()
        plans.forEach { plan ->
            val probe = tiles.map { tile ->
                val wanted = plan.turns[tile.cell]
                if (wanted != null) tile.copy(turns = wanted, frozen = false) else tile
            }
            val result = trace(probe)
            if (result.outcome == RouteOutcome.DEAD_END) return null
            covered.addAll(result.cells)
        }
        if (!covered.containsAll(fishCells)) return null

        val fish = fishCells.sorted().map { cell ->
            FishMarker(
                cell = cell,
                depth = if (cell / cols >= surface) Depth.DEEP else Depth.SURFACE
            )
        }

        return BoardState(
            tiles = tiles,
            fish = fish,
            seed = seed,
            attempt = attempt,
            plans = plans
        )
    }

    private fun pickFish(
        spec: LevelSpec,
        paths: List<List<CarveStep>>,
        types: Array<TileType?>,
        plans: List<RoutePlan>,
        rng: Random,
        intakeCell: Int,
        outletCell: Int,
        cols: Int
    ): Set<Int> {
        fun eligible(cell: Int): Boolean {
            if (cell == intakeCell || cell == outletCell) return false
            val type = types[cell]
            return type == TileType.STRAIGHT || type == TileType.ELBOW
        }

        val perRoute = paths.map { path -> path.map { it.cell }.filter { eligible(it) } }
        val chosen = LinkedHashSet<Int>()
        perRoute.forEachIndexed { index, cells ->
            val others = perRoute.filterIndexed { other, _ -> other != index }.flatten().toSet()
            val exclusive = cells.filter { it !in others && it !in chosen }
            val source = if (exclusive.isNotEmpty()) exclusive else cells.filter { it !in chosen }
            if (source.isNotEmpty()) chosen.add(source[rng.nextInt(source.size)])
        }
        if (chosen.size < plans.size) return emptySet()

        val pool = perRoute.flatten().distinct().filter { it !in chosen }.shuffled(rng)
        if (spec.requireDeep && chosen.none { it / cols >= GameConfig.SURFACE_ROWS }) {
            val deep = pool.firstOrNull { it / cols >= GameConfig.SURFACE_ROWS } ?: return emptySet()
            chosen.add(deep)
        }
        for (cell in pool) {
            if (chosen.size >= spec.fishCount) break
            chosen.add(cell)
        }
        return if (chosen.size < plans.size) emptySet() else chosen
    }

    private fun pickFrozen(
        spec: LevelSpec,
        firstPath: List<CarveStep>,
        types: Array<TileType?>,
        fishCells: Set<Int>,
        rng: Random
    ): Set<Int> {
        if (spec.iceCount <= 0) return emptySet()
        val candidates = firstPath
            .drop(2)
            .map { it.cell }
            .filter { it !in fishCells }
            .filter { types[it] == TileType.STRAIGHT || types[it] == TileType.ELBOW }
            .shuffled(rng)
        return candidates.take(spec.iceCount).toSet()
    }
}

private class Carver(
    val rng: Random,
    val cols: Int,
    val rows: Int,
    val surface: Int,
    val intakeCell: Int,
    val outletCell: Int,
    val shapes: Map<Int, Boolean>,
    val shafts: Map<Int, TileType>,
    val globalUsed: Set<Int>,
    val localShapes: HashMap<Int, Boolean>,
    val localShafts: HashMap<Int, TileType>,
    val requireDeep: Boolean
) {
    private var budget = 0

    fun walk(
        col: Int,
        row: Int,
        heading: Direction,
        path: MutableList<CarveStep>,
        used: MutableSet<Int>
    ): Boolean {
        budget++
        if (budget > CARVE_BUDGET) return false
        if (path.size > MAX_PATH) return false

        val nextCol = col + heading.deltaCol
        val nextRow = row + heading.deltaRow
        if (nextCol !in 0 until cols || nextRow !in 0 until rows) return false
        val cell = nextRow * cols + nextCol
        if (cell == intakeCell) return false

        if (cell == outletCell) {
            if (heading != Direction.EAST) return false
            if (path.size < MIN_PATH) return false
            if (requireDeep && path.none { it.row >= surface }) return false
            path.add(CarveStep(cell, nextCol, nextRow, Direction.WEST, null))
            return true
        }
        if (cell in used) return false

        val crossing = (row < surface) != (nextRow < surface)
        val existingShape = localShapes[cell] ?: shapes[cell]
        val existingShaft = localShafts[cell] ?: shafts[cell]

        if (crossing) {
            if (existingShape != null) return false
            val wanted = if (heading == Direction.SOUTH) TileType.SHAFT_DOWN else TileType.SHAFT_UP
            if (existingShaft != null && existingShaft != wanted) return false
            val added = existingShaft == null
            if (added) localShafts[cell] = wanted
            used.add(cell)
            path.add(CarveStep(cell, nextCol, nextRow, heading.opposite(), heading))
            if (walk(nextCol, nextRow, heading, path, used)) return true
            path.removeAt(path.size - 1)
            used.remove(cell)
            if (added) localShafts.remove(cell)
            return false
        }

        if (existingShaft != null) {
            val passable = if (heading.vertical) {
                (existingShaft == TileType.SHAFT_DOWN && heading == Direction.SOUTH) ||
                    (existingShaft == TileType.SHAFT_UP && heading == Direction.NORTH)
            } else {
                true
            }
            if (!passable) return false
            used.add(cell)
            path.add(CarveStep(cell, nextCol, nextRow, heading.opposite(), heading))
            if (walk(nextCol, nextRow, heading, path, used)) return true
            path.removeAt(path.size - 1)
            used.remove(cell)
            return false
        }

        val candidates = Direction.entries
            .filter { it != heading.opposite() }
            .shuffled(rng)
            .sortedBy { out ->
                val aheadCol = nextCol + out.deltaCol
                val aheadRow = nextRow + out.deltaRow
                if (aheadCol !in 0 until cols || aheadRow !in 0 until rows) {
                    2
                } else if (aheadRow * cols + aheadCol in globalUsed) {
                    1
                } else {
                    0
                }
            }

        for (out in candidates) {
            val elbow = out != heading
            if (existingShape != null && existingShape != elbow) continue
            val added = existingShape == null
            if (added) localShapes[cell] = elbow
            used.add(cell)
            path.add(CarveStep(cell, nextCol, nextRow, heading.opposite(), out))
            if (walk(nextCol, nextRow, out, path, used)) return true
            path.removeAt(path.size - 1)
            used.remove(cell)
            if (added) localShapes.remove(cell)
        }
        return false
    }
}
