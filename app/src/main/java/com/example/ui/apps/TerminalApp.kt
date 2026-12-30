package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VirtualFileEntity
import com.example.model.BuiltInApp
import com.example.model.SystemSnapshot
import com.example.model.ThemeMode
import com.example.ui.theme.MonoCodeFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class TermLine(val text: String, val color: Color)

@Composable
fun TerminalApp(
    allFiles: List<VirtualFileEntity>,
    snapshot: SystemSnapshot,
    onCreateFolder: (parent: String, name: String) -> Unit,
    onCreateFile: (parent: String, name: String, content: String) -> Unit,
    onDeleteToTrash: (Long) -> Unit,
    onOpenApp: (BuiltInApp) -> Unit,
    onSetTheme: (ThemeMode) -> Unit
) {
    val lines = remember {
        mutableStateListOf(
            TermLine("Nawafiz 11 Terminal [Version 24H2.100]", Color(0xFF4CC2FF)),
            TermLine("اكتب 'help' لعرض الأوامر المتاحة.", Color(0xFFAAAAAA)),
            TermLine("", Color.White)
        )
    }
    var currentDir by remember { mutableStateOf("/") }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }

    fun emit(msg: String, color: Color = Color(0xFFE0E0E0)) {
        lines.add(TermLine(msg, color))
    }

    fun execute(raw: String) {
        val cmdLine = raw.trim()
        emit("C:$currentDir> $cmdLine", Color(0xFF6CCB5F))
        if (cmdLine.isEmpty()) return

        val parts = cmdLine.split(Regex("\\s+"), limit = 2)
        val cmd = parts[0].lowercase()
        val arg = parts.getOrNull(1)?.trim().orEmpty()

        when (cmd) {
            "help" -> {
                emit("الأوامر المتاحة:", Color(0xFFFCE100))
                emit("  ls / dir         - عرض ملفات المجلد الحالي")
                emit("  cd <folder>      - الانتقال لمجلد (أو cd .. للعودة)")
                emit("  mkdir <name>     - إنشاء مجلد جديد")
                emit("  touch <name>     - إنشاء ملف نصي")
                emit("  cat <name>       - قراءة محتوى ملف نصي")
                emit("  rm <name>        - حذف ملف إلى سلة المحذوفات")
                emit("  sysinfo          - عرض معلومات الجهاز الحقيقية")
                emit("  date             - التاريخ والوقت")
                emit("  ver              - إصدار النظام")
                emit("  whoami           - المستخدم الحالي")
                emit("  apps             - قائمة التطبيقات المدمجة")
                emit("  open <id>        - فتح تطبيق (edge, notepad, paint, calc, settings)")
                emit("  theme <mode>     - light | dark | system")
                emit("  echo <text>      - طباعة نص")
                emit("  clear / cls      - مسح الشاشة")
            }
            "clear", "cls" -> lines.clear()
            "ver" -> emit("نوافذ 11 برو — البناء 24H2 (Compose Engine)")
            "whoami" -> emit("nawafiz11\\local_user")
            "date" -> {
                val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(Date())
                emit(now)
            }
            "echo" -> emit(arg)
            "sysinfo" -> {
                emit("الجهاز: ${snapshot.deviceModel}", Color(0xFF4CC2FF))
                emit("النظام: ${snapshot.androidVersion}")
                emit("البطارية: ${snapshot.batteryPercent}% (${if (snapshot.isCharging) "يشحن" else "بطارية"})")
                emit("الذاكرة RAM: ${snapshot.ramUsedMb} / ${snapshot.ramTotalMb} MB")
                emit(String.format(Locale.ENGLISH, "التخزين: %.1f / %.1f GB", snapshot.storageUsedGb, snapshot.storageTotalGb))
                emit("الشبكة: ${snapshot.networkLabel}")
                emit("الأنوية CPU: ${snapshot.cpuCores}")
            }
            "ls", "dir" -> {
                val entries = allFiles.filter { it.parentFolder == currentDir }
                if (entries.isEmpty()) {
                    emit("(مجلد فارغ)", Color(0xFF888888))
                } else {
                    entries.forEach { f ->
                        val tag = if (f.isDirectory) "<DIR>" else "     "
                        val color = if (f.isDirectory) Color(0xFFFFD966) else Color(0xFFE0E0E0)
                        emit("$tag  ${f.name}", color)
                    }
                }
            }
            "cd" -> {
                when {
                    arg.isEmpty() || arg == "/" -> currentDir = "/"
                    arg == ".." -> {
                        currentDir = if (currentDir.lastIndexOf("/") <= 0) "/"
                        else currentDir.substringBeforeLast("/")
                    }
                    else -> {
                        val target = if (currentDir == "/") "/$arg" else "$currentDir/$arg"
                        val exists = allFiles.any { it.isDirectory && it.parentFolder == currentDir && it.name == arg }
                        if (exists) currentDir = target
                        else emit("المجلد غير موجود: $arg", Color(0xFFFF6B63))
                    }
                }
            }
            "mkdir" -> {
                if (arg.isEmpty()) emit("الاستخدام: mkdir <اسم_المجلد>", Color(0xFFFF6B63))
                else {
                    onCreateFolder(currentDir, arg)
                    emit("تم إنشاء المجلد: $arg", Color(0xFF6CCB5F))
                }
            }
            "touch" -> {
                if (arg.isEmpty()) emit("الاستخدام: touch <اسم_الملف>", Color(0xFFFF6B63))
                else {
                    onCreateFile(currentDir, arg, "")
                    emit("تم إنشاء الملف: $arg", Color(0xFF6CCB5F))
                }
            }
            "cat" -> {
                val file = allFiles.firstOrNull { it.parentFolder == currentDir && it.name == arg && !it.isDirectory }
                if (file == null) emit("الملف غير موجود: $arg", Color(0xFFFF6B63))
                else emit(file.textContent.ifEmpty { "(ملف فارغ)" })
            }
            "rm" -> {
                val file = allFiles.firstOrNull { it.parentFolder == currentDir && it.name == arg }
                if (file == null) emit("العنصر غير موجود: $arg", Color(0xFFFF6B63))
                else {
                    onDeleteToTrash(file.id)
                    emit("تم النقل إلى السلة: $arg", Color(0xFFFCE100))
                }
            }
            "apps" -> {
                BuiltInApp.entries.forEach { emit("  ${it.id.padEnd(12)} - ${it.titleAr}") }
            }
            "open" -> {
                val normalized = when (arg.lowercase()) {
                    "calc" -> "calculator"
                    else -> arg.lowercase()
                }
                val app = BuiltInApp.fromId(normalized)
                if (app != null) {
                    onOpenApp(app)
                    emit("جاري فتح ${app.titleAr}...", Color(0xFF6CCB5F))
                } else {
                    emit("تطبيق غير معروف. اكتب 'apps' لعرض القائمة.", Color(0xFFFF6B63))
                }
            }
            "theme" -> {
                when (arg.lowercase()) {
                    "light" -> { onSetTheme(ThemeMode.LIGHT); emit("تم تفعيل الوضع الفاتح", Color(0xFF6CCB5F)) }
                    "dark" -> { onSetTheme(ThemeMode.DARK); emit("تم تفعيل الوضع الداكن", Color(0xFF6CCB5F)) }
                    "system" -> { onSetTheme(ThemeMode.SYSTEM); emit("تم تفعيل الوضع التلقائي", Color(0xFF6CCB5F)) }
                    else -> emit("الاستخدام: theme light | dark | system", Color(0xFFFF6B63))
                }
            }
            else -> emit("أمر غير معروف: '$cmd'. اكتب 'help' للمساعدة.", Color(0xFFFF6B63))
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E1116))
                .padding(10.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(lines) { line ->
                    Text(
                        text = line.text,
                        fontFamily = MonoCodeFamily,
                        fontSize = 13.sp,
                        color = line.color,
                        lineHeight = 18.sp
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "C:$currentDir> ",
                    fontFamily = MonoCodeFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6CCB5F)
                )
                Spacer(Modifier.width(2.dp))
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(
                        fontFamily = MonoCodeFamily,
                        fontSize = 13.sp,
                        color = Color.White
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF4CC2FF)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        execute(input)
                        input = ""
                    }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("terminal_input")
                )
            }
        }
    }
}
