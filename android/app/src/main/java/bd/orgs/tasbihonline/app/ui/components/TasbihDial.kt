package bd.orgs.tasbihonline.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bd.orgs.tasbihonline.app.domain.model.LapProgress
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive circular Tasbih dial displaying bead markers, animated progress ring,
 * current count, round progress, and touch target for effortless single-handed counting.
 */
@Composable
fun TasbihDial(
    count: Int,
    target: Int,
    lapProgress: LapProgress,
    scaleFactor: Float,
    reducedMotion: Boolean,
    roundLabel: String,
    tapHint: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = LocalSanctuaryColors.current
    val lapColor = extraColors.lapColors[lapProgress.colorIndex % extraColors.lapColors.size]
    val trackColor = extraColors.ringTrack
    val goldColor = extraColors.gold

    val animatedRatio by animateFloatAsState(
        targetValue = lapProgress.ratio.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) spring(stiffness = 10_000f) else spring(stiffness = 450f),
        label = "tasbihDialSweep",
    )

    val dialDiameter = (248f * scaleFactor.coerceIn(0.8f, 1.3f)).dp
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dialDiameter)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = lapColor),
                role = Role.Button,
                onClickLabel = tapHint,
                onClick = onTap,
            )
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "$count, $roundLabel ${lapProgress.round}, ${lapProgress.step} / $target"
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize().padding(14.dp)) {
            val strokePx = 12.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Background track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active progress arc
            if (animatedRatio > 0f) {
                drawArc(
                    color = lapColor,
                    startAngle = -90f,
                    sweepAngle = animatedRatio * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }

            // Subtle 33-bead ring dots along outer perimeter when target <= 100
            val beadCount = if (target <= 33) target else 33
            val radius = (size.minDimension / 2f) - inset
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until beadCount) {
                val angleRad = Math.toRadians((-90.0 + (360.0 * i / beadCount)))
                val cx = center.x + (radius * cos(angleRad)).toFloat()
                val cy = center.y + (radius * sin(angleRad)).toFloat()
                val isReached = (i.toFloat() / beadCount) < animatedRatio
                drawCircle(
                    color = if (isReached) goldColor else trackColor.copy(alpha = 0.85f),
                    radius = if (isReached) 2.5.dp.toPx() else 1.8.dp.toPx(),
                    center = Offset(cx, cy),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Text(
                text = "$roundLabel ${lapProgress.round}",
                style = MaterialTheme.typography.labelLarge,
                color = goldColor,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (54f * scaleFactor.coerceIn(0.85f, 1.2f)).sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${lapProgress.step} / $target",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
