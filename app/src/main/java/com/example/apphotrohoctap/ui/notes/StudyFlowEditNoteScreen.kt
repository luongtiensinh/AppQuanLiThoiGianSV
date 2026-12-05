package com.example.apphotrohoctap.ui.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apphotrohoctap.data.NoteEntity
import androidx.compose.ui.unit.sp

private val EditNoteBackground = Color(0xFFFCF8FF)
private val EditNoteInk = Color(0xFF1A1A2A)
private val EditNoteText = Color(0xFF464555)
private val EditNoteMuted = Color(0xFF767586)
private val EditNoteBrand = Color(0xFF4143D5)
private val EditNoteBright = Color(0xFF5B5FEF)
private val EditNotePale = Color(0xFFEFECFF)

private data class EditNoteLabelColor(val name: String, val color: Color)

private val editNoteLabelColors = listOf(
    EditNoteLabelColor("Màu chàm", Color(0xFF5B5FEF)),
    EditNoteLabelColor("Màu xanh dương", Color(0xFF3B82F6)),
    EditNoteLabelColor("Màu lục ngọc", Color(0xFF10B981)),
    EditNoteLabelColor("Màu hổ phách", Color(0xFFF59E0B)),
    EditNoteLabelColor("Màu hồng hoa hồng", Color(0xFFF43F5E)),
    EditNoteLabelColor("Màu tím biếc", Color(0xFF8B5CF6))
)

@Composable
fun StudyFlowEditNoteScreen(noteId: Long, onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val viewModel: NotesViewModel = viewModel(factory = NotesViewModelFactory(context))
    val notesEntities by viewModel.notes.collectAsState()
    
    val currentNote = notesEntities.find { it.id == noteId }

    var title by remember(currentNote) { mutableStateOf(currentNote?.title ?: "") }
    var body by remember(currentNote) { mutableStateOf(currentNote?.content ?: "") }
    var selectedCourse by remember(currentNote) { mutableStateOf(currentNote?.courseName ?: "") }
    
    val initialColorIndex = remember(currentNote) {
        val colorKey = currentNote?.colorKey ?: ""
        editNoteLabelColors.indexOfFirst { item ->
            val hex = String.format("#%06X", (0xFFFFFF and item.color.toArgb()))
            hex.equals(colorKey, ignoreCase = true)
        }.takeIf { it >= 0 } ?: 0
    }
    var selectedLabelColor by remember(currentNote) { mutableIntStateOf(initialColorIndex) }
    var courseMenuExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    if (currentNote == null) {
        return
    }

    var isSaving by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(EditNoteBackground).imePadding()) {
        EditorTopBar(
            onBack = onBack, 
            onSave = onSaveBlock@{
                if (isSaving) return@onSaveBlock
                isSaving = true
                
                if (title.isBlank()) {
                    android.widget.Toast.makeText(context, "Vui lòng nhập tiêu đề ghi chú", android.widget.Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@onSaveBlock
                }
                
                val argb = editNoteLabelColors[selectedLabelColor].color.toArgb()
                val hexColor = String.format("#%06X", (0xFFFFFF and argb))
                
                val updatedNote = currentNote.copy(
                    title = title.trim(),
                    content = body.trim(),
                    courseName = selectedCourse.trim(),
                    colorKey = hexColor,
                    updatedAt = System.currentTimeMillis()
                )
                viewModel.updateNote(updatedNote) { success ->
                    isSaving = false
                    if (success) {
                        android.widget.Toast.makeText(context, "Đã lưu thay đổi", android.widget.Toast.LENGTH_SHORT).show()
                        onBack()
                    } else {
                        android.widget.Toast.makeText(context, "Lỗi lưu dữ liệu. Vui lòng thử lại.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDelete = { showDeleteDialog = true }
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Guidance Banner cho Chỉnh sửa ghi chú
            Surface(color = Color(0xFFE8E6FC), shape = RoundedCornerShape(20.dp), shadowElevation = 2.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = EditNoteBrand, shape = RoundedCornerShape(12.dp)) {
                        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { 
                            Text("✏️", fontSize = 18.sp) 
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chỉnh sửa ghi chú", fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = EditNoteInk)
                        Text(
                            "Cập nhật nội dung, thay đổi màu sắc hoặc gắn nhãn môn học mới cho ghi chú của bạn.",
                            modifier = Modifier.padding(top = 4.dp),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = EditNoteText
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(Modifier.padding(16.dp)) {
                    TextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        placeholder = { Text("Tiêu đề ghi chú", fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA7A6B4)) },
                        textStyle = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = EditNoteInk),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = EditNoteBrand
                        )
                    )

                    val availableCourses by viewModel.availableCourses.collectAsState()

                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(onClick = { courseMenuExpanded = true }, color = EditNotePale, shape = CircleShape) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("▤", fontSize = 11.sp, color = EditNoteBrand)
                                    
                                    Box(modifier = Modifier.weight(1f)) {
                                        androidx.compose.foundation.text.BasicTextField(
                                            value = selectedCourse,
                                            onValueChange = { selectedCourse = it },
                                            textStyle = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = EditNoteBrand),
                                            singleLine = true,
                                            cursorBrush = androidx.compose.ui.graphics.SolidColor(EditNoteBrand),
                                            modifier = Modifier.fillMaxWidth(),
                                            decorationBox = { innerTextField ->
                                                Box(contentAlignment = Alignment.CenterStart) {
                                                    if (selectedCourse.isBlank()) {
                                                        Text("Chọn / Nhập môn học", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = EditNoteBrand, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                    innerTextField()
                                                }
                                            }
                                        )
                                    }
                                    
                                    Text("⌄", fontSize = 10.sp, color = EditNoteBrand)
                                }
                            }
                            DropdownMenu(
                                expanded = courseMenuExpanded, 
                                onDismissRequest = { courseMenuExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                if (availableCourses.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Chưa có môn học trong lịch", fontSize = 12.sp, color = EditNoteMuted) },
                                        onClick = { },
                                        enabled = false
                                    )
                                } else {
                                    availableCourses.forEach { course ->
                                        DropdownMenuItem(
                                            text = { Text(course, fontSize = 12.sp, color = EditNoteInk) }, 
                                            onClick = { selectedCourse = course; courseMenuExpanded = false }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Không chọn môn học", fontSize = 12.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic) }, 
                                        onClick = { selectedCourse = ""; courseMenuExpanded = false }
                                    )
                                }
                            }
                        }
                    }

                    LabelColorSelector(selectedLabelColor, onColorSelected = { selectedLabelColor = it })

                    TextField(
                        value = body,
                        onValueChange = { body = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 360.dp).padding(top = 14.dp),
                        placeholder = {
                            Text(
                                "Viết ghi chú của bạn ở đây... Bạn có thể lập dàn ý bài giảng, ghi chú ôn thi hoặc tổng hợp công thức môn học.",
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = EditNoteMuted
                            )
                        },
                        textStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, color = EditNoteText),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = EditNoteBrand
                        )
                    )

                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy • HH:mm", java.util.Locale.getDefault())
                        val dateStr = sdf.format(java.util.Date(currentNote.updatedAt))
                        Text("◷  Chỉnh sửa lần cuối: $dateStr", modifier = Modifier.weight(1f), fontSize = 9.sp, color = EditNoteMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${body.length} ký tự", fontSize = 9.sp, color = EditNoteMuted)
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        NoteDeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                showDeleteDialog = false
                viewModel.deleteNote(currentNote)
                onBack()
            }
        )
    }
}

