package com.li1tvin.aimtraining

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
                Screen.AIM -> AimTrainingScreen(onBack = { screen = Screen.HOME })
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
private fun AimTrainingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var active by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(30) }
    var hits by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.5f) }
    val best = remember {
        context.getSharedPreferences("li1tvin_stats", 0).getInt("aim_best_hits", 0)
    }

    LaunchedEffect(active) {
        if (active) {
            while (seconds > 0 && active) {
                delay(1000)
                seconds -= 1
            }
            if (seconds == 0) {
                active = false
                val prefs = context.getSharedPreferences("li1tvin_stats", 0)
                if (hits > prefs.getInt("aim_best_hits", 0)) {
                    prefs.edit().putInt("aim_best_hits", hits).apply()
                }
            }
        }
    }

    val total = hits + misses
    val accuracy = if (total == 0) 0 else (hits * 100 / total)
    Column(
        Modifier.fillMaxSize().background(Background).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Column {
                Text("LI1TVIN", color = Red, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("AIM TRAINING", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("РЕКОРД $best", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("ВРЕМЯ", "$seconds c", Modifier.weight(1f))
            StatPill("ПОПАДАНИЯ", "$hits", Modifier.weight(1f))
            StatPill("ТОЧНОСТЬ", "$accuracy%", Modifier.weight(1f))
        }
        Text(
            if (active) "ПОПАДАЙ ПО КРАСНЫМ МИШЕНЯМ" else if (seconds == 0) "ТРЕНИРОВКА ЗАВЕРШЕНА" else "30 СЕКУНД НА ТОЧНОСТЬ",
            color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF211116), Color(0xFF0E0D10))))
        ) {
            if (active) {
                Canvas(
                    Modifier.fillMaxSize().pointerInput(active, targetX, targetY) {
                        detectTapGestures { tap ->
                            val center = Offset(targetX * size.width, targetY * size.height)
                            val radius = 34.dp.toPx()
                            if ((tap - center).getDistance() <= radius) {
                                hits += 1
                                targetX = Random.nextFloat() * 0.72f + 0.14f
                                targetY = Random.nextFloat() * 0.72f + 0.14f
                            } else {
                                misses += 1
                            }
                        }
                    }
                ) {
                    val center = Offset(targetX * size.width, targetY * size.height)
                    drawCircle(Red.copy(alpha = 0.18f), radius = 48.dp.toPx(), center = center)
                    drawCircle(Red, radius = 34.dp.toPx(), center = center)
                    drawCircle(Color.White, radius = 22.dp.toPx(), center = center, style = Stroke(width = 3.dp.toPx()))
                    drawCircle(Color.White, radius = 6.dp.toPx(), center = center)
                }
            } else {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(76.dp).background(Red.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.GpsFixed, null, tint = Red, modifier = Modifier.size(42.dp))
                    }
                    Text(if (seconds == 0) "РЕЗУЛЬТАТ: $hits ПОПАДАНИЙ" else "ГОТОВ К ТРЕНИРОВКЕ?", color = Color.White, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    Text("Нажимай точно в центр мишени", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("ПРОМАХИ", "$misses", Modifier.weight(1f))
            StatPill("ВСЕГО", "$total", Modifier.weight(1f))
        }
        Button(
            onClick = {
                if (active) {
                    active = false
                    seconds = 0
                } else {
                    hits = 0
                    misses = 0
                    seconds = 30
                    targetX = 0.5f
                    targetY = 0.5f
                    active = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text(if (active) "ЗАВЕРШИТЬ" else if (seconds == 0) "ЕЩЁ ОДНА ПОПЫТКА" else "НАЧАТЬ ТРЕНИРОВКУ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
        Text("Локальная тренировка • без интернета", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(13.dp)).background(SurfaceDark).padding(vertical = 10.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
    }
}

@Composable
private fun PlaceholderScreen(screen: Screen, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        androidx.compose.material3.IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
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
