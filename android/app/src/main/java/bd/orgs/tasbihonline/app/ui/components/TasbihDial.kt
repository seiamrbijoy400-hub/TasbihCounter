package bd.orgs.tasbihonline.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import bd.orgs.tasbihonline.app.domain.model.LapProgress
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Minimalist circular Tasbih tap button with outer progress arc and glowing tip bead,
 * matching the serene Sanctuary design of https://tasbih-online.orgs.bd/.
 */
@Composable
fun TasbihDial(
    count: Int,
    target: Int,
    lapProgress: LapProgress,
    scaleFactor: Float,
    reducedMotion: Boolean,
    ofTargetLabel: String,
    roundLabel: String,
    tapHint: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = LocalSanctuaryColors.current
    val lapColor = extraColors.lapColors[lapProgress.colorIndex % extraColors.lapColors.size]
    val trackColor = extraColors.ringTrack

    val animatedRatio by animateFloatAsState(
        targetValue = lapProgress.ratio.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) spring(stiffness = 10_000f) else spring(stiffness = 450f),
        label = "tasbihDialSweep",
    )

    val safeScale = scaleFactor.coerceIn(0.8f, 1.3f)
    val outerDiameter = (204f * safeScale).dp
    val innerDiameter = (152f * safeScale).dp
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(outerDiameter)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = lapColor),
                role = Role.Button,
                onClickLabel = tapHint,
                onClick = onTap,
            )
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "$count $ofTargetLabel $target, $roundLabel ${lapProgress.round}"
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val outerRingInset = 12.dp.toPx()
            val arcStrokePx = 4.5.dp.toPx()
            val arcDiameter = size.minDimension - (outerRingInset * 2f)
            val arcTopLeft = Offset(
                (size.width - arcDiameter) / 2f,
                (size.height - arcDiameter) / 2f,
            )
            val arcSize = Size(arcDiameter, arcDiameter)

            // Faint outer guide ring
            drawCircle(
                color = trackColor.copy(alpha = 0.42f),
                radius = (size.minDimension / 2f) - 2.dp.toPx(),
                style = Stroke(width = 1.dp.toPx()),
            )

            // Progress track
            drawArc(
                color = trackColor.copy(alpha = 0.7f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
            )

            // Active progress arc + tip bead
            if (animatedRatio > 0f) {
                val sweep = animatedRatio * 360f
                drawArc(
                    color = lapColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = arcStrokePx, cap = StrokeCap.Round),
                )

                val angleRad = Math.toRadians((-90.0 + sweep))
                val radius = arcDiameter / 2f
                val tipX = (size.width / 2f) + (radius * cos(angleRad)).toFloat()
                val tipY = (size.height / 2f) + (radius * sin(angleRad)).toFloat()

                drawCircle(
                    color = lapColor.copy(alpha = 0.28f),
                    radius = 8.dp.toPx(),
                    center = Offset(tipX, tipY),
                )
                drawCircle(
                    color = lapColor,
                    radius = 4.2.dp.toPx(),
                    center = Offset(tipX, tipY),
                )
            }
        }

        // Elevated crisp inner '+' button
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            tonalElevation = 1.dp,
            modifier = Modifier
                .size(innerDiameter)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    shape = CircleShape,
                )
                .background(MaterialTheme.colorScheme.surface, CircleShape),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = lapColor,
                    modifier = Modifier.size((42f * safeScale).dp),
                )
            }
        }
    }
}
