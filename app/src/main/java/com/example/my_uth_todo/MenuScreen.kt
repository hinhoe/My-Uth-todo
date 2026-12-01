package com.example.my_uth_todo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuScreen(
    userData: UserData = UserData(),
    isDarkMode: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onOpenTaskList: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onLogout: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("Tiếng Việt") }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableStateOf(if (isDarkMode) "Tối (Dark)" else "Sáng (Light)") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(20.dp)
    ) {
        // Top bar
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
                    tint = Color(0xFF2563EB),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Trang chủ",
                    color = Color(0xFF2563EB),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Menu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 1. Thẻ Profile người dùng (bấm vào để vào trang Hồ sơ)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenProfile() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDBEAFE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userData.avatarText.ifBlank { "U" },
                            color = Color(0xFF1D4ED8),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = userData.name.ifBlank { "Người dùng UTH" },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userData.email.ifBlank { "chưa có email" },
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Thẻ Cài đặt (chuyển sang trang Cài đặt riêng)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenSettings() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = Color(0xFF2563EB))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Cài đặt", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                }
                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Thẻ các mục chức năng (Lịch hẹn, Danh sách, Giao diện, Ngôn ngữ)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Lịch hẹn
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTaskList() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Lịch hẹn", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                // Danh sách
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTaskList() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = null, tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Danh sách", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                // Giao diện
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showThemeDialog = true }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Giao diện", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedTheme, fontSize = 14.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
                    }
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                // Ngôn ngữ
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Ngôn ngữ", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedLanguage, fontSize = 14.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 4. Nút Đăng xuất màu đỏ ở dưới cùng
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Đăng xuất", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Chọn ngôn ngữ") },
            text = {
                Column {
                    TextButton(onClick = { selectedLanguage = "Tiếng Việt"; showLanguageDialog = false }) {
                        Text("Tiếng Việt", fontSize = 16.sp, color = if (selectedLanguage == "Tiếng Việt") Color(0xFF2563EB) else Color(0xFF0F172A))
                    }
                    TextButton(onClick = { selectedLanguage = "English"; showLanguageDialog = false }) {
                        Text("English", fontSize = 16.sp, color = if (selectedLanguage == "English") Color(0xFF2563EB) else Color(0xFF0F172A))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Chọn giao diện") },
            text = {
                Column {
                    TextButton(onClick = {
                        selectedTheme = "Sáng (Light)"
                        showThemeDialog = false
                        onThemeChanged(false)
                    }) {
                        Text("Sáng (Light)", fontSize = 16.sp, color = if (selectedTheme == "Sáng (Light)") Color(0xFF2563EB) else Color(0xFF0F172A))
                    }
                    TextButton(onClick = {
                        selectedTheme = "Tối (Dark)"
                        showThemeDialog = false
                        onThemeChanged(true)
                    }) {
                        Text("Tối (Dark)", fontSize = 16.sp, color = if (selectedTheme == "Tối (Dark)") Color(0xFF2563EB) else Color(0xFF0F172A))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }
}