@Composable
private fun EditorTopBar(onBack: () -> Unit, onSave: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onBack,
                modifier = Modifier.size(36.dp),
                color = Color.Transparent,
                shape = CircleShape
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("←", fontSize = 24.sp, color = EditNoteInk)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(color = EditNotePale, shape = CircleShape) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(EditNoteBrand))
                    Text("Chế độ chỉnh sửa", fontSize = 9.sp, fontWeight = FontWeight.Medium, color = EditNoteBrand)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                onClick = onDelete,
                color = Color(0xFFFFDAD6),
                shape = CircleShape
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("🗑", fontSize = 11.sp)
                    Text("Xóa", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFBA1A1A))
                }
            }
            Surface(onClick = onSave, color = EditNoteBrand, shape = CircleShape) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("✓", fontSize = 11.sp, color = Color.White)
                    Text("Lưu", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun LabelColorSelector(selectedIndex: Int, onColorSelected: (Int) -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Màu nhãn:", fontSize = 9.sp, color = EditNoteText)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                editNoteLabelColors.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    Surface(
                        onClick = { onColorSelected(index) },
                        modifier = Modifier.size(24.dp),
                        color = item.color,
                        shape = CircleShape,
                        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null,
                        shadowElevation = if (selected) 2.dp else 0.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) { if (selected) Text("✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteDeleteConfirmationDialog(onDismiss: () -> Unit, onConfirmDelete: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 384.dp),
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 16.dp
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(color = Color(0xFFFFDAD6), shape = CircleShape) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Text("▤", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Xóa ghi chú?", fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, color = EditNoteInk)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Hành động này không thể hoàn tác. Ghi chú của bạn sẽ bị xóa vĩnh viễn.",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = EditNoteText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Hủy", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = EditNoteText)
                    }
                    androidx.compose.material3.Button(
                        onClick = onConfirmDelete,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A))
                    ) {
                        Text("▤  Xóa", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        }
    }
}
