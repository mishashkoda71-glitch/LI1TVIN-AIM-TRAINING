package com.li1tvin.aimtraining

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Eye
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Background = Color(0xFF09090B)
private val SurfaceDark = Color(0xFF171316)
private val Red = Color(0xFFFF303B)
private val Muted = Color(0xFFAAA1A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Li1tvinApp() }
    }
}

private enum class Screen { HOME, REACTION, AIM, TRACKING, EYES, STATS }

@Composable
private fun Li1tvinApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Red,
        background = Background,
        surface = SurfaceDark,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            when (screen) {
                Screen.HOME -> HomeScreen(onOpen = { screen = it })
                Screen.REACTION -> ReactionScreen(onBack = { screen = Screen.HOME })
                else -> PlaceholderScreen(screen = screen, onBack = { screen = Screen.HOME })
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpen: (Screen) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF240D12), Background, Background))
        ).padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("LI1TVIN", color = Red, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("AIM TRAINING", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            }
            Box(Modifier.size(48.dp).clip(CircleShape).background(Red.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.GpsFixed, null, tint = Red, modifier = Modifier.size(27.dp))
            }
        }
        Text("СТАНЬ ТОЧНЕЕ.\nТРЕНИРУЙСЯ КАЖДЫЙ ДЕНЬ.", color = Color.White, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Автономный тренажёр навыков прицеливания", color = Muted, fontSize = 14.sp)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TrainingCard("REACTION TEST", "Проверь скорость реакции", Icons.Default.Bolt) { onOpen(Screen.REACTION) }
            TrainingCard("AIM TRAINING", "Точность и скорость попаданий", Icons.Default.GpsFixed) { onOpen(Screen.AIM) }
            TrainingCard("TRACKING", "Следи за движущейся целью", Icons.Default.CenterFocusStrong) { onOpen(Screen.TRACKING) }
            TrainingCard("EYE TRAINING", "Упражнения и скачиваемые наборы", Icons.Default.Eye) { onOpen(Screen.EYES) }
            TrainingCard("STATISTICS", "Твои результаты и рекорды", Icons.Default.Insights) { onOpen(Screen.STATS) }
        }
        Spacer(Modifier.weight(1f))
        Text("DOWNLOAD PACKS ONLINE • TRAIN OFFLINE", color = Red, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun TrainingCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Red.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Red, modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, letterSpacing = 1.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text("›", color = Red, fontSize = 28.sp, fontWeight = FontWeight.Light)
    }
}

@Composable
private fun ReactionScreen(onBack: () -> Unit) {
    var phase by remember { mutableStateOf("ready") }
    var startedAt by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<Long?>(null) }
    var falseStart by remember { mutableStateOf(false) }

    LaunchedEffect(phase) {
        if (phase == "waiting") {
            delay(Random.nextLong(1500, 4500))
            startedAt = System.currentTimeMillis()
            phase = "go"
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Text("REACTION TEST", color = Red, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(
            when (phase) {
                "ready" -> "ПРОВЕРЬ РЕАКЦИЮ"
                "waiting" -> "ЖДИ СИГНАЛ"
                "go" -> "ЖМИ!"
                else -> "РЕЗУЛЬТАТ"
            },
            color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp
        )
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(28.dp))
                .background(if (phase == "go") Color(0xFF1F9D55) else if (phase == "waiting") Color(0xFF7B2028) else SurfaceDark)
                .clickable {
                    when (phase) {
                        "ready" -> { result = null; falseStart = false; phase = "waiting" }
                        "waiting" -> { falseStart = true; phase = "result" }
                        "go" -> { result = System.currentTimeMillis() - startedAt; phase = "result" }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                when (phase) {
                    "ready" -> "НАЖМИ, ЧТОБЫ НАЧАТЬ"
                    "waiting" -> "НЕ СПЕШИ"
                    "go" -> "НАЖМИ СЕЙЧАС!"
                    else -> if (falseStart) "РАНО!" else "${result ?: 0} мс"
                },
                color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(20.dp))
        AnimatedVisibility(phase == "result") {
            Text(if (falseStart) "Дождись сигнала." else "Отлично! Повтори попытку.", color = Muted, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Text("Тренажёр работает полностью офлайн", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun PlaceholderScreen(screen: Screen, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
        Text(screen.name.replace("_", " "), color = Red, fontSize = 26.sp, fontWeight = FontWeight.Black)
        if (screen == Screen.EYES) {
            Text("Загружай наборы упражнений при подключении к интернету. После загрузки они доступны офлайн.", color = Muted)
            Button(
                onClick = { context.startActivity(Intent(context, EyeTrainingPacksActivity::class.java)) },
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) { Text("ОТКРЫТЬ КАТАЛОГ УПРАЖНЕНИЙ") }
        } else {
            Text("Этот режим добавим следующим этапом.", color = Muted)
        }
    }
}
