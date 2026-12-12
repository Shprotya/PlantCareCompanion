package com.example.plantcarecompanion.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File

/**
 * A plant photo loaded from app storage with Coil, cropped to fill its box.
 * With no photo yet, it shows a leaf icon instead.
 */
@Composable
fun PlantImage(
    filePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        if (filePath != null) {
            AsyncImage(
                model = File(filePath),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.LocalFlorist,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

/** Small square image for plant cards: the plant's latest photo. */
@Composable
fun PlantThumbnail(filePath: String?, plantName: String, modifier: Modifier = Modifier) {
    PlantImage(filePath, contentDescription = "Photo of $plantName", modifier = modifier.size(56.dp))
}
