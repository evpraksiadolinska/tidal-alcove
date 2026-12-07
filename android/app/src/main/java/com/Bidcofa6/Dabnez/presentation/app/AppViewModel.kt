package com.Bidcofa6.Dabnez.presentation.app

import androidx.lifecycle.ViewModel
import com.Bidcofa6.Dabnez.core.navigation.Screen
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
        sync()
    }

    fun push(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) backStack.addLast(current)
        _screen.value = target
        sync()
    }

    fun showResult(result: DriftResult) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.GameOver(result)
        sync()
    }

    fun replaceWithGame(levelIndex: Int, attempt: Int) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.Game(levelIndex, attempt)
        sync()
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        sync()
        return true
    }

    private fun sync() {
        _canGoBack.value = backStack.isNotEmpty()
    }
}
