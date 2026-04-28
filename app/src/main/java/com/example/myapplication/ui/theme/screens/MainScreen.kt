package com.example.myapplication.ui.theme.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.util.*
import java.util.concurrent.TimeUnit
import com.example.myapplication.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// --- DATA MODELS ---

enum class StatType { STRENGTH, INTELLIGENCE, DISCIPLINE, AGILITY, NONE }

data class QuestData(
    val title: String,
    val description: String,
    val category: Interest,
    val rewardStat: StatType,
    var isDone: Boolean = false
)

val bossList = listOf(
    QuestData("BOSS: The Iron Colossus", "Complete 50 push-ups and 50 squats.", Interest("Strength"), StatType.NONE),
    QuestData("BOSS: Digital Ghost", "Complete 24 hours without any social media.", Interest("Discipline"), StatType.NONE),
    QuestData("BOSS: The Grand Archivist", "Read 50 pages of a non-fiction book.", Interest("Intelligence"), StatType.NONE),
    QuestData("BOSS: Zen Master", "Perform 30 minutes of deep meditation.", Interest("Health"), StatType.NONE)
)

@Composable
fun MainScreen(authViewModel: AuthViewModel = viewModel()) {
    // Параметры персонажа
    var level by remember { mutableIntStateOf(1) }
    var currentXP by remember { mutableIntStateOf(0) }
    var str by remember { mutableIntStateOf(5) }
    var intel by remember { mutableIntStateOf(5) }
    var disc by remember { mutableIntStateOf(5) }
    var agi by remember { mutableIntStateOf(5) }
    var statPoints by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }

    // Динамический расчет нужного опыта
    val maxXP = remember(level) { (800 * Math.pow(1.1, (level - 1).toDouble())).toInt() }

    // ЗАГРУЗКА ДАННЫХ ПРИ ВХОДЕ
    LaunchedEffect(Unit) {
        authViewModel.getUserData { data ->
            if (data != null) {
                level = (data["level"] as? Long)?.toInt() ?: 1
                currentXP = (data["exp"] as? Long)?.toInt() ?: 0
                str = (data["str"] as? Long)?.toInt() ?: 5
                intel = (data["intel"] as? Long)?.toInt() ?: 5
                disc = (data["disc"] as? Long)?.toInt() ?: 5
                agi = (data["agi"] as? Long)?.toInt() ?: 5
                statPoints = (data["statPoints"] as? Long)?.toInt() ?: 0
                streak = (data["streak"] as? Long)?.toInt() ?: 0
            }
        }
    }

    // Функция для сохранения
    val saveToCloud = {
        authViewModel.syncAllStats(level, currentXP, str, intel, disc, agi, statPoints)
    }

    val timeToMidnight = rememberCountdownTimer()
    val calendar = Calendar.getInstance()
    val isSunday = calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
    val weekIndex = (calendar.get(Calendar.WEEK_OF_MONTH) - 1) % bossList.size

    val questList = remember {
        mutableStateListOf<QuestData>().apply {
            if (isSunday) {
                add(bossList[weekIndex].copy())
            } else {
                add(QuestData("Push-up Grind", "Perform 20 clean push-ups.", Interest("Strength"), StatType.STRENGTH))
                add(QuestData("Pure Hydration", "Drink 2L of water.", Interest("Health"), StatType.AGILITY))
                add(QuestData("Stoic Fast", "Avoid all refined sugar for 24h.", Interest("Discipline"), StatType.DISCIPLINE))
                add(QuestData("Cognitive Gain", "Read 10 pages of a book.", Interest("Intelligence"), StatType.INTELLIGENCE))
            }
        }
    }

    GameContent(
        level = level,
        xp = currentXP,
        maxXP = maxXP,
        streak = streak,
        points = statPoints,
        str = str,
        intel = intel,
        disc = disc,
        agi = agi,
        quests = questList,
        isSunday = isSunday,
        timeToMidnight = timeToMidnight,
        onUpdateStats = { nStr, nInt, nDisc, nAgi, nPoints ->
            str = nStr
            intel = nInt
            disc = nDisc
            agi = nAgi
            statPoints = nPoints
            saveToCloud()
        },
        onUpdateXP = { xpGain ->
            if (level < 99) {
                var calculatedXP = currentXP + xpGain
                var calculatedLevel = level
                var calculatedPoints = statPoints

                while (calculatedXP >= (800 * Math.pow(1.1, (calculatedLevel - 1).toDouble())).toInt()) {
                    calculatedXP -= (800 * Math.pow(1.1, (calculatedLevel - 1).toDouble())).toInt()
                    calculatedLevel++
                    calculatedPoints += 3
                }

                if (calculatedXP < 0) calculatedXP = 0

                level = calculatedLevel
                currentXP = calculatedXP
                statPoints = calculatedPoints
                saveToCloud()
            }
        }
    )
} // <--- ЗДЕСЬ БЫЛА ОШИБКА (пропущена скобка)

