package com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.component

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Dimension
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.util.formatTime
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun RecipeCard(
    recipe: RecipeUiModel,
    isAuthorized: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope() // Создаем Scope для корутин

    Card {
        Column {
            recipe.imagePath?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(Dimensions.imageDefaultHeight),
                    contentScale = ContentScale.Crop
                )
            }
            Column(Modifier.padding(Dimensions.paddingMedium)) {
                Text(text = recipe.name, style = MaterialTheme.typography.titleLarge)
                recipe.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(Modifier.padding(top = Dimensions.paddingSmall)) {
                    Text(stringResource(R.string.portions_info) + "${recipe.portions}")
                    recipe.time?.let { timeSec ->
                        Spacer(Modifier.width(Dimensions.paddingMedium))
                        Text(stringResource(R.string.time_info) + formatTime(timeSec))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {

                    // Кнопка: Поделиться (с картинкой, ингредиентами и шагами)
                    IconButton(onClick = {
                        val formattedTime = recipe.time?.let { formatTime(it) }
                        // Запускаем suspend-функцию в корутине
                        coroutineScope.launch {
                            shareRecipeWithImage(context, recipe, formattedTime)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Поделиться" // Лучше заменить на stringResource
                        )
                    }

                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Default.Edit else Icons.Default.Info,
                            contentDescription = if (isAuthorized) stringResource(R.string.edit) else "Info"
                        )
                    }

                    if (isAuthorized) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, stringResource(R.string.delete))
                        }
                    }
                }
            }
        }
    }
}

private suspend fun shareRecipeWithImage(context: Context, recipe: RecipeUiModel, formattedTime: String?) {
    val shareText = buildString {
        appendLine("🍽 ${context.resources.getString(R.string.recipe_info)} ${recipe.name}")
        appendLine()

        recipe.description?.let {
            appendLine(it)
            appendLine()
        }

        appendLine("${context.resources.getString(R.string.portions_info)} ${recipe.portions}")
        formattedTime?.let { appendLine("${context.resources.getString(R.string.cooking_time_info)} $it") }
        appendLine()

        if (recipe.ingredients.isNotEmpty()) {
            appendLine("🛒 ${context.resources.getString(R.string.ingredients_info)}")
            recipe.ingredients.forEach { ingredient ->
                val amountStr = if (!ingredient.amount.isNullOrBlank()) " — ${ingredient.amount}" else ""
                appendLine("• ${ingredient.name}$amountStr")
            }
            appendLine()
        }

        if (recipe.steps.isNotEmpty()) {
            appendLine("📝 ${context.resources.getString(R.string.cooking_steps_info)}")
            recipe.steps.forEachIndexed { index, step ->
                appendLine("${index + 1}. ${step.description}")
            }
        }
    }

    val imagePath = recipe.imagePath

    val imageUri = withContext(Dispatchers.IO) {
        if (imagePath.isNullOrBlank()) return@withContext null

        try {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imagePath)
                .allowHardware(false)
                .build()

            val result = loader.execute(request)
            if (result is SuccessResult) {
                val bitmap = result.drawable.toBitmap()

                val cachePath = File(context.cacheDir, "images")
                cachePath.mkdirs()

                val file = File(cachePath, "shared_recipe_image.png")
                val stream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                stream.close()

                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TITLE, recipe.name)
        putExtra(Intent.EXTRA_TEXT, shareText)

        if (imageUri != null) {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }

    val shareIntent = Intent.createChooser(sendIntent, context.resources.getString(R.string.share_recipe))
    context.startActivity(shareIntent)
}


