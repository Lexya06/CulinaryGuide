package com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.component.RecipeCard
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.viewmodel.RecipesViewModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipesScreen(
    onNavigateToDetail: (Long?) -> Unit,
    viewModel: RecipesViewModel = hiltViewModel()
) {
    val recipes by viewModel.recipes.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortAscending by viewModel.sortAscending.collectAsState()
    val sortByTime by viewModel.sortByTime.collectAsState()

    val selectedIngredients by viewModel.selectedIngredients.collectAsState()
    val allLocalIngredients by viewModel.allLocalIngredients.collectAsState()

    var showSearchPanel by remember { mutableStateOf(false) }
    var expandedIngredientMenu by remember { mutableStateOf(false) }
    var ingredientSearchQuery by remember { mutableStateOf("") }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    var isRemoteRecipeSearchEnabled by remember { mutableStateOf(false) }
    var isRemoteIngredientSearchEnabled by remember { mutableStateOf(false) }

    var recipeToDelete by remember { mutableStateOf<RecipeUiModel?>(null) }
    val gridState = rememberLazyGridState()

    val isAtBottom by remember {
        derivedStateOf {
            val lastVisibleItem = gridState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom && recipes.isNotEmpty()) {
            viewModel.loadNextPage()
        }
    }

    LaunchedEffect(recipes) {
        if (recipes.isNotEmpty()) {
            gridState.scrollToItem(0)
        }
    }

    LaunchedEffect(searchQuery, isRemoteRecipeSearchEnabled) {
        if (isRemoteRecipeSearchEnabled && searchQuery.isNotBlank() && !isOffline) {
            delay(700)
            viewModel.fetchRecipesFromRemote(searchQuery)
        }
    }

    LaunchedEffect(ingredientSearchQuery, isRemoteIngredientSearchEnabled) {
        if (isRemoteIngredientSearchEnabled && ingredientSearchQuery.isNotBlank() && !isOffline) {
            delay(700)
            viewModel.fetchIngredientsFromRemote(ingredientSearchQuery)
        }
    }

    Scaffold(
        floatingActionButtonPosition = FabPosition.Start,
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToDetail(null) }) {
                Icon(Icons.Default.Add, stringResource(R.string.add_recipe))
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = isOffline) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Red.copy(alpha = 0.7f))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.offline_mode),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimensions.paddingSmall, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (showSearchPanel) {
                                viewModel.onSearchQueryChanged("")
                                ingredientSearchQuery = ""
                                isRemoteRecipeSearchEnabled = false
                                isRemoteIngredientSearchEnabled = false
                                selectedIngredients.forEach { viewModel.removeIngredientFromFilter(it) }
                            }
                            showSearchPanel = !showSearchPanel
                        }
                    ) {
                        Icon(
                            imageVector = if (showSearchPanel) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = stringResource(R.string.search_and_filters)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { sortMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = stringResource(R.string.sort),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sort))
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_alphabetical)) },
                                trailingIcon = { Checkbox(checked = sortAscending, onCheckedChange = null) },
                                onClick = { viewModel.toggleSortDirection() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_by_time)) },
                                trailingIcon = { Checkbox(checked = sortByTime, onCheckedChange = null) },
                                onClick = { viewModel.toggleSortByTime() }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showSearchPanel) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimensions.paddingSmall),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Поиск по названию
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(stringResource(R.string.recipe_name)) },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            trailingIcon = {
                                IconToggleButton(
                                    checked = isRemoteRecipeSearchEnabled,
                                    onCheckedChange = { isRemoteRecipeSearchEnabled = it }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = stringResource(R.string.search_online),
                                        tint = if (isRemoteRecipeSearchEnabled) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium
                        )

                        // Поиск ингредиентов
                        ExposedDropdownMenuBox(
                            expanded = expandedIngredientMenu,
                            onExpandedChange = { expandedIngredientMenu = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = ingredientSearchQuery,
                                onValueChange = {
                                    ingredientSearchQuery = it
                                    expandedIngredientMenu = true
                                },
                                modifier = Modifier
                                    .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true)
                                    .fillMaxWidth(),
                                placeholder = { Text(stringResource(R.string.ingredient_filter)) },
                                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    IconToggleButton(
                                        checked = isRemoteIngredientSearchEnabled,
                                        onCheckedChange = { isRemoteIngredientSearchEnabled = it }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Public,
                                            contentDescription = stringResource(R.string.search_ingredient_online),
                                            tint = if (isRemoteIngredientSearchEnabled) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                    }
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium
                            )

                            ExposedDropdownMenu(
                                expanded = expandedIngredientMenu,
                                onDismissRequest = { expandedIngredientMenu = false }
                            ) {
                                val availableIngredients = allLocalIngredients.filter {
                                    it.name !in selectedIngredients &&
                                            it.name.contains(ingredientSearchQuery, ignoreCase = true)
                                }

                                if (availableIngredients.isEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (isRemoteIngredientSearchEnabled && isRefreshing)
                                                    stringResource(R.string.loading)
                                                else stringResource(R.string.nothing_found),
                                                color = Color.Gray
                                            )
                                        },
                                        onClick = {}
                                    )
                                } else {
                                    availableIngredients.forEachIndexed { index, ingredient ->
                                        DropdownMenuItem(
                                            text = { Text(ingredient.name, style = MaterialTheme.typography.bodyMedium) },
                                            onClick = {
                                                viewModel.addIngredientToFilter(ingredient.name)
                                                ingredientSearchQuery = ""
                                                expandedIngredientMenu = false
                                            },
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                        if (index < availableIngredients.lastIndex) {
                                            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedIngredients.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimensions.paddingSmall, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedIngredients.forEach { ingredient ->
                            InputChip(
                                selected = true,
                                onClick = { viewModel.removeIngredientFromFilter(ingredient) },
                                label = { Text(ingredient) },
                                trailingIcon = { Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    state = gridState,
                    modifier = Modifier
                        .padding(horizontal = Dimensions.paddingSmall)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium)
                ) {
                    items(items = recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            onEdit = { onNavigateToDetail(recipe.id) },
                            onDelete = { recipeToDelete = recipe }
                        )
                    }
                }
            }
        }

        if (recipeToDelete != null) {
            AlertDialog(
                onDismissRequest = { recipeToDelete = null },
                title = { Text(stringResource(R.string.delete_recipe)) },
                text = { Text(stringResource(R.string.delete_recipe_message)) },
                confirmButton = {
                    TextButton(onClick = { viewModel.deleteRecipe(recipeToDelete!!); recipeToDelete = null }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recipeToDelete = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}
