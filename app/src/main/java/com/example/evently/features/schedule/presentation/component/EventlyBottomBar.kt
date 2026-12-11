package com.example.evently.presentation.timeline.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    /** Tab "Pengumuman" aktif di halaman Timeline. */
    const val ANNOUNCEMENT_INDEX = 3
}

/**
 * Bottom bar 5 tab. Setiap tab bisa diketuk ([onItemClick] dipanggil), tetapi saat ini
 * belum ada aksi navigasi yang dipasang di pemanggil.
 */
@Composable
fun EventlyBottomBar(
    selectedIndex: Int,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    items: List<BottomNavItem> = EventlyBottomNav.items,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFEFEDEA)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = if (selected) EventlyColors.Orange else EventlyColors.Muted
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onItemClick(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Box(
                            Modifier
                                .align(Alignment.TopCenter)
                                .width(28.dp)
                                .height(3.dp)
                                .background(
                                    EventlyColors.Orange,
                                    RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp),
                                ),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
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
