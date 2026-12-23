package com.example.nutri.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.model.ProfileUiState
import com.example.nutri.data.model.SettingsIconType
import com.example.nutri.data.model.SettingsItem
import com.example.nutri.data.model.UserProfile
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriAvatar
import com.example.nutri.ui.components.NutriCircleIconButton
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriGreenSoft
import com.example.nutri.ui.theme.NutriGreenText
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriPeach
import com.example.nutri.ui.theme.NutriSkyBlue
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.NutriTheme

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEditProfileClick: () -> Unit,
    onAddDeviceClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    onSettingClick: (SettingsItem) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NutriCanvas)
    ) {
        val horizontalPadding = when {
            maxWidth < 360.dp -> 14.dp
            maxWidth > 600.dp -> 28.dp
            else -> 18.dp
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "top_bar") {
                ProfileTopBar(onLogoutClick = onLogoutClick)
            }

            item(key = "profile_header") {
                ProfileHeaderSection(
                    user = uiState.user,
                    onEditProfileClick = onEditProfileClick,
                    onAddDeviceClick = onAddDeviceClick
                )
            }

            item(key = "header_divider") {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    thickness = 1.dp,
                    color = NutriDivider
                )
            }

            if (uiState.showPremiumBanner && !uiState.user.isPremium) {
                item(key = "premium_banner") {
                    PremiumUpgradeBanner(onClick = onUpgradeClick)
                }
            } else if (uiState.user.isPremium) {
                item(key = "premium_active") {
                    PremiumActiveBadgeCard()
                }
            }

            item(key = "settings_list") {
                SettingsGroupCard(
                    items = uiState.settingsItems,
                    onItemClick = onSettingClick
                )
            }
        }
    }
}

@Composable
private fun ProfileTopBar(onLogoutClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        NutriCircleIconButton(
            icon = NutriIcons.Logout,
            contentDescription = "Log out",
            onClick = onLogoutClick,
            visualSize = 42.dp,
            iconSize = 19.dp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHeaderSection(
    user: UserProfile,
    onEditProfileClick: () -> Unit,
    onAddDeviceClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NutriAvatar(
            displayName = user.displayName,
            size = 76.dp,
            shape = RoundedCornerShape(16.dp),
            borderColor = Color.White
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = user.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = NutriIcons.Crown,
                    contentDescription = if (user.isPremium) "Premium member" else "Standard member",
                    tint = if (user.isPremium) NutriOrange else NutriTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = NutriIcons.Mail,
                    contentDescription = null,
                    tint = NutriTextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = NutriTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfileActionPill(
                    label = "Edit Profile",
                    icon = NutriIcons.EditPencil,
                    textColor = NutriTextPrimary,
                    iconTint = NutriTextPrimary,
                    containerColor = NutriSurface,
                    borderColor = NutriBorder,
                    onClick = onEditProfileClick
                )

                ProfileActionPill(
                    label = if (user.connectedDevicesCount > 1) {
                        "Add Device (${user.connectedDevicesCount})"
                    } else {
                        "Add Device"
                    },
                    icon = NutriIcons.PlusCircle,
                    textColor = NutriGreenText,
                    iconTint = NutriGreenText,
                    containerColor = NutriGreenSoft,
                    borderColor = NutriGreenText.copy(alpha = 0.25f),
                    onClick = onAddDeviceClick
                )
            }
        }
    }
}

@Composable
private fun ProfileActionPill(
    label: String,
    icon: ImageVector,
    textColor: Color,
    iconTint: Color,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PremiumUpgradeBanner(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        0.0f to NutriPeach,
                        0.38f to Color(0xFFFFFFFF),
                        0.68f to Color(0xFFF6FAFF),
                        1.0f to NutriSkyBlue
                    )
                )
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(NutriOrangeSoft.copy(alpha = 0.9f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NutriIcons.Crown,
                        contentDescription = null,
                        tint = NutriOrange,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Upgrade To Premium",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriTextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Please upgrade to premium to enjoy maximum benefits of Nutri AI.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = NutriTextSecondary
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = NutriIcons.ChevronRight,
                    contentDescription = "Upgrade",
                    tint = NutriTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PremiumActiveBadgeCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NutriOrangeSoft,
        border = BorderStroke(1.dp, NutriOrange.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NutriOrange, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NutriIcons.Crown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nutri AI Premium Active",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    )
                )
                Text(
                    text = "Unlimited AI Auto-Plans & deep metabolic insights unlocked.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = NutriTextSecondary
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    items: List<SettingsItem>,
    onItemClick: (SettingsItem) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NutriSurface,
        border = BorderStroke(1.dp, NutriBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                SettingsRow(
                    item = item,
                    onClick = { onItemClick(item) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 1.dp,
                        color = NutriDivider
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    item: SettingsItem,
    onClick: () -> Unit
) {
    val icon = when (item.iconType) {
        SettingsIconType.Preference -> NutriIcons.Sliders
        SettingsIconType.Account -> NutriIcons.Person
        SettingsIconType.HelpFeedback -> NutriIcons.HelpCircle
        SettingsIconType.AiCompanion -> NutriIcons.Sparkle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(NutriSurfaceMuted, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NutriTextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = NutriTextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = NutriTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = NutriIcons.ChevronRight,
            contentDescription = null,
            tint = NutriTextPrimary,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Preview(
    name = "Profile — Standard Phone",
    device = "spec:width=411dp,height=891dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun ProfileScreenStandardPreview() {
    NutriTheme {
        ProfileScreen(
            uiState = NutriSampleData.profile,
            onEditProfileClick = {},
            onAddDeviceClick = {},
            onUpgradeClick = {},
            onSettingClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(
    name = "Profile — Compact Phone",
    device = "spec:width=340dp,height=740dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun ProfileScreenCompactPreview() {
    NutriTheme {
        ProfileScreen(
            uiState = NutriSampleData.profile,
            onEditProfileClick = {},
            onAddDeviceClick = {},
            onUpgradeClick = {},
            onSettingClick = {},
            onLogoutClick = {}
        )
    }
}
