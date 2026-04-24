package com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.component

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
import coil.compose.AsyncImage
import coil.size.Dimension
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.util.formatTime
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions

@Composable
fun RecipeCard(recipe: RecipeUiModel, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card {
        Column {
            recipe.imagePath?.let {
                AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxWidth().height(
                    Dimensions.imageDefaultHeight
                ), contentScale = ContentScale.Crop)
            }
            Column(Modifier.padding(Dimensions.paddingMedium)) {
                Text(text = recipe.name, style = MaterialTheme.typography.titleLarge)
                recipe.description?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium, maxLines = 5,
                    overflow = TextOverflow.Ellipsis)}

                Row(Modifier.padding(top = Dimensions.paddingSmall)) {
                    Text(stringResource(R.string.portions_info) + "${recipe.portions}")
                    recipe.time?.let { timeSec ->
                        Spacer(Modifier.width(Dimensions.paddingMedium))
                        Text(stringResource(R.string.time_info) + formatTime(timeSec))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, stringResource(R.string.edit)) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, stringResource(R.string.delete)) }
                }
            }
        }
    }
}


