package com.utalk.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.utalk.apps.data.local.LessonProgressEntity
import com.utalk.apps.data.local.UtalkDatabase
import com.utalk.apps.data.preferences.UserPreferences
import com.utalk.apps.data.preferences.UserSettings
import kotlinx.coroutines.launch

private val Ink = Color(0xFF202746)
private val Muted = Color(0xFF858BA2)
private val Canvas = Color(0xFFF6F7FC)
private val Blue = Color(0xFF5267E8)
private val Mint = Color(0xFF16A98A)
private val Lavender = Color(0xFFEEEFFF)

private enum class Tab(val title: String) { HOME("Home"), LEARN("Learn"), PROGRESS("Progress"), PROFILE("Profile") }

@Composable
fun UtalkApp() {
    val context = LocalContext.current
    val preferences = remember(context) { UserPreferences(context) }
    val learningDao = remember(context) { UtalkDatabase.getInstance(context).learningDao() }
    val settings by preferences.settings.collectAsState(initial = UserSettings())
    val savedLessons by learningDao.observeLessonProgress().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.HOME) }
    var lessonOpen by remember { mutableStateOf(false) }
    val completed = savedLessons.count { it.completed }
    val dailyGoal = settings.dailyGoalMinutes
    val reminder = settings.remindersEnabled
    val selectedLevel = when (settings.learningLevel) {
        "A2" -> "A2 · Elementary"
        "B1" -> "B1 · Intermediate"
        "B2" -> "B2 · Upper intermediate"
        else -> "A1 · Beginner"
    }

    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item; lessonOpen = false },
                        icon = {
                            Icon(when (item) {
                                Tab.HOME -> Icons.Default.Home
                                Tab.LEARN -> Icons.Default.MenuBook
                                Tab.PROGRESS -> Icons.Default.Insights
                                Tab.PROFILE -> Icons.Default.Person
                            }, contentDescription = item.title)
                        },
                        label = { Text(item.title) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Blue, indicatorColor = Lavender, selectedTextColor = Blue)
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                lessonOpen -> LessonScreen(
                    onBack = { lessonOpen = false },
                    onComplete = {
                        scope.launch {
                            learningDao.saveLessonProgress(
                                LessonProgressEntity(
                                    lessonId = "lesson-${savedLessons.size + 1}",
                                    courseId = "beginner-core",
                                    completed = true,
                                    scorePercent = 100
                                )
                            )
                        }
                        lessonOpen = false
                    }
                )
                tab == Tab.HOME -> HomeScreen(completed, dailyGoal, selectedLevel, onContinue = { lessonOpen = true }, onLearn = { tab = Tab.LEARN })
                tab == Tab.LEARN -> LearnScreen(selectedLevel, onLevel = { selectedLevel = it }, onStart = { lessonOpen = true })
                tab == Tab.PROGRESS -> ProgressScreen(completed, dailyGoal)
                else -> ProfileScreen(
                    selectedLevel, dailyGoal, reminder, settings.languageCode,
                    onGoal = { value -> scope.launch { preferences.setDailyGoal(value) } },
                    onReminder = { value -> scope.launch { preferences.setRemindersEnabled(value) } },
                    onLevel = { value -> scope.launch { preferences.setLearningLevel(value.substringBefore(" · ")) } },
                    onLanguage = { value -> scope.launch { preferences.setLanguage(value) } }
                )
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        trailing?.invoke()
    }
}

