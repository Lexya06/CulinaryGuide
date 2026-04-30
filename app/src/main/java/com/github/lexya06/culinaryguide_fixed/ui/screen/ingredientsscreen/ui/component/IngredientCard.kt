package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.size.Dimension
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions

@Composable
fun IngredientCard(
    ingredient: IngredientUiModel,
    isAuthorized: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card {
        Column {
            ingredient.imagePath?.let { path ->
                AsyncImage(
                    model = path,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(Dimensions.imageDefaultHeight),
                    contentScale = ContentScale.Crop
                )
            }
            Column(Modifier.padding(Dimensions.paddingSmall)) {
                Text(text = ingredient.name, style = MaterialTheme.typography.titleMedium)
                ingredient.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    // Иконка меняется в зависимости от статуса: Редактировать для админа, Инфо для гостя
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Default.Edit else Icons.Default.Info,
                            contentDescription = if (isAuthorized) stringResource(R.string.edit) else "Info"
                        )
                    }

                    // Кнопка удаления рендерится только если пользователь авторизован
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