package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.detailroute.IDetailRoute
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import com.github.lexya06.culinaryguide_fixed.ui.screen.favoritescreen.ui.FavoriteScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientdetailsscreen.ui.IngredientDetailScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui.IngredientsScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.mainscreen.ui.MainScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.ui.RecipeDetailScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.viewModel.RecipeDetailViewModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.RecipesScreen
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.reflect.KClass

@HiltViewModel
class ScreenRegisterViewModel @Inject constructor() : ViewModel() {

    // --- Тот самый "чек" для передачи ID нового ингредиента ---
    private val _newIngredientId = MutableStateFlow<Long?>(null)
    val newIngredientId: StateFlow<Long?> = _newIngredientId.asStateFlow()

    private val registry = mutableMapOf<KClass<out NavKey>, @Composable (NavKey, navigate: (NavKey) -> Unit, goBack: () -> Unit) -> Unit>()

    private inline fun <reified T : NavKey> register(
        noinline builder: @Composable (T, navigate: (NavKey) -> Unit, goBack: () -> Unit) -> Unit
    ) {
        registry[T::class] = { route, nav, back -> builder(route as T, nav, back) }
    }

    fun getRoutes() = registry.keys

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
        register<ITopRoute.Recipes> { _, navigate, _ ->
            RecipesScreen(onNavigateToDetail = { id -> navigate(IDetailRoute.Recipe(id ?: 0L)) })
        }

        register<ITopRoute.Ingredients> { _, navigate, _ ->
            IngredientsScreen(onNavigateToDetail = { id -> navigate(IDetailRoute.Ingredient(id ?: 0L)) })
        }

        register<ITopRoute.Settings> { _, _, _ ->
            SettingsScreen()
        }

        register<IDetailRoute.Recipe> { route, navigate, goBack ->
            val recipeViewModel: RecipeDetailViewModel = hiltViewModel()
            val createdIngredientId by newIngredientId.collectAsState()

            // Если мы вернулись, и у нас есть ID свежесозданного ингредиента
            LaunchedEffect(createdIngredientId) {
                createdIngredientId?.let { id ->
                    recipeViewModel.handleNewlyCreatedIngredient(id)
                    _newIngredientId.value = null // Очищаем "чек", чтобы не добавить второй раз
                }
            }

            RecipeDetailScreen(
                recipeId = if (route.id == 0L) null else route.id,
                onNavigateBack = { goBack() },
                onNavigateToIngredient = { ingrId -> navigate(IDetailRoute.Ingredient(ingrId ?: 0L)) },
                viewModel = recipeViewModel
            )
        }

        register<IDetailRoute.Ingredient> { route, _, goBack ->
            IngredientDetailScreen(
                ingredientId = if (route.id == 0L) null else route.id,
                onNavigateBack = { createdId ->
                    if (createdId != null) {
                        _newIngredientId.value = createdId
                    }
                    goBack()
                }
            )
        }
    }
}