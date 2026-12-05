package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPxioGlass

@Composable
fun rememberShimmerBrush(): Brush {
  val glass = LocalPxioGlass.current
  val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
  val translateX by
    transition.animateFloat(
      initialValue = -400f,
      targetValue = 1200f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1250, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "shimmer_x",
    )

  return Brush.linearGradient(
    colors = listOf(glass.shimmerBase, glass.shimmerHighlight, glass.shimmerBase),
    start = Offset(translateX, 0f),
    end = Offset(translateX + 420f, 180f),
  )
}

@Composable
fun SkeletonBox(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(12.dp),
) {
  val brush = rememberShimmerBrush()
  Box(modifier = modifier.clip(shape).background(brush))
}

@Composable
fun SkeletonHistoryList(
  modifier: Modifier = Modifier,
  count: Int = 5,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    repeat(count) {
      LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SkeletonBox(modifier = Modifier.size(44.dp), shape = CircleShape)
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(12.dp))
          }
          SkeletonBox(modifier = Modifier.width(52.dp).height(24.dp), shape = CircleShape)
        }
      }
    }
  }
}

@Composable
fun SkeletonDecodeCard(
  message: String,
  modifier: Modifier = Modifier,
) {
  LiquidGlassCard(modifier = modifier.fillMaxWidth(), elevated = true) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SkeletonBox(modifier = Modifier.size(40.dp), shape = CircleShape)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
          Text(
            text = message,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          SkeletonBox(modifier = Modifier.fillMaxWidth(0.5f).height(10.dp))
        }
      }
      SkeletonBox(modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SkeletonBox(modifier = Modifier.weight(1f).height(44.dp), shape = CircleShape)
        SkeletonBox(modifier = Modifier.weight(1f).height(44.dp), shape = CircleShape)
      }
    }
  }
}

@Composable
fun SkeletonCameraBackdrop(modifier: Modifier = Modifier) {
  val brush = rememberShimmerBrush()
  Box(modifier = modifier.background(brush))
}
