package com.example.apphotrohoctap.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

private val SettingsBg = Color(0xFFFCF8FF)
private val SettingsInk = Color(0xFF1A1A2A)
private val SettingsText = Color(0xFF464555)
private val SettingsMuted = Color(0xFF767586)
private val SettingsBrand = Color(0xFF4143D5)
private val SettingsPale = Color(0xFFE8E6FC)
private val SettingsCardShadow = Color(0x0F5B5FEF)

@Composable
fun StudyFlowSettingsScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(application))

    val deadlineReminder by viewModel.isDeadlineReminderEnabled.collectAsState()
    val useAlarmSound by viewModel.useAlarmSound.collectAsState()
    val classReminder by viewModel.isClassReminderEnabled.collectAsState()
    var isLoggingOut by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var logoutConfirmText by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.toggleDeadlineReminder(true)
            android.widget.Toast.makeText(context, "Đã bật thông báo", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            android.widget.Toast.makeText(context, "Cần quyền thông báo để bật nhắc nhở", android.widget.Toast.LENGTH_SHORT).show()
            viewModel.toggleDeadlineReminder(false)
        }
    }

    Column(Modifier.fillMaxSize().background(SettingsBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(onClick = onBack, modifier = Modifier.size(44.dp), color = Color.Transparent, shape = CircleShape) {
                Box(contentAlignment = Alignment.Center) { Text("‹", fontSize = 30.sp, color = SettingsInk) }
            }
            Spacer(Modifier.width(8.dp))
            Text("Cài đặt", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = SettingsInk)
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            SettingsSectionHeader("TÀI KHOẢN", "Đã xác minh SV")
            SettingsCard {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val sessionManager = com.example.apphotrohoctap.data.SessionManager(context)
                    val rawFullName = sessionManager.getRegisteredFullName()
                    val fullName = if (rawFullName.isNullOrBlank()) "Sinh viên" else if (rawFullName.contains("@")) rawFullName.substringBefore("@") else rawFullName
                    val email = sessionManager.getUserEmail() ?: "student@sis.hust.edu.vn"
                    val initials = fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.takeLast(2).joinToString("").ifBlank { "SV" }
                    
                    Box {
                        Surface(color = SettingsPale, shape = CircleShape) {
                            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) { Text(initials, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SettingsBrand) }
                        }
                        Box(Modifier.align(Alignment.BottomEnd).padding(1.dp).size(13.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(fullName, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = SettingsInk)
                            Text("✦", fontSize = 12.sp, color = SettingsBrand)
                        }
//                        Text("K66 - Khoa Công nghệ Thông tin", fontSize = 10.sp, lineHeight = 14.sp, color = SettingsText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(email, fontSize = 10.sp, lineHeight = 14.sp, color = SettingsMuted)
                    }
//                    SettingsPill("Chỉnh sửa", SettingsPale, SettingsBrand)
                }
            }

            Spacer(Modifier.height(22.dp))
            SettingsSectionHeader("THÔNG BÁO", "Âm thanh & Rung")
            SettingsCard {
                SettingsToggleRow("home_alarm.svg", "Nhắc nhở Deadline & Hạn chót", "Thông báo đẩy khi sắp đến hạn", deadlineReminder) { checked ->
                    if (checked) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.toggleDeadlineReminder(true)
                            android.widget.Toast.makeText(context, "Đã bật thông báo", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        viewModel.toggleDeadlineReminder(false)
                    }
                }
                SettingsDivider()
                SettingsToggleRow("home_alert.svg", "Âm thanh kiểu báo thức", "Phát chuông báo thức lớn khi có deadline", useAlarmSound) { checked ->
                    viewModel.toggleUseAlarmSound(checked)
                }
                SettingsDivider()
                SettingsToggleRow("home_classroom.svg", "Nhắc nhở Buổi học", "Báo trước giờ vào lớp & số phòng…", classReminder) { viewModel.toggleClassReminder(it) }
                SettingsDivider()
                SettingsNavigationRow("home_clock.svg", "Báo trước thời gian", "Áp dụng cho tất cả bài học", "Trước 60 phút")
            }

            Spacer(Modifier.height(22.dp))
            // Mục Đồng bộ Đám mây (Firebase Firestore Two-way Sync)
            SettingsSectionHeader("ĐỒNG BỘ ĐÁM MÂY", "Firebase Firestore")
            SettingsCard {
                val syncState by viewModel.syncState.collectAsStateWithLifecycle()

                LaunchedEffect(syncState) {
                    when (val state = syncState) {
                        is SettingsViewModel.SyncState.Success -> {
                            android.widget.Toast.makeText(context, state.message, android.widget.Toast.LENGTH_LONG).show()
                            viewModel.resetSyncState()
                        }
                        is SettingsViewModel.SyncState.Error -> {
                            android.widget.Toast.makeText(context, "Lỗi: ${state.message}", android.widget.Toast.LENGTH_LONG).show()
                            viewModel.resetSyncState()
                        }
                        else -> {}
                    }
                }

                SettingsNavigationRow(
                    icon = "focus_cycle.svg",
                    title = "Đồng bộ hóa dữ liệu (Sync)",
                    subtitle = "Lưu và hợp nhất dữ liệu trên tất cả thiết bị",
                    trailing = if (syncState is SettingsViewModel.SyncState.Loading) "Đang đồng bộ..." else "Đồng bộ ngay",
                    onClick = {
                        viewModel.syncDataWithCloud()
                    }
                )
            }

            Spacer(Modifier.height(22.dp))
            SettingsSectionHeader("HỆ THỐNG")
            SettingsCard {
                SettingsNavigationRow("home_alert.svg", "Thử nghiệm nhắc nhở ngay", null, "TEST", onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.triggerTestReminder(context)
                        android.widget.Toast.makeText(context, "🔔 Đã phát chuông & thông báo thử nghiệm!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                })
                SettingsDivider()
                SettingsNavigationRow(
                    icon = "back.svg", 
                    title = "Đăng xuất tài khoản", 
                    subtitle = null, 
                    trailing = if (isLoggingOut) "Đang xử lý..." else "›", 
                    danger = true, 
                    onClick = {
                        if (!isLoggingOut) showLogoutDialog = true
                    }
                )
            }
            Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("♧  StudyFlow for Students", fontSize = 10.sp, color = SettingsMuted)
                Text("Thiết kế tối ưu cho sinh viên đại học", fontSize = 9.sp, color = SettingsMuted)
            }
        }
    }

    if (showLogoutDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Đăng xuất tài khoản", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cảnh báo: Hành động này sẽ xóa toàn bộ dữ liệu cục bộ trên máy của bạn. Hãy đảm bảo bạn đã đồng bộ dữ liệu lên đám mây.", fontSize = 14.sp)
                    Text("Để xác nhận, vui lòng nhập chữ 'XAC NHAN' (Viết hoa, không dấu) vào ô bên dưới:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    androidx.compose.material3.OutlinedTextField(
                        value = logoutConfirmText,
                        onValueChange = { logoutConfirmText = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("XAC NHAN") }
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = {
                        showLogoutDialog = false
                        isLoggingOut = true
                        
                        viewModel.clearAllUserData {
                            val sessionManager = com.example.apphotrohoctap.data.SessionManager(context)
                            sessionManager.clearSession()
                            isLoggingOut = false
                            onLogout()
                        }
                    },
                    enabled = logoutConfirmText == "XAC NHAN",
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A))
                ) {
                    Text("Đăng xuất vĩnh viễn")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showLogoutDialog = false; logoutConfirmText = "" }) {
                    Text("Hủy", color = SettingsMuted)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String, trailing: String? = null, statusColor: Color = SettingsBrand) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 9.sp, lineHeight = 14.sp, letterSpacing = .25.sp, fontWeight = FontWeight.SemiBold, color = SettingsMuted, maxLines = 1)
        trailing?.let { Text(it, fontSize = 9.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, color = statusColor, maxLines = 1) }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(20.dp), spotColor = SettingsCardShadow),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
private fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(SettingsPale))
}

@Composable
private fun SettingsIconTile(icon: String, background: Color = SettingsPale, foreground: Color = SettingsBrand) {
    Surface(color = background, shape = RoundedCornerShape(12.dp)) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { 
            SettingsIcon(assetName = icon, modifier = Modifier.size(20.dp), contentDescription = "") 
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: String, 
    title: String, 
    subtitle: String?, 
    trailing: String, 
    trailingColor: Color = SettingsBrand, 
    danger: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val color = if (danger) Color(0xFFBA1A1A) else SettingsInk
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp), 
        verticalAlignment = Alignment.CenterVertically, 
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconTile(icon, if (danger) Color(0xFFFFE9E7) else SettingsPale, if (danger) Color(0xFFBA1A1A) else SettingsBrand)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            subtitle?.let { Text(it, fontSize = 9.sp, lineHeight = 14.sp, color = SettingsMuted, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Text(trailing, fontSize = if (trailing.length > 14) 8.sp else 9.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, color = if (danger) Color(0xFFBA1A1A) else trailingColor, maxLines = 1)
        val now = System.currentTimeMillis()
        val semesterLabel = com.example.apphotrohoctap.ui.common.AcademicCalendar.semesterLabelShort(now)
        if (trailing == "›" || trailing == semesterLabel || trailing == "Tiêu chuẩn (M)") Text("›", fontSize = 14.sp, color = SettingsMuted)
    }
}

@Composable
private fun SettingsToggleRow(icon: String, title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsIconTile(icon)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = SettingsInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 9.sp, lineHeight = 14.sp, color = SettingsMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        SettingsSwitch(checked, onCheckedChange)
    }
}

@Composable
private fun SettingsSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(onClick = { onCheckedChange(!checked) }, modifier = Modifier.width(48.dp).height(24.dp), color = if (checked) SettingsBrand else Color(0xFFE3E0F7), shape = CircleShape) {
        Box(Modifier.fillMaxSize().padding(horizontal = 2.dp), contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(20.dp).clip(CircleShape).background(Color.White))
        }
    }
}

@Composable
private fun SettingsPill(text: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 9.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, color = foreground)
    }
}

@Composable
private fun SettingsIcon(assetName: String, modifier: Modifier, contentDescription: String) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data("file:///android_asset/studyflow/$assetName")
            .decoderFactory(SvgDecoder.Factory())
            .build(),
        contentDescription = contentDescription.takeIf(String::isNotBlank),
        modifier = modifier
    )
}


