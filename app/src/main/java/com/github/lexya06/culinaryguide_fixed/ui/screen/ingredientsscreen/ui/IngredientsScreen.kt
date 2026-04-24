package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.viewmodel.IngredientsViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui.component.IngredientCard
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientsScreen(
    onNavigateToDetail: (Long?) -> Unit,
    viewModel: IngredientsViewModel = hiltViewModel()
) {
    val ingredients by viewModel.ingredients.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortAscending by viewModel.sortAscending.collectAsState()

    var showSearchPanel by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    var isRemoteSearchEnabled by remember { mutableStateOf(false) }

    var ingredientToDelete by remember { mutableStateOf<IngredientUiModel?>(null) }
    val gridState = rememberLazyGridState()

    val isAtBottom by remember {
        derivedStateOf {
            val lastVisibleItem = gridState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom && ingredients.isNotEmpty()) viewModel.loadNextPage()
    }

    LaunchedEffect(ingredients) {
        if (ingredients.isNotEmpty()) {
            gridState.scrollToItem(0)
        }
    }

    LaunchedEffect(searchQuery, isRemoteSearchEnabled) {
        if (isRemoteSearchEnabled && searchQuery.isNotBlank() && !isOffline) {
            delay(700)
            viewModel.fetchIngredientsFromRemote(searchQuery)
        }
    }

    Scaffold(
        floatingActionButtonPosition = FabPosition.Start,
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToDetail(null) }) { Icon(Icons.Default.Add, stringResource(R.string.add_ingredient)) }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.padding(paddingValues).fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = isOffline) {
                    Box(modifier = Modifier.fillMaxWidth().background(Color.Red.copy(alpha = 0.7f)).padding(8.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.offline_mode), color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Dimensions.paddingSmall, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (showSearchPanel) {
                                viewModel.onSearchQueryChanged("")
                                isRemoteSearchEnabled = false
                            }
                            showSearchPanel = !showSearchPanel
                        }
                    ) { Icon(if (showSearchPanel) Icons.Default.Close else Icons.Default.Search, stringResource(R.string.search_and_filters)) }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { sortMenuExpanded = true }) {
                            Icon(Icons.Default.FilterList, stringResource(R.string.sort), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sort))
                        }

                        DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_alphabetical)) },
                                trailingIcon = { Checkbox(checked = sortAscending, onCheckedChange = null) },
                                onClick = { viewModel.toggleSortDirection() }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showSearchPanel) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimensions.paddingSmall).padding(bottom = 8.dp),
                        placeholder = { Text(stringResource(R.string.ingredient_name)) },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        trailingIcon = {
                            IconToggleButton(
                                checked = isRemoteSearchEnabled,
                                onCheckedChange = { isRemoteSearchEnabled = it }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = stringResource(R.string.search_online),
                                    tint = if (isRemoteSearchEnabled) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    state = gridState,
                    modifier = Modifier.padding(horizontal = Dimensions.paddingSmall).fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium)
                ) {
                    items(items = ingredients, key = { it.id }) { ingredient ->
                        IngredientCard(ingredient = ingredient, onEdit = { onNavigateToDetail(ingredient.id) }, onDelete = { ingredientToDelete = ingredient })
                    }
                }
            }
        }

        if (ingredientToDelete != null) {
            AlertDialog(
                onDismissRequest = { ingredientToDelete = null },
                title = { Text(stringResource(R.string.delete_ingredient)) },
                text = { Text(stringResource(R.string.cancel_changes)) },
                confirmButton = { TextButton(onClick = { viewModel.deleteIngredient(ingredientToDelete!!); ingredientToDelete = null }) { Text(stringResource(R.string.ok)) } },
                dismissButton = { TextButton(onClick = { ingredientToDelete = null }) { Text(stringResource(R.string.cancel)) } }
            )
        }
    }
}