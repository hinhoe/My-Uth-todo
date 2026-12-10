package com.example.my_uth_todo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.my_uth_todo.ui.theme.getAppColors

@Composable
fun ActualSettingsScreen(
    isDarkMode: Boolean = false,
    themeStyle: String = "default",
    onThemeChanged: (Boolean) -> Unit = {},
    onThemeStyleChanged: (String) -> Unit = {},
    onBack: () -> Unit
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val colors = getAppColors(isDarkMode, themeStyle)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onBack() }
                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Quay lại",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Quay lại",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Cài đặt",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Thông báo ON/OFF
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = colors.textSecondary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Thông báo", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = {
                            notificationsEnabled = it
                            Toast.makeText(context, if (it) "Đã bật thông báo" else "Đã tắt thông báo", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                HorizontalDivider(color = colors.border)

                // Chế độ tối (Dark Mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = colors.textSecondary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Chế độ tối (Dark Mode)", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = {
                            onThemeChanged(it)
                            Toast.makeText(context, if (it) "Đã bật chế độ tối" else "Đã tắt chế độ tối", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                HorizontalDivider(color = colors.border)

                // Chọn Chủ đề / Màu sắc (Theme Styles)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = colors.textSecondary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Chủ đề màu sắc", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    val themes = listOf(
                        Triple("default", "Mặc định", Color(0xFF2563EB)),
                        Triple("pink", "Hồng phấn", Color(0xFFEC4899)),
                        Triple("ocean", "Xanh đại dương", Color(0xFF00B4D8)),
                        Triple("oled", "Đen OLED", Color(0xFF000000)),
                        Triple("rainbow", "Cầu vồng rực rỡ", Color(0xFFFF8906))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.forEach { (key, label, previewColor) ->
                            val isSelected = themeStyle == key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) colors.textSecondary.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable {
                                        onThemeStyleChanged(key)
                                        Toast.makeText(context, "Đã chọn chủ đề: $label", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(previewColor)
                                            .border(1.dp, colors.border, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = colors.textPrimary
                                    )
                                }
                                if (isSelected) {
                                    RadioButton(selected = true, onClick = null)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.border)

                // Báo cáo sự cố
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Toast.makeText(context, "Cảm ơn bạn đã báo cáo sự cố!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.ReportProblem, contentDescription = null, tint = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Báo cáo sự cố", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                }

                HorizontalDivider(color = colors.border)

                // Trung tâm trợ giúp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Toast.makeText(context, "Trung tâm trợ giúp UTH Todo", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Help, contentDescription = null, tint = colors.textSecondary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Trung tâm trợ giúp", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                }
            }
        }
    }
}
