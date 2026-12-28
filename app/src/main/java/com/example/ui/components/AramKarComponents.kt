package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.util.toFa
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.HillFar
import com.example.ui.theme.HillMid
import com.example.ui.theme.HillNear
import com.example.ui.theme.HillTree
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.TrackGray
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

/**
 * پس‌زمینه لطیف تپه‌های جنگلی و کاج‌ها هماهنگ با طراحی مرجع صفحه خانه آرام‌کار
 */
@Composable
fun ForestHillsBackdrop(
    modifier: Modifier = Modifier,
    topCanopy: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFEEECE1), WarmCream)
            )
        )

        if (topCanopy) {
            val canopy = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.24f)
                cubicTo(w * 0.72f, h * 0.28f, w * 0.56f, h * 0.08f, w * 0.28f, h * 0.14f)
                cubicTo(w * 0.14f, h * 0.17f, w * 0.05f, h * 0.23f, 0f, h * 0.22f)
                close()
            }
            drawPath(canopy, color = PineGreen.copy(alpha = 0.88f))
        }

        // Far hill
        val farPath = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.22f, h * 0.55f, w * 0.42f, h * 0.65f, w * 0.65f, h * 0.54f)
            cubicTo(w * 0.82f, h * 0.46f, w * 0.92f, h * 0.60f, w, h * 0.56f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farPath, color = HillFar.copy(alpha = 0.58f))

        // Mid hill
        val midPath = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.28f, h * 0.62f, w * 0.52f, h * 0.76f, w * 0.78f, h * 0.64f)
            cubicTo(w * 0.90f, h * 0.60f, w * 0.96f, h * 0.66f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(midPath, color = HillMid.copy(alpha = 0.55f))

        // Pine trees silhouette on left/right edges for calm depth
        val treePositions = listOf(0.06f, 0.11f, 0.16f, 0.86f, 0.91f, 0.96f)
        treePositions.forEachIndexed { idx, xFrac ->
            val cx = w * xFrac
            val treeBaseY = h * 0.88f
            val treeH = h * (0.20f + (idx % 3) * 0.045f)
            val halfW = w * 0.028f
            val tree = Path().apply {
                moveTo(cx, treeBaseY - treeH)
                lineTo(cx - halfW, treeBaseY)
                lineTo(cx + halfW, treeBaseY)
                close()
            }
            drawPath(tree, color = HillTree.copy(alpha = 0.30f))
        }

        // Near soft hill fading into cream
        val nearPath = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.30f, h * 0.76f, w * 0.66f, h * 0.90f, w, h * 0.80f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearPath, color = HillNear.copy(alpha = 0.34f))

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.55f to Color.Transparent,
                    1.0f to WarmCream
                )
            )
        )
    }
}

@Composable
fun AramKarCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmWhite,
    borderColor: Color = WarmBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color = SoftSage,
    contentColor: Color = ForestDeep,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun CircularPercentRing(
    progress: Float,
    modifier: Modifier = Modifier,
    ringSize: Dp = 68.dp,
    strokeWidth: Dp = 6.dp,
    activeColor: Color = EmeraldAccent,
    trackColor: Color = TrackGray,
    centerText: String? = null
) {
    val clamped = progress.coerceIn(0f, 1f)
    val label = centerText ?: "${(clamped * 100).toInt().toFa()}٪"
    Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PineGreen
        )
    }
}

@Composable
fun CalmLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = EmeraldAccent,
    trackColor: Color = TrackGray
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50)),
        color = color,
        trackColor = trackColor,
        drawStopIndicator = {}
    )
}

@Composable
fun SectionHeaderRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun CalmEmptyState(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    AramKarCard(
        modifier = modifier,
        containerColor = WarmWhite,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SoftSage),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PineGreen
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (action != null) {
                Spacer(Modifier.height(14.dp))
                action()
            }
        }
    }
}
