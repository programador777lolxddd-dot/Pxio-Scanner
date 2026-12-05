package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HudGlassActive
import com.example.ui.theme.HudGlassBorder
import com.example.ui.theme.HudGlassFill
import com.example.ui.theme.LocalPxioGlass

/**
 * Ambient refractive Liquid Glass background mesh drawn behind standard screens.
 */
@Composable
fun LiquidGlassBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val bg = MaterialTheme.colorScheme.background
  val glass = LocalPxioGlass.current
  Box(
    modifier =
      modifier.fillMaxSize().background(bg).drawBehind {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(glass.meshAccentOne, Color.Transparent),
              center = Offset(size.width * 0.15f, size.height * 0.12f),
              radius = size.maxDimension * 0.55f,
            )
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(glass.meshAccentTwo, Color.Transparent),
              center = Offset(size.width * 0.88f, size.height * 0.72f),
              radius = size.maxDimension * 0.6f,
            )
        )
      },
    content = content,
  )
}

/**
 * Translucent frosted surface with specular top-left highlight border.
 */
@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalPxioGlass.current
  val fill = if (elevated) glass.glassFillElevated else glass.glassFill
  val borderBrush =
    Brush.linearGradient(
      colors = listOf(glass.borderHighlight, glass.borderSubtle, glass.borderHighlight.copy(alpha = 0.25f))
    )

  Surface(
    modifier =
      modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    shape = shape,
    color = fill,
    tonalElevation = if (elevated) 4.dp else 1.dp,
  ) {
    Box(content = content)
  }
}

/**
 * High-contrast dark-tinted translucent pill button for live Camera/Scanner HUD overlays.
 */
@Composable
fun HudGlassIconButton(
  onClick: () -> Unit,
  icon: ImageVector,
  contentDescription: String,
  modifier: Modifier = Modifier,
  active: Boolean = false,
  enabled: Boolean = true,
  size: Dp = 48.dp,
) {
  val containerColor by
    animateColorAsState(
      targetValue =
        when {
          !enabled -> HudGlassFill.copy(alpha = 0.35f)
          active -> HudGlassActive
          else -> HudGlassFill
        },
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "hud_button_bg",
    )
  val iconTint =
    when {
      !enabled -> Color.White.copy(alpha = 0.38f)
      active -> Color(0xFF04263A)
      else -> Color.White
    }

  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = CircleShape,
    color = containerColor,
    border = BorderStroke(1.dp, if (active) Color.White.copy(alpha = 0.65f) else HudGlassBorder),
    modifier = modifier.size(size).minimumInteractiveComponentSize(),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

/**
 * High-contrast frosted HUD pill with icon + label (used over camera feed).
 */
@Composable
fun HudGlassPill(
  onClick: () -> Unit,
  icon: ImageVector,
  label: String,
  modifier: Modifier = Modifier,
  active: Boolean = false,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = if (active) HudGlassActive else HudGlassFill,
    border = BorderStroke(1.dp, HudGlassBorder),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (active) Color(0xFF04263A) else Color.White,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (active) Color(0xFF04263A) else Color.White,
        maxLines = 1,
      )
    }
  }
}

data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

/**
 * Floating Liquid Glass bottom navigation bar respecting system navigation bar insets.
 */
@Composable
fun LiquidGlassBottomBar(
  items: List<NavDestinationItem>,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  overDarkCamera: Boolean,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPxioGlass.current
  val barFill =
    if (overDarkCamera) Color(0xBF0B1324) else glass.glassFillElevated
  val barBorder =
    if (overDarkCamera) {
      Brush.linearGradient(listOf(Color(0x52FFFFFF), Color(0x2638BDF8)))
    } else {
      Brush.linearGradient(listOf(glass.borderHighlight, glass.borderSubtle))
    }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = barFill,
      tonalElevation = 6.dp,
      modifier =
        Modifier
          .widthIn(max = 560.dp)
          .fillMaxWidth()
          .border(1.dp, barBorder, RoundedCornerShape(28.dp)),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEach { item ->
          val selected = currentRoute == item.route
          val pillColor by
            animateColorAsState(
              targetValue =
                when {
                  selected && overDarkCamera -> Color(0x3838BDF8)
                  selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                  else -> Color.Transparent
                },
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "nav_pill",
            )
          val contentColor by
            animateColorAsState(
              targetValue =
                when {
                  selected && overDarkCamera -> Color(0xFF7DD3FC)
                  selected -> MaterialTheme.colorScheme.primary
                  overDarkCamera -> Color.White.copy(alpha = 0.72f)
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "nav_tint",
            )

          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(pillColor)
                .clickable { onNavigate(item.route) }
                .minimumInteractiveComponentSize()
                .testTag(item.testTag)
                .semantics(mergeDescendants = true) {}
                .padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Adaptive NavigationRail for medium and expanded screens (tablets & foldables).
 */
@Composable
fun LiquidGlassNavRail(
  items: List<NavDestinationItem>,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    modifier = modifier,
    containerColor = LocalPxioGlass.current.glassFillElevated,
  ) {
    Spacer(modifier = Modifier.weight(1f))
    items.forEach { item ->
      val selected = currentRoute == item.route
      NavigationRailItem(
        selected = selected,
        onClick = { onNavigate(item.route) },
        icon = {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
          )
        },
        label = {
          Text(
            text = item.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        modifier = Modifier.testTag(item.testTag),
      )
    }
    Spacer(modifier = Modifier.weight(1f))
  }
}
