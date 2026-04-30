package com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.ui.component.module.common.CameraCaptureView
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.viewModel.RecipeDetailViewModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Long?,
    onNavigateBack: () -> Unit,
    onNavigateToIngredient: (Long?) -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val isAuthorized by viewModel.isAuthorized.collectAsState()
    val recipe by viewModel.uiState.collectAsState()
    val portionsInput by viewModel.portionsInput.collectAsState()
    val allIngredients by viewModel.allIngredients.collectAsState()
    val ingredientSearchQuery by viewModel.ingredientSearchQuery.collectAsState()
    val localUri by viewModel.localMainImageUri.collectAsState()
    val stepLocalImages by viewModel.stepLocalImages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()

    val isReadOnly = !isAuthorized || !recipe.isEditable

    var showIngredientSheet by remember { mutableStateOf(false) }
    var ingredientToEdit by remember { mutableStateOf<Pair<Int, IngredientUiModel>?>(null) }
    var stepToDelete by remember { mutableStateOf<Int?>(null) }
    var ingredientToDelete by remember { mutableStateOf<Int?>(null) }

    var activeCameraTarget by remember { mutableStateOf<Int?>(null) }
    var pendingCameraTarget by remember { mutableStateOf<Int?>(null) }
    var activeStepForImage by remember { mutableStateOf<Int?>(null) }

    val t = recipe.time ?: 0L
    val days = if (t >= 86400) (t / 86400).toString() else ""
    val hours = if ((t % 86400) >= 3600) ((t % 86400) / 3600).toString() else ""
    val minutes = if ((t % 3600) >= 60) ((t % 3600) / 60).toString() else ""
    val seconds = if (t % 60 > 0) (t % 60).toString() else ""

    LaunchedEffect(recipeId) { viewModel.loadData(recipeId) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setLocalImageUri(uri)
    }

    val stepPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && activeStepForImage != null) {
            viewModel.setStepLocalImageUri(activeStepForImage!!, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            activeCameraTarget = pendingCameraTarget
        } else {
            if (pendingCameraTarget == -1) {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else if (pendingCameraTarget != null && pendingCameraTarget!! >= 0) {
                activeStepForImage = pendingCameraTarget
                stepPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
        pendingCameraTarget = null
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
            // ИСПРАВЛЕНИЕ 1: Убрали consumeWindowInsets, чтобы не ломать системное поведение Scaffold
        ) {
            if (isOffline) {
                Box(
                    modifier = Modifier.fillMaxWidth().background(Color.Red.copy(alpha = 0.7f)).padding(8.dp),
                    contentAlignment = Alignment.Center
                ) { Text(text = stringResource(R.string.offline_work_notice), color = Color.White, style = MaterialTheme.typography.labelMedium) }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(), // ИСПРАВЛЕНИЕ 2: Убрали .imePadding(), так как paddingValues из Scaffold уже содержит высоту клавиатуры
                contentPadding = PaddingValues(Dimensions.paddingMedium)
            ) {
                item {
                    OutlinedTextField(value = recipe.name, onValueChange = { viewModel.updateField(name = it, description = recipe.description ?: "") }, label = { Text(stringResource(R.string.recipe_name)) }, modifier = Modifier.fillMaxWidth(), readOnly = isReadOnly, singleLine = true)
                    OutlinedTextField(value = recipe.description ?: "", onValueChange = { viewModel.updateField(name = recipe.name, description = it) }, label = { Text(stringResource(R.string.description)) }, modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall), readOnly = isReadOnly, minLines = 3)

                    Row(modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = portionsInput, onValueChange = { viewModel.updatePortions(it) }, label = { Text(stringResource(R.string.portions)) }, readOnly = isReadOnly, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }

                    Text(text = stringResource(R.string.cooking_time), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = Dimensions.paddingSmall))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(value = days, onValueChange = { viewModel.updateTime(it, hours, minutes, seconds) }, label = { Text(stringResource(R.string.time_unit_days)) }, readOnly = isReadOnly, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = hours, onValueChange = { viewModel.updateTime(days, it, minutes, seconds) }, label = { Text(stringResource(R.string.time_unit_hours)) }, readOnly = isReadOnly, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = minutes, onValueChange = { viewModel.updateTime(days, hours, it, seconds) }, label = { Text(stringResource(R.string.time_unit_minutes)) }, readOnly = isReadOnly, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = seconds, onValueChange = { viewModel.updateTime(days, hours, minutes, it) }, label = { Text(stringResource(R.string.time_unit_seconds)) }, readOnly = isReadOnly, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }

                    if (!isReadOnly) {
                        Button(
                            onClick = {
                                pendingCameraTarget = -1
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.padding(top = Dimensions.paddingMedium)
                        ) { Text(stringResource(R.string.select_main_photo)) }
                    }

                    val mainImageModel = localUri ?: recipe.imagePath
                    mainImageModel?.let {
                        Box(modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall), contentAlignment = Alignment.Center) {
                            AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(Dimensions.cornerRadiusMedium)), contentScale = ContentScale.Crop)
                            if (!isReadOnly) IconButton(onClick = { viewModel.clearMainImage() }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape).size(32.dp)) { Icon(Icons.Default.Close, null, tint = Color.White) }
                        }
                    }

                    Text(text = stringResource(R.string.ingredients_info), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Dimensions.paddingMedium))
                }

                itemsIndexed(recipe.ingredients) { index, ingr ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f).clickable { onNavigateToIngredient(ingr.id) }) {
                                Text(ingr.name, fontWeight = FontWeight.Bold)
                                Text(ingr.amount ?: "")
                            }
                            if (!isReadOnly) {
                                IconButton(onClick = { ingredientToEdit = Pair(index, ingr) }) { Icon(Icons.Default.Edit, null) }
                                IconButton(onClick = { ingredientToDelete = index }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }

                item {
                    if (!isReadOnly) TextButton(onClick = { showIngredientSheet = true }) { Text(stringResource(R.string.add_ingredient_button)) }
                    Text(stringResource(R.string.steps_info), style = MaterialTheme.typography.titleMedium)
                }

                itemsIndexed(recipe.steps) { index, step ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        OutlinedTextField(
                            value = step.description, onValueChange = { viewModel.updateStepDescription(index, it) },
                            label = { Text(stringResource(R.string.step_label, step.stepNumber)) }, readOnly = isReadOnly, modifier = Modifier.fillMaxWidth()
                        )
                        if (!isReadOnly) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                TextButton(
                                    onClick = {
                                        pendingCameraTarget = index
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                ) {
                                    Icon(Icons.Default.Image, null)
                                    Text(" " + stringResource(R.string.add_photo_button))
                                }
                                IconButton(onClick = { stepToDelete = index }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                        val stepImg = stepLocalImages[index] ?: step.imagePath
                        stepImg?.let {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                                AsyncImage(model = it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(Dimensions.cornerRadiusMedium)))
                                if (!isReadOnly) IconButton(onClick = { viewModel.clearStepImage(index) }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape).size(32.dp)) { Icon(Icons.Default.Close, null, tint = Color.White) }
                            }
                        }
                    }
                }

                item {
                    if (!isReadOnly) {
                        TextButton(onClick = { viewModel.addStep() }) { Text(stringResource(R.string.add_step_button)) }
                        Button(onClick = { viewModel.saveRecipe(onNavigateBack) }, modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingMedium, bottom = 32.dp), enabled = !isLoading && recipe.name.isNotBlank()) {
                            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White) else Text(stringResource(R.string.save))
                        }
                    } else { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }

    if (stepToDelete != null) {
        AlertDialog(
            onDismissRequest = { stepToDelete = null },
            title = { Text(stringResource(R.string.delete_step)) },
            text = { Text(stringResource(R.string.are_you_sure)) },
            confirmButton = { TextButton(onClick = { viewModel.removeStep(stepToDelete!!); stepToDelete = null }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { stepToDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (ingredientToDelete != null) {
        AlertDialog(
            onDismissRequest = { ingredientToDelete = null },
            title = { Text(stringResource(R.string.delete_ingredient)) },
            text = { Text(stringResource(R.string.are_you_sure)) },
            confirmButton = { TextButton(onClick = { viewModel.removeIngredientFromRecipe(ingredientToDelete!!); ingredientToDelete = null }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { ingredientToDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (showIngredientSheet) {
        ModalBottomSheet(onDismissRequest = { showIngredientSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimensions.paddingMedium)
            ) {
                Text(stringResource(R.string.select_ingredient), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = ingredientSearchQuery, onValueChange = { viewModel.updateIngredientSearchQuery(it) }, label = { Text(stringResource(R.string.ingredient_name)) }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall), singleLine = true)
                var amountText by remember { mutableStateOf("") }
                OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text(stringResource(R.string.amount)) }, modifier = Modifier.fillMaxWidth().padding(vertical = Dimensions.paddingSmall), singleLine = true)
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    itemsIndexed(allIngredients) { _, ingr ->
                        TextButton(onClick = { viewModel.addIngredientToRecipe(ingr, amountText); showIngredientSheet = false }, modifier = Modifier.fillMaxWidth()) { Text(ingr.name) }
                    }
                }
                Button(
                    onClick = { viewModel.setPendingIngredientAmount(amountText); showIngredientSheet = false; onNavigateToIngredient(0L) },
                    modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall)
                ) { Text(if (ingredientSearchQuery.isNotBlank()) stringResource(R.string.create_new) + ": $ingredientSearchQuery" else stringResource(R.string.create_new)) }
                Spacer(Modifier.height(50.dp))
            }
        }
    }

    if (ingredientToEdit != null) {
        var editAmount by remember { mutableStateOf(ingredientToEdit!!.second.amount ?: "") }
        AlertDialog(
            onDismissRequest = { ingredientToEdit = null },
            title = { Text(stringResource(R.string.amount)) },
            text = { OutlinedTextField(value = editAmount, onValueChange = { editAmount = it }, label = { Text(stringResource(R.string.enter_amount)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { TextButton(onClick = { viewModel.updateIngredientAmountInRecipe(ingredientToEdit!!.first, editAmount); ingredientToEdit = null }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(onClick = { ingredientToEdit = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (activeCameraTarget != null) {
        Dialog(
            onDismissRequest = { activeCameraTarget = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false
            )
        ) {
            CameraCaptureView(
                onImageCaptured = { uri ->
                    if (activeCameraTarget == -1) {
                        viewModel.setLocalImageUri(uri)
                    } else {
                        viewModel.setStepLocalImageUri(activeCameraTarget!!, uri)
                    }
                    activeCameraTarget = null
                },
                onError = { activeCameraTarget = null },
                onClose = { activeCameraTarget = null },
                onGalleryClick = {
                    val target = activeCameraTarget
                    activeCameraTarget = null

                    if (target == -1) {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } else if (target != null && target >= 0) {
                        activeStepForImage = target
                        stepPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                }
            )
        }
    }
}