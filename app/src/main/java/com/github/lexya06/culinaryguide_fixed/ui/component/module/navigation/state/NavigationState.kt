package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.state

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class NavigationState @AssistedInject constructor(
    @Assisted private val stacks: Map<ITopRoute, NavBackStack<NavKey>>,
    @Assisted initialTopLevel: ITopRoute
) {
    init {
        if (!stacks.containsKey(initialTopLevel)){
            throw IllegalArgumentException(initialTopLevel.toString())
        }
    }
    var currentTopLevel = mutableStateOf(initialTopLevel)
        private set

    fun getCurrentStack(): NavBackStack<NavKey> = stacks[currentTopLevel.value]!!


    fun getStackFor(route: ITopRoute): NavBackStack<NavKey>? = if (stacks.containsKey(route)) stacks[route] else null


    fun navigate(route: NavKey) {

        when (route) {
            is ITopRoute -> {
                currentTopLevel.value = route
            }
            else -> {
                getCurrentStack().add(route)
            }
        }
    }


    fun goBack(): NavKey {
        val currentStack = getCurrentStack()
        if (canGoBack())
            currentStack.removeAt(currentStack.lastIndex)
        return currentStack[currentStack.lastIndex]
    }


    fun canGoBack(): Boolean = getCurrentStack().size > 1


    fun popToRoot(topLevel: ITopRoute) {
        val stack = stacks[topLevel] ?: return
        if (stack.isNotEmpty()) {
            val root = stack.first()
            stack.clear()
            stack.add(root)
        }
    }

    fun clearAllStacks() {
        stacks.keys.forEach { topLevel ->
            popToRoot(topLevel)
        }
    }

    @AssistedFactory
    interface Factory{
        fun create(stacks: Map<ITopRoute, NavBackStack<NavKey>>,
                   initialTopLevel: ITopRoute): NavigationState
    }
}
