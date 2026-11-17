package com.example.evently.features.attendance.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BottomNavDestination(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Outlined.Home),
    EXPLORE("Jelajahi", Icons.Outlined.Explore),
    CERTIFICATE("Sertifikat", Icons.Outlined.WorkspacePremium),
    PROFILE("Profil", Icons.Outlined.AccountCircle)
}

@Composable
fun EventlyBottomBar(
    selected: BottomNavDestination = BottomNavDestination.CERTIFICATE,
    onItemSelected: (BottomNavDestination) -> Unit = {}
) {
    val orange = Color(0xFFF97316)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavDestination.entries.forEach { dest ->
                val isSelected = dest == selected
                Column(
                    modifier = Modifier
                        .clickable { onItemSelected(dest) }
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Indicator bar oranye di atas tab aktif persis seperti desain
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(orange)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Icon(
                        dest.icon,
                        contentDescription = dest.label,
                        modifier = Modifier.size(22.dp),
                        tint = if (isSelected) orange else Color(0xFF9CA3AF)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = dest.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) orange else Color(0xFF9CA3AF)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EventlyBottomBarPreview() {
    EventlyBottomBar()
}
