package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientdetailsscreen.ui
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientdetailsscreen.viewmodel.IngredientDetailViewModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui.component.IngredientCard
import com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.viewmodel.IngredientsViewModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientDetailScreen(
    ingredientId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: IngredientDetailViewModel = hiltViewModel()
) {
    val ingredient by viewModel.ingredient.collectAsState()
    val localUri by viewModel.localImageUri.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val isReadOnly = !ingredient.isEditable

    LaunchedEffect(ingredientId) { viewModel.loadIngredient(ingredientId) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.setLocalImageUri(uri)
    }

    Scaffold { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (isOffline) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red.copy(alpha = 0.7f))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.offline_work_notice), color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(Dimensions.paddingMedium)
                    .verticalScroll(rememberScrollState())
            ) {

                OutlinedTextField(
                    value = ingredient.name,
                    onValueChange = { viewModel.updateName(it) },
                    label = { Text(stringResource(R.string.name)) },
                    readOnly = isReadOnly,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(Dimensions.paddingSmall))

                OutlinedTextField(
                    value = ingredient.description ?: "",
                    onValueChange = { viewModel.updateDescription(it) },
                    label = { Text(stringResource(R.string.description)) },
                    readOnly = isReadOnly,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                if (!isReadOnly) {
                    Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
                    Button(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(stringResource(R.string.load_image))
                    }
                }

                val imageModel = localUri ?: ingredient.imagePath
                imageModel?.let {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingSmall), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = it,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(Dimensions.cornerRadiusMedium))
                        )
                        if (!isReadOnly) {
                            IconButton(

                                onClick = { viewModel.setLocalImageUri(null) },
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape).size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (!isReadOnly) {
                    Button(
                        onClick = { viewModel.saveIngredient(onComplete = onNavigateBack) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                        enabled = !isLoading && ingredient.name.isNotBlank()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
            }
        }
    }
}