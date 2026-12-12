package com.example.evently.presentation.timeline.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.evently.navigation.BottomNavBar
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
)

object EventlyBottomNav {
    val items = listOf(
        BottomNavItem("Beranda", Icons.Outlined.Home),
        BottomNavItem("Jelajah", Icons.Outlined.Explore),
        BottomNavItem("Tiket", Icons.Outlined.ConfirmationNumber),
        BottomNavItem("Pengumuman", Icons.Outlined.Campaign),
        BottomNavItem("Profil", Icons.Outlined.Person),
    )

    const val ANNOUNCEMENT_INDEX = 3
}

@Composable
fun EventlyBottomBar(
    selectedIndex: Int,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    items: List<BottomNavItem> = EventlyBottomNav.items,
) {
    BottomNavBar(
        selectedTab = selectedIndex,
        onTabSelected = onItemClick
    )
}

/** Tombol (+) oranye untuk menambah timeline. */
@Composable
fun TimelineFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(60.dp)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = EventlyColors.Orange,
                spotColor = EventlyColors.Orange,
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(listOf(EventlyColors.Orange, EventlyColors.OrangeLight)),
            )
            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Tambah timeline",
            tint = Color.White,
            modifier = Modifier.size(30.dp),
        )
    }
}