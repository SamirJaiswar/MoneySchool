package com.example.ui.hubs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademyCatalog
import com.example.model.AcademyLesson
import com.example.model.GameState
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyHub(
    gameState: GameState,
    onCompleteLesson: (lessonId: String, xpEarned: Int) -> Unit,
    onClose: () -> Unit
) {
    var activeLesson by remember { mutableStateOf<AcademyLesson?>(null) }
    var selectedQuizOption by remember { mutableStateOf<Int?>(null) }
    var quizSubmitted by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🎓 MoneySchool Academy", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Level ${gameState.player.level}: ${gameState.player.levelTitle} • ${gameState.player.xp} XP",
                            fontSize = 12.sp,
                            color = EmeraldLight
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavySurface,
                    titleContentColor = TextLight
                )
            )
        },
        snackbarHost = {
            snackbarMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("OK", color = GoldLight)
                        }
                    }
                ) {
                    Text(msg)
                }
            }
        },
        containerColor = DeepNavy
    ) { padding ->
        if (activeLesson == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = GoldLight)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Interactive Financial Curriculum", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                            }
                            Text(
                                "Master the real mechanics of personal finance, compounding, tax shelters, debt traps, and smart investing. Complete lessons and pass the concept quizzes to earn XP!",
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                items(AcademyCatalog.lessons.size) { index ->
                    val lesson = AcademyCatalog.lessons[index]
                    val isDone = gameState.completedChallenges.contains("lesson_${lesson.id}")

                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeLesson = lesson
                                selectedQuizOption = null
                                quizSubmitted = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(lesson.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (isDone) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("${lesson.category} • ~${lesson.estimatedReadMinutes} min read", fontSize = 12.sp, color = SkyAccent)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(lesson.summary, fontSize = 12.sp, color = TextMuted, lineHeight = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    activeLesson = lesson
                                    selectedQuizOption = null
                                    quizSubmitted = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDone) NavySurface else EmeraldPrimary
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    if (isDone) "Review" else "Start",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDone) TextLight else Color.Black
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Detailed Lesson & Quiz View
            val lesson = activeLesson!!
            val isDone = gameState.completedChallenges.contains("lesson_${lesson.id}")

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { activeLesson = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Return", tint = TextLight)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("+${lesson.xpReward} XP Reward", color = EmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Text(lesson.title, fontWeight = FontWeight.ExtraBold, color = TextLight, fontSize = 20.sp)
                    Text(lesson.category, color = SkyAccent, fontSize = 13.sp)
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(lesson.detailedContent, color = TextLight, fontSize = 14.sp, lineHeight = 22.sp)

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Key Takeaways", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            lesson.keyTakeaways.forEach { bullet ->
                                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("• ", color = EmeraldLight, fontWeight = FontWeight.Bold)
                                    Text(bullet, color = TextLight, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                // Interactive Quiz Section
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Quiz, contentDescription = null, tint = GoldLight)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Concept Check Quiz", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(lesson.quiz.question, fontWeight = FontWeight.SemiBold, color = TextLight, fontSize = 14.sp)

                            Spacer(modifier = Modifier.height(12.dp))
                            lesson.quiz.options.forEachIndexed { i, optionText ->
                                val isSelected = (selectedQuizOption == i)
                                val isCorrectOption = (i == lesson.quiz.correctIndex)

                                val backgroundColor = when {
                                    !quizSubmitted && isSelected -> NavyBorder
                                    quizSubmitted && isCorrectOption -> EmeraldContainer
                                    quizSubmitted && isSelected && !isCorrectOption -> CrimsonContainer
                                    else -> NavyCard
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(backgroundColor)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) GoldLight else NavyBorder,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable(enabled = !quizSubmitted) {
                                            selectedQuizOption = i
                                        }
                                        .padding(12.dp)
                                ) {
                                    Text(optionText, color = TextLight, fontSize = 13.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (!quizSubmitted) {
                                Button(
                                    onClick = {
                                        if (selectedQuizOption != null) {
                                            quizSubmitted = true
                                            if (selectedQuizOption == lesson.quiz.correctIndex) {
                                                onCompleteLesson(lesson.id, lesson.xpReward)
                                                snackbarMessage = "🎉 Correct answer! Earned +${lesson.xpReward} XP."
                                            } else {
                                                snackbarMessage = "Incorrect choice. Review the explanation below."
                                            }
                                        }
                                    },
                                    enabled = (selectedQuizOption != null),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Submit Answer", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            } else {
                                Column {
                                    Text("Explanation:", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 13.sp)
                                    Text(lesson.quiz.explanation, color = TextLight, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { activeLesson = null },
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyCard),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Return to Academy Catalog", color = TextLight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