@Composable
private fun HomeScreen(completed: Int, goal: Int, level: String, onContinue: () -> Unit, onLearn: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { Header("Good morning 👋", "A little practice goes a long way.", { Surface(shape = CircleShape, color = Color.White) { IconButton(onClick = {}) { Icon(Icons.Default.NotificationsNone, null, tint = Ink) } } }) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Blue), shape = RoundedCornerShape(26.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("YOUR LEARNING JOURNEY", color = Color.White.copy(.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(level, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Color.White.copy(.16f), shape = RoundedCornerShape(16.dp)) {
                            Text("✦  Level 01", Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text("Build confidence one conversation at a time.", color = Color.White.copy(.88f))
                    LinearProgressIndicator(progress = { (completed / 12f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFFB7F3E2), trackColor = Color.White.copy(.22f))
                    Text("$completed of 12 lessons completed", color = Color.White, fontSize = 12.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("DAILY GOAL", "$completed / 5", "Lessons", Mint, Modifier.weight(1f))
                StatCard("STREAK", "4 days", "Keep it up", Color(0xFFF29A4A), Modifier.weight(1f))
                StatCard("TIME", "12 min", "Today", Blue, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Continue learning", "Pick up where you left off") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).background(Lavender, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.RecordVoiceOver, null, tint = Blue, modifier = Modifier.size(30.dp))
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Everyday conversations", fontWeight = FontWeight.Bold, color = Ink)
                        Text("Lesson 4 · Introducing yourself", color = Muted, fontSize = 12.sp)
                        Text("8 min · Speaking", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = onContinue) { Icon(Icons.Default.PlayCircleFilled, null, tint = Blue, modifier = Modifier.size(34.dp)) }
                }
            }
        }
        item { SectionTitle("Explore practice", "Short sessions, real progress") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("Vocabulary", "Learn new words", Icons.Default.Style, Lavender, Modifier.weight(1f), onLearn)
                FeatureTile("Listening", "Train your ear", Icons.Default.Headphones, Color(0xFFE5F7F1), Modifier.weight(1f), onLearn)
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E7))) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE18B35), modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Your daily challenge", fontWeight = FontWeight.Bold, color = Ink)
                        Text("Practice 5 useful phrases today.", color = Muted, fontSize = 12.sp)
                    }
                    Text("→", color = Ink, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, hint: String, accent: Color, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(hint, color = accent, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun FeatureTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(42.dp).background(tint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue) }
            Text(title, color = Ink, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun LearnScreen(level: String, onLevel: (String) -> Unit, onStart: () -> Unit) {
    val units = listOf("Hello & introductions", "At a café", "Getting around town", "Work & study", "Making plans")
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header("Learning path", "A clear route from first words to fluent conversations") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Blue)) {
                Column(Modifier.padding(18.dp)) {
                    Text("YOUR CURRENT LEVEL", color = Color.White.copy(.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(level, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Your path adapts as you complete lessons.", color = Color.White.copy(.85f), fontSize = 12.sp)
                }
            }
        }
        item { SectionTitle("Your course", "5 learning units · Beginner pathway") }
        items(units.size) { i ->
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().clickable { onStart() }) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(if (i == 0) Color(0xFFE5F7F1) else Lavender, CircleShape), contentAlignment = Alignment.Center) {
                        if (i == 0) Icon(Icons.Default.Check, null, tint = Mint) else Text("${i + 1}", color = Blue, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(units[i], color = Ink, fontWeight = FontWeight.Bold)
                        Text(if (i == 0) "Completed · 3 activities" else "Vocabulary · Listening · Speaking", color = Muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Muted)
                }
            }
        }
    }
}

@Composable
private fun LessonScreen(onBack: () -> Unit, onComplete: () -> Unit) {
    var choice by remember { mutableIntStateOf(-1) }
    val answers = listOf("Good morning", "Good night", "See you later")
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("LESSON 04 · VOCABULARY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Greetings & phrases", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }
            Text("04 / 08", color = Blue, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { .5f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Mint, trackColor = Color(0xFFE7E9F2))
        Spacer(Modifier.height(12.dp))
        Text("Choose the correct meaning", color = Muted, fontSize = 13.sp)
        Text("«صبح بخیر» به انگلیسی کدام است؟", color = Ink, fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Lavender), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.WbSunny, null, tint = Blue, modifier = Modifier.size(42.dp))
                Text("Good morning", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Tap an answer below", color = Muted, fontSize = 12.sp)
            }
        }
        answers.forEachIndexed { index, answer ->
            OutlinedButton(onClick = { choice = index }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (choice == index) Color(0xFFE8F7F2) else Color.White)) {
                Text(answer, modifier = Modifier.weight(1f), color = Ink)
                if (choice == index) Icon(Icons.Default.CheckCircle, null, tint = Mint)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onComplete, enabled = choice >= 0, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(17.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
            Text("Check answer & continue", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProgressScreen(completed: Int, goal: Int) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Header("Your progress", "Small steps add up to big achievements") }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("WEEKLY ACTIVITY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        listOf(3, 5, 2, 4, 6, 2, 4).forEachIndexed { i, n ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.width(24.dp).height((n * 12).dp).background(if (i == 4) Mint else Lavender, RoundedCornerShape(8.dp)))
                                Text(listOf("M","T","W","T","F","S","S")[i], color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("LESSONS", "$completed", "Completed", Blue, Modifier.weight(1f))
                StatCard("STREAK", "4 days", "Current streak", Mint, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Skills overview", "Keep a balanced routine") }
        items(listOf("Vocabulary" to 0.72f, "Listening" to 0.48f, "Speaking" to 0.35f, "Grammar" to 0.61f)) { skill ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(skill.first, color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("${(skill.second * 100).toInt()}%", color = Blue, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { skill.second }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Blue, trackColor = Lavender)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(level: String, goal: Int, reminder: Boolean, languageCode: String, onGoal: (Int) -> Unit, onReminder: (Boolean) -> Unit, onLevel: (String) -> Unit, onLanguage: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Header("Your profile", "Personalise your learning experience") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).background(Lavender, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(32.dp)) }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Utalk learner", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Your language journey starts here", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item { SectionTitle("Learning preferences", "Set a routine that works for you") }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("App language", color = Ink, fontWeight = FontWeight.Bold)
                    listOf("en" to "English", "fa" to "فارسی", "es" to "Español").forEach { (code, label) ->
                        Row(Modifier.fillMaxWidth().clickable { onLanguage(code) }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, modifier = Modifier.weight(1f), color = Ink)
                            if (languageCode == code) Icon(Icons.Default.CheckCircle, null, tint = Mint)
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Daily learning goal", color = Ink, fontWeight = FontWeight.Bold)
                    Text("$goal minutes per day", color = Muted, fontSize = 12.sp)
                    Slider(value = goal.toFloat(), onValueChange = { onGoal(it.toInt()) }, valueRange = 5f..60f, steps = 10)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Daily reminders", color = Ink, fontWeight = FontWeight.Bold)
                        Text("A gentle nudge to practise", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = reminder, onCheckedChange = onReminder)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Current language level", color = Ink, fontWeight = FontWeight.Bold)
                    listOf("A1 · Beginner", "A2 · Elementary", "B1 · Intermediate", "B2 · Upper intermediate").forEach { value ->
                        Row(Modifier.fillMaxWidth().clickable { onLevel(value) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(value, modifier = Modifier.weight(1f), color = Ink)
                            if (value == level) Icon(Icons.Default.CheckCircle, null, tint = Mint)
                        }
                    }
                }
            }
        }
    }
}
