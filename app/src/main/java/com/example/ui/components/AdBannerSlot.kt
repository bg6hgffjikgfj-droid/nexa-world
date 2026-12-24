package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AdConfig
import com.example.model.AdPlacement
import com.example.ui.theme.NexaTheme
import com.example.util.rememberIsOnline

/**
 * Reusable non-intrusive Banner ad slot controlled centrally by [AdConfig].
 *
 * When [AdConfig.adsEnabled] is false, consent is not granted, device is offline,
 * or no verified [AdConfig.activeProvider] is attached, this composable renders nothing
 * (zero fake ads, zero layout blockage, zero popups/redirects).
 */
@Composable
fun AdBannerSlot(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
    customAdContent: (@Composable (AdPlacement) -> Unit)? = null
) {
    val isOnline by rememberIsOnline()
    val adContent = customAdContent
    if (AdConfig.shouldShowAd(placement = placement, isOnline = isOnline) && adContent != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .testTag("ad_banner_${placement.slotId}")
        ) {
            adContent(placement)
        }
    } else if (AdConfig.shouldShowReservedPlaceholder()) {
        ReservedBannerPlaceholder(
            slotTag = placement.slotId,
            modifier = modifier
        )
    }
}

@Composable
private fun ReservedBannerPlaceholder(
    slotTag: String,
    modifier: Modifier = Modifier
) {
    val borderColor = NexaTheme.colors.cardBorder
    val bgColor = NexaTheme.colors.bannerSurface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .testTag(slotTag)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = borderColor,
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.ad_banner_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.ad_banner_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}