@Composable
fun GameContent(
    level: Int, xp: Int, maxXP: Int, streak: Int, points: Int,
    str: Int, intel: Int, disc: Int, agi: Int,
    quests: MutableList<QuestData>, isSunday: Boolean, timeToMidnight: String,
    onUpdateStats: (Int, Int, Int, Int, Int) -> Unit,
    onUpdateXP: (Int) -> Unit
) {
    var showDetails by remember { mutableStateOf(false) }
    val isMaxed = level >= 99 && str >= 999 && intel >= 999 && disc >= 999 && agi >= 999
    val rank = when {
        level >= 91 -> "S"
        level >= 76 -> "A"
        level >= 61 -> "B"
        level >= 46 -> "C"
        level >= 31 -> "D"
        level >= 16 -> "E"
        else -> "F"
    }

    val title = when(rank) {
        "S" -> "Shadow Sovereign"
        "A" -> "National Level Hunter"
        "B" -> "Elite Slayer"
        "C" -> "Veteran"
        "D" -> "Adventurer"
        "E" -> "Awakened"
        else -> "The Forgotten"
    }

    Scaffold(
        bottomBar = { BottomNavigationBar() },
        containerColor = BackgroundDark
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    if (isMaxed) GlitchErrorText()
                    else {
                        Text(
                            text = if (isSunday) "BOSS RAID" else "SYSTEM",
                            style = TextStyle(
                                brush = if (isSunday) Brush.horizontalGradient(listOf(Color(0xFF8B0000), Color.Red)) else MainGradient,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.W900
                            )
                        )
                        Text(text = if (isSunday) "Emergency encounter" else "Status: Online", color = if (isSunday) Color.Red.copy(0.7f) else ColdGray, fontSize = 12.sp)
                    }
                }
                AnimatedStreakFlame(streak)
            }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.clickable { showDetails = true }) { LevelCard(level, rank, xp, maxXP) }
            Spacer(Modifier.height(24.dp))
            SectionHeader("CHARACTERISTICS", "Points: $points")
            StatItemInteractive("Strength", str, points > 0 && str < 999) { onUpdateStats(str+1, intel, disc, agi, points-1) }
            StatItemInteractive("Intelligence", intel, points > 0 && intel < 999) { onUpdateStats(str, intel+1, disc, agi, points-1) }
            StatItemInteractive("Discipline", disc, points > 0 && disc < 999) { onUpdateStats(str, intel, disc+1, agi, points-1) }
            StatItemInteractive("Agility", agi, points > 0 && agi < 999) { onUpdateStats(str, intel, disc, agi+1, points-1) }
            Spacer(Modifier.height(24.dp))

            val completedCount = quests.count { it.isDone }
            val allDone = completedCount == quests.size && quests.isNotEmpty()

            SectionHeader(if (isSunday) "WEEKLY BOSS" else "DAILY MISSIONS", "$completedCount/${quests.size}")
            quests.forEachIndexed { index, quest ->
                QuestItemInteractive(quest, !allDone) {
                    val newState = !quest.isDone
                    quests[index] = quest.copy(isDone = newState)
                    if (isSunday && quest.rewardStat == StatType.NONE) {
                        onUpdateStats(str, intel, disc, agi, if (newState) points + 4 else points - 4)
                    } else {
                        onUpdateXP(if (newState) 200 else -200)
                        val change = if (newState) 1 else -1
                        when (quest.rewardStat) {
                            StatType.STRENGTH -> onUpdateStats(str + change, intel, disc, agi, points)
                            StatType.INTELLIGENCE -> onUpdateStats(str, intel + change, disc, agi, points)
                            StatType.DISCIPLINE -> onUpdateStats(str, intel, disc + change, agi, points)
                            StatType.AGILITY -> onUpdateStats(str, intel, disc, agi + change, points)
                            else -> {}
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(65.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (allDone) Color(0xFF1B1B1B) else if (isSunday) Color(0xFF530000) else SystemPurple),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (allDone) Text(text = "RESET IN: $timeToMidnight", color = if (isSunday) Color.Red else SystemPurple, fontWeight = FontWeight.Bold)
                else Text(text = if (isSunday) "ELIMINATE TARGET" else "COMPLETE ALL QUESTS", color = if (isSunday) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(80.dp))
        }
    }
    if (showDetails) StatusDialog(level, rank, title, streak, str, intel, disc, agi) { showDetails = false }
}

@Composable
fun QuestItemInteractive(quest: QuestData, enabled: Boolean, onToggle: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled || !quest.isDone) { onToggle() },
        color = if (quest.isDone) SystemPurple.copy(0.08f) else SurfaceDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (quest.isDone) SystemPurple.copy(0.4f) else Color.Transparent)
    ) {
        Row(modifier = Modifier.padding(16.dp).alpha(if (enabled || quest.isDone) 1f else 0.5f), verticalAlignment = Alignment.Top) {
            Icon(if (quest.isDone) Icons.Default.CheckCircle else Icons.Default.Add, null, tint = if (quest.isDone) SystemPurple else ColdGray)
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(text = quest.title, color = if (quest.isDone) SystemPurple else WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = quest.description, color = ColdGray, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun LevelCard(level: Int, rank: String, xp: Int, maxXP: Int) {
    Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceDark, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Color.White.copy(0.05f))) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "LEVEL", color = ColdGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = "$level", color = WhiteText, fontSize = 52.sp, fontWeight = FontWeight.W900)
                LinearProgressIndicator(progress = { xp.toFloat()/maxXP }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth().height(8.dp).clip(CircleShape), color = SystemPurple, trackColor = Color.White.copy(0.1f))
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(85.dp).border(2.dp, MainGradient, CircleShape)) {
                Text(text = rank, style = TextStyle(brush = MainGradient, fontSize = 44.sp, fontWeight = FontWeight.W900))
            }
        }
    }
}

