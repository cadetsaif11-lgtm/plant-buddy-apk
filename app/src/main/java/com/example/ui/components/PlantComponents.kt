package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DiagnosisSeverity
import com.example.data.local.PlantEntity
import com.example.data.local.SunlightLevel
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedSoft
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.HealthyGreenSoft
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunAmberSoft
import com.example.ui.theme.TerracottaContainer
import com.example.ui.theme.TerracottaTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueSoft

data class PresetArtworkOption(
    val key: String,
    val label: String,
    @DrawableRes val resId: Int
)

object PlantArtwork {
    val presets = listOf(
        PresetArtworkOption("monstera", "Monstera", R.drawable.img_plant_monstera_1798035428355),
        PresetArtworkOption("pothos", "Pothos", R.drawable.img_plant_pothos_1798035428674),
        PresetArtworkOption("fiddle", "Fiddle Fig", R.drawable.img_plant_fiddle_1798035428120),
        PresetArtworkOption("snake", "Snake Plant", R.drawable.img_plant_snake_1798035426278)
    )

    @DrawableRes
    fun resForKey(key: String): Int {
        return presets.firstOrNull { it.key == key }?.resId
            ?: R.drawable.img_plant_monstera_1798035428355
    }
}

@Composable
fun PlantAvatarImage(
    plant: PlantEntity,
    modifier: Modifier = Modifier,
    contentDescription: String = plant.name
) {
    val fallbackRes = PlantArtwork.resForKey(plant.presetImageKey)
    if (!plant.imageUri.isNullOrBlank()) {
        AsyncImage(
            model = plant.imageUri,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            error = painterResource(id = fallbackRes),
            placeholder = painterResource(id = fallbackRes)
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

fun sunlightIcon(level: SunlightLevel): ImageVector = when (level) {
    SunlightLevel.LOW -> Icons.Rounded.BrightnessLow
    SunlightLevel.MEDIUM_INDIRECT -> Icons.Rounded.WbCloudy
    SunlightLevel.BRIGHT_INDIRECT -> Icons.Outlined.WbSunny
    SunlightLevel.BRIGHT_DIRECT -> Icons.Rounded.LightMode
}

@Composable
fun WaterStatusPill(
    daysUntilWater: Int,
    modifier: Modifier = Modifier
) {
    val (bg, fg, label) = when {
        daysUntilWater < 0 -> Triple(
            TerracottaContainer,
            TerracottaTertiary,
            if (daysUntilWater == -1) "1d overdue" else "${-daysUntilWater}d overdue"
        )
        daysUntilWater == 0 -> Triple(
            WaterBlueSoft,
            WaterBlue,
            "Due today"
        )
        daysUntilWater == 1 -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Tomorrow"
        )
        else -> Triple(
            HealthyGreenSoft,
            HealthyGreen,
            "In ${daysUntilWater}d"
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (daysUntilWater < 0) Icons.Rounded.ErrorOutline else Icons.Rounded.WaterDrop,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SeverityBadge(
    severity: DiagnosisSeverity,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (severity) {
        DiagnosisSeverity.HEALTHY -> Triple(HealthyGreenSoft, HealthyGreen, Icons.Rounded.CheckCircle)
        DiagnosisSeverity.MILD -> Triple(SunAmberSoft, SunAmber, Icons.Rounded.ErrorOutline)
        DiagnosisSeverity.MODERATE -> Triple(TerracottaContainer, TerracottaTertiary, Icons.Rounded.ErrorOutline)
        DiagnosisSeverity.SEVERE -> Triple(AlertRedSoft, AlertRed, Icons.Rounded.ErrorOutline)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = severity.label,
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}

@Composable
fun SoftTagChip(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}

@Composable
fun HydrationProgressBar(
    progress: Float, // 0f = freshly watered, 1f = overdue/due
    isOverdue: Boolean,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        isOverdue -> TerracottaTertiary
        progress >= 0.85f -> WaterBlue
        else -> MaterialTheme.colorScheme.primary
    }
    val remaining = if (isOverdue) 1f else (1f - progress).coerceIn(0.08f, 1f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(remaining)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }
    }
}
