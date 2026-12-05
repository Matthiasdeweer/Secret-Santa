package com.secretsanta.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.secretsanta.app.ui.theme.BorderLight
import com.secretsanta.app.ui.theme.SantaBlush
import com.secretsanta.app.ui.theme.SantaBlushBorder
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SantaRedDark
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextPrimary

@Composable
fun UserAvatar(
    name: String,
    avatarUrl: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "?" }

    if (avatarUrl.isNotBlank()) {
        AsyncImage(
            model = avatarUrl,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, BorderLight, CircleShape)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(SantaBlush)
                .border(1.dp, SantaBlushBorder, CircleShape)
        ) {
            Text(
                text = initials,
                color = SantaRedDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SelectablePillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) SantaBlush else SurfaceWhite,
        border = BorderStroke(1.dp, if (selected) SantaRed else BorderLight),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) SantaRedDark else TextPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ReadOnlyTagChip(
    label: String,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isWarning) Color(0xFFFEF2F2) else Color(0xFFF4F4F5),
        border = BorderStroke(1.dp, if (isWarning) SantaBlushBorder else BorderLight),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = if (isWarning) SantaRedDark else TextPrimary,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