@Composable
fun StatusDialog(level: Int, rank: String, title: String, streak: Int, str: Int, intel: Int, disc: Int, agi: Int, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = SurfaceDark, border = BorderStroke(1.dp, MainGradient)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "PLAYER PROFILE", color = SystemPurple, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(16.dp))
                Text(text = title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Level $level Awakened", color = ColdGray, fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatusMiniItem("STR", str); StatusMiniItem("INT", intel)
                    StatusMiniItem("DIS", disc); StatusMiniItem("AGI", agi)
                }
                Spacer(Modifier.height(32.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                    Text(text = "CLOSE", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable fun StatusMiniItem(l: String, v: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = l, color = ColdGray, fontSize = 10.sp); Text(text = "$v", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
    }
}

@Composable fun StatItemInteractive(l: String, v: Int, c: Boolean, onU: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = SurfaceDark.copy(0.5f), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = l, color = WhiteText, modifier = Modifier.weight(1f))
            Text(text = "$v", color = SystemPurple, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (c) { IconButton(onClick = onU) { Icon(Icons.Default.AddCircle, null, tint = SystemPurple) } }
        }
    }
}

@Composable fun SectionHeader(t: String, a: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = t, color = WhiteText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(text = a, color = ColdGray, fontSize = 11.sp)
    }
}

@Composable fun BottomNavigationBar() {
    NavigationBar(containerColor = BackgroundDark.copy(0.95f)) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = { })
        NavigationBarItem(icon = { Icon(Icons.Default.List, null) }, label = { Text("Quests") }, selected = false, onClick = { })
        NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Options") }, selected = false, onClick = { })
    }
}

@Composable fun rememberCountdownTimer(): String {
    var timeLeft by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance()
            val midnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            }
            val diff = midnight.timeInMillis - now.timeInMillis
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(diff) % 60
            timeLeft = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            delay(1000)
        }
    }
    return timeLeft
}

@Composable fun GlitchErrorText() {
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val offset by infiniteTransition.animateFloat(initialValue = -2f, targetValue = 2f, animationSpec = infiniteRepeatable(tween(50), RepeatMode.Reverse), label = "")
    Text(text = "SYSTEM ERROR", color = Color.Red, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.offset(x = offset.dp))
}

@Composable fun AnimatedStreakFlame(s: Int) {
    Row(modifier = Modifier.background(Color.White.copy(0.05f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
        Icon(Icons.Default.Whatshot, null, tint = Color(0xFFFF5722))
        Spacer(Modifier.width(4.dp))
        Text(text = "$s", color = Color.White, fontWeight = FontWeight.Bold)
    }
}