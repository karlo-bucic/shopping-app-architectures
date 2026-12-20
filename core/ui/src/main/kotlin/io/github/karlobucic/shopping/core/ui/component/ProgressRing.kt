package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

/** Ring with "bought/all" inside, or a full circle with a check mark when the list is completed. */
@Composable
fun ProgressRing(
    boughtCount: Int,
    itemCount: Int,
    isCompleted: Boolean,
    colors: GroupColors,
    modifier: Modifier = Modifier,
) {
    if (isCompleted) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(RingSize)
                .background(colors.accent, CircleShape),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    } else {
        val progress = if (itemCount == 0) 0f else boughtCount.toFloat() / itemCount
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(RingSize)
                .drawBehind {
                    val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    val inset = stroke.width / 2
                    val topLeft = Offset(inset, inset)
                    val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                    drawArc(colors.track, 0f, 360f, useCenter = false, topLeft, arcSize, style = stroke)
                    if (progress > 0f) {
                        drawArc(colors.accent, -90f, 360f * progress, useCenter = false, topLeft, arcSize, style = stroke)
                    }
                },
        ) {
            Text(
                text = "$boughtCount/$itemCount",
                style = MaterialTheme.typography.labelSmall,
                color = colors.content,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 11.sp, stepSize = 0.5.sp),
                modifier = Modifier.padding(horizontal = 7.dp),
            )
        }
    }
}

private val RingSize = 44.dp
