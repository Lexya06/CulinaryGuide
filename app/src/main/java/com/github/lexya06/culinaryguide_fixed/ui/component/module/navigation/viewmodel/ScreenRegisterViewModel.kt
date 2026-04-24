package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.detailroute.IDetailRoute
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import com.github.lexya06.culinaryguide_fixed.ui.screen.favoritescreen.ui.FavoriteScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientdetailsscreen.ui.IngredientDetailScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui.IngredientsScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.mainscreen.ui.MainScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.ui.RecipeDetailScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.RecipesScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.reflect.KClass

@HiltViewModel
class ScreenRegisterViewModel @Inject constructor() : ViewModel() {

    // Обновляем map: теперь билдер принимает route, функцию навигации и функцию возврата
    private val registry = mutableMapOf<KClass<out NavKey>, @Composable (NavKey, navigate: (NavKey) -> Unit, goBack: () -> Unit) -> Unit>()

    private inline fun <reified T : NavKey> register(
        noinline builder: @Composable (T, navigate: (NavKey) -> Unit, goBack: () -> Unit) -> Unit
    ) {
        registry[T::class] = { route, nav, back -> builder(route as T, nav, back) }
    }

    fun getRoutes() = registry.keys

    // Заменили operator fun get на getScreen с новыми параметрами
    @Composable
    fun getScreen(route: NavKey, navigate: (NavKey) -> Unit, goBack: () -> Unit) {
        val builder = registry[route::class]
        if (builder != null) {
            builder(route, navigate, goBack)
        } else {
            throw IllegalArgumentException("Screen not registered: ${route::class.simpleName}")
        }
    }

    init {
        // === Базовые экраны (Top screens) ===

        register<ITopRoute.Recipes> { _, navigate, _ ->
            RecipesScreen(
                onNavigateToDetail = { id ->
                    // Если id null (нажали +), передаем 0L, иначе передаем реальный id
                    navigate(IDetailRoute.Recipe(id ?: 0L))
                }
            )
        }

        register<ITopRoute.Ingredients> { _, navigate, _ ->
            IngredientsScreen(
                onNavigateToDetail = { id ->
                    navigate(IDetailRoute.Ingredient(id ?: 0L))
                }
            )
        }

        register<ITopRoute.Settings> { _, _, _ ->
            SettingsScreen()
        }

        // === Экраны деталей (Detail screens) ===

        register<IDetailRoute.Recipe> { route, navigate, goBack ->
            RecipeDetailScreen(
                recipeId = if (route.id == 0L) null else route.id,
                onNavigateBack = { goBack() },
                onNavigateToIngredient = { ingrId -> navigate(IDetailRoute.Ingredient(ingrId)) }
            )
        }

        register<IDetailRoute.Ingredient> { route, _, goBack ->
            IngredientDetailScreen(
                ingredientId = if (route.id == 0L) null else route.id,
                onNavigateBack = { goBack() }
            )
        }
    }
}