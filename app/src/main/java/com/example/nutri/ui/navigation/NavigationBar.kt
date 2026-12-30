package com.example.nutri.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutri.data.model.NutriDestination
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriSurfaceGlass
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTheme

/**
 * Floating frosted bottom navigation bar with 5 destinations:
 * Nutrition, Plan, AI Auto-Plan, Insights, and Profile.
 *
 * The active item sits inside a solid 48.dp orange circle with a white icon;
 * inactive items use crisp dark outline icons. The center AI Auto-Plan item
 * carries a delicate warm peach radial aura matching the Nutri AI reference UI.
 */
@Composable
fun NutriBottomNavigationBar(
    selectedDestination: NutriDestination,
    onDestinationSelected: (NutriDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(64.dp),
            shape = CircleShape,
            color = NutriSurfaceGlass,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.92f)
            )
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.88f),
                                Color(0xF0F4F5F7)
                            )
                        )
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NutriDestination.entries.forEach { destination ->
                        val isSelected = destination == selectedDestination
                        NutriNavItem(
                            destination = destination,
                            isSelected = isSelected,
                            onClick = { onDestinationSelected(destination) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NutriNavItem(
    destination: NutriDestination,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isAiCenter = destination == NutriDestination.AutoPlan
    val icon: ImageVector = when (destination) {
        NutriDestination.Nutrition -> NutriIcons.Home
        NutriDestination.Plan -> NutriIcons.ClipboardPlan
        NutriDestination.AutoPlan -> if (isSelected) NutriIcons.SparkleFilled else NutriIcons.Sparkle
        NutriDestination.Insights -> NutriIcons.Compass
        NutriDestination.Profile -> NutriIcons.Person
    }

    val circleSize by animateDpAsState(
        targetValue = if (isSelected) 48.dp else 44.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "navCircleSize"
    )
    val circleColor by animateColorAsState(
        targetValue = if (isSelected) NutriOrange else Color.Transparent,
        label = "navCircleColor"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White
            isAiCenter -> Color(0xFFEA580C)
            else -> NutriTextPrimary
        },
        label = "navIconTint"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics {
                contentDescription = destination.label
                selected = isSelected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle warm peach halo behind center AI Auto-Plan icon when inactive
        if (isAiCenter && !isSelected) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x55F97316),
                                Color(0x22FDBA74),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        Box(
            modifier = Modifier
                .size(circleSize)
                .background(color = circleColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(name = "Bottom Bar — Nutrition Active", showBackground = false)
@Composable
private fun NutriBottomBarNutritionPreview() {
    NutriTheme {
        NutriBottomNavigationBar(
            selectedDestination = NutriDestination.Nutrition,
            onDestinationSelected = {}
        )
    }
}

@Preview(name = "Bottom Bar — AI Auto-Plan Active", showBackground = false)
@Composable
private fun NutriBottomBarAiPreview() {
    NutriTheme {
        NutriBottomNavigationBar(
            selectedDestination = NutriDestination.AutoPlan,
            onDestinationSelected = {}
        )
    }
}

@Preview(name = "Bottom Bar — Profile Active", showBackground = false)
@Composable
private fun NutriBottomBarProfilePreview() {
    NutriTheme {
        Box(modifier = Modifier.background(NutriBorder.copy(alpha = 0.25f))) {
            NutriBottomNavigationBar(
                selectedDestination = NutriDestination.Profile,
                onDestinationSelected = {}
            )
        }
    }
}
