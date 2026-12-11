package com.li1tvin.aimtraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

private data class ExercisePack(val file: String, val title: String, val description: String)

class EyeTrainingPacksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val packs = listOf(
                ExercisePack("visual-breaks.txt", "ПЕРЕРЫВЫ ДЛЯ ГЛАЗ", "Короткие паузы и правило 20–20–20"),
                ExercisePack("focus-shifts.txt", "ПЕРЕКЛЮЧЕНИЕ ФОКУСА", "Мягкое переключение взгляда"),
                ExercisePack("visual-attention.txt", "ЗРИТЕЛЬНОЕ ВНИМАНИЕ", "Спокойное упражнение на внимание")
            )
            var downloaded by remember { mutableStateOf(setOf<String>()) }
            var loading by remember { mutableStateOf<String?>(null) }
            var message by remember { mutableStateOf("Скачанные упражнения будут доступны без интернета.") }
            val scope = rememberCoroutineScope()

            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFF303B), background = Color(0xFF09090B), surface = Color(0xFF171316))) {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF09090B)).verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { finish() }) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
                        Column {
                            Text("LI1TVIN", color = Color(0xFFFF303B), fontWeight = FontWeight.Black, fontSize = 25.sp)
                            Text("EYE TRAINING PACKS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        }
                    }
                    Text("КАТАЛОГ УПРАЖНЕНИЙ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("Загружай наборы, пока есть интернет. После загрузки они сохраняются в приложении и открываются офлайн.", color = Color(0xFFB7AEB2), fontSize = 13.sp)
                    packs.forEach { pack ->
                        val isDownloaded = downloaded.contains(pack.file) || File(filesDir, "eye-packs/${pack.file}").exists()
                        Column(
                            Modifier.fillMaxWidth().background(Color(0xFF1B1519), RoundedCornerShape(16.dp)).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(pack.title, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text(pack.description, color = Color(0xFFB7AEB2), fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isDownloaded) "СОХРАНЕНО ОФЛАЙН" else "ДОСТУПНО ДЛЯ ЗАГРУЗКИ", color = if (isDownloaded) Color(0xFF69D69A) else Color(0xFFFF5963), fontSize = 10.sp, modifier = Modifier.weight(1f))
                                Button(
                                    enabled = loading == null && !isDownloaded,
                                    onClick = {
                                        loading = pack.file
                                        message = "Загрузка: ${pack.title}"
                                        scope.launch {
                                            val outcome = runCatching {
                                                withContext(Dispatchers.IO) {
                                                    val folder = File(filesDir, "eye-packs").apply { mkdirs() }
                                                    val target = File(folder, pack.file)
                                                    URL("https://raw.githubusercontent.com/mishashkoda71-glitch/LI1TVIN-AIM-TRAINING/main/packs/${pack.file}").openStream().use { input ->
                                                        target.outputStream().use { output -> input.copyTo(output) }
                                                    }
                                                }
                                            }
                                            loading = null
                                            if (outcome.isSuccess) {
                                                downloaded = downloaded + pack.file
                                                message = "Упражнение сохранено. Теперь оно доступно без интернета."
                                            } else {
                                                message = "Не удалось скачать. Проверь подключение и попробуй снова."
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF303B))
                                ) {
                                    Icon(Icons.Default.Download, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (loading == pack.file) "..." else if (isDownloaded) "ГОТОВО" else "СКАЧАТЬ")
                                }
                            }
                            if (isDownloaded) {
                                TextButton(onClick = {
                                    val file = File(filesDir, "eye-packs/${pack.file}")
                                    message = if (file.exists()) file.readText() else "Файл пока не найден."
                                }) { Text("ПОКАЗАТЬ УПРАЖНЕНИЕ", color = Color(0xFFFF5963)) }
                            }
                        }
                    }
                    Text(message, color = Color.White, fontSize = 12.sp)
                    Text("Упражнения не лечат зрение и не гарантируют улучшение аима. Не выполняй их через дискомфорт; при боли или нарушении зрения остановись.", color = Color(0xFF8E8589), fontSize = 11.sp)
                }
            }
        }
    }
}
