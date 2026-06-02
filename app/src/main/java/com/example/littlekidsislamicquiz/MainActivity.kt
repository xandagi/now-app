package com.example.littlekidsislamicquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Data Models ---

enum class ScreenState {
    WELCOME, QUIZ, REWARD
}

data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

// --- ViewModel ---

class QuizViewModel : ViewModel() {
    
    val questions = listOf(
        Question(
            text = "How many times do we pray in a day?",
            options = listOf("3 times", "5 times", "7 times"),
            correctAnswerIndex = 1
        ),
        Question(
            text = "What is the first month of the Islamic calendar?",
            options = listOf("Ramadan", "Muharram", "Shawwal"),
            correctAnswerIndex = 1
        ),
        Question(
            text = "What do we say before eating?",
            options = listOf("Bismillah", "Alhamdulillah", "Allahu Akbar"),
            correctAnswerIndex = 0
        ),
        Question(
            text = "Who is the last Prophet of Allah?",
            options = listOf("Prophet Musa (AS)", "Prophet Isa (AS)", "Prophet Muhammad (SAW)"),
            correctAnswerIndex = 2
        ),
        Question(
            text = "Which holy book was given to Prophet Muhammad (SAW)?",
            options = listOf("The Quran", "The Injil", "The Tawrat"),
            correctAnswerIndex = 0
        )
    )

    var currentScreen by mutableStateOf(ScreenState.WELCOME)
        private set

    var currentQuestionIndex by mutableStateOf(0)
        private set

    var score by mutableStateOf(0)
        private set

    var selectedOptionIndex by mutableStateOf<Int?>(null)
        private set

    var isAnswerEvaluated by mutableStateOf(false)
        private set

    fun startQuiz() {
        currentScreen = ScreenState.QUIZ
        currentQuestionIndex = 0
        score = 0
        resetSelection()
    }

    fun selectOption(index: Int) {
        if (isAnswerEvaluated) return // Prevent multiple selections
        selectedOptionIndex = index
        isAnswerEvaluated = true
        if (index == questions[currentQuestionIndex].correctAnswerIndex) {
            score++
        }
    }

    fun nextQuestion() {
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
            resetSelection()
        } else {
            currentScreen = ScreenState.REWARD
        }
    }

    fun resetQuiz() {
        startQuiz()
    }

    private fun resetSelection() {
        selectedOptionIndex = null
        isAnswerEvaluated = false
    }
}

// --- Theme & Colors ---

val PastelGreen = Color(0xFFB9FBC0)
val SoftBlue = Color(0xFFA3C4F3)
val BrightYellow = Color(0xFFFBF8CC)
val CoralRed = Color(0xFFFFB5A7)
val TextColor = Color(0xFF333333)

private val AppColorScheme = lightColorScheme(
    primary = SoftBlue,
    secondary = PastelGreen,
    tertiary = BrightYellow,
    background = Color.White,
    surface = Color.White,
    onPrimary = TextColor,
    onSecondary = TextColor,
    onTertiary = TextColor,
    onBackground = TextColor,
    onSurface = TextColor
)

@Composable
fun LittleKidsQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography(),
        content = content
    )
}

// --- MainActivity ---

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LittleKidsQuizTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuizApp()
                }
            }
        }
    }
}

// --- UI Composables ---

@Composable
fun QuizApp(viewModel: QuizViewModel = viewModel()) {
    AnimatedContent(
        targetState = viewModel.currentScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
        }, 
        label = "ScreenTransition"
    ) { state ->
        when (state) {
            ScreenState.WELCOME -> WelcomeScreen(onStartClick = { viewModel.startQuiz() })
            ScreenState.QUIZ -> QuizScreen(viewModel = viewModel)
            ScreenState.REWARD -> RewardScreen(
                score = viewModel.score,
                totalQuestions = viewModel.questions.size,
                onPlayAgainClick = { viewModel.resetQuiz() }
            )
        }
    }
}

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftBlue)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Star Icon",
            tint = BrightYellow,
            modifier = Modifier.size(140.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Little Kids\nIslamic Quiz",
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextColor,
            textAlign = TextAlign.Center,
            lineHeight = 48.sp
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onStartClick,
            colors = ButtonDefaults.buttonColors(containerColor = PastelGreen),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Text(
                text = "Start Quiz",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor
            )
        }
    }
}

@Composable
fun QuizScreen(viewModel: QuizViewModel) {
    val currentQuestion = viewModel.questions[viewModel.currentQuestionIndex]
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrightYellow)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar (Question Counter & ScoreTracker)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${viewModel.currentQuestionIndex + 1}/${viewModel.questions.size}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Score",
                    tint = Color(0xFFFFC107), // Golden Star
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${viewModel.score}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Linear Progress Bar
        val progress = (viewModel.currentQuestionIndex + 1).toFloat() / viewModel.questions.size
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
            color = SoftBlue,
            trackColor = Color.White,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Question Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Text(
                text = currentQuestion.text,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(32.dp),
                lineHeight = 38.sp
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // 3 Colorful Options
        currentQuestion.options.forEachIndexed { index, optionText ->
            val isSelected = viewModel.selectedOptionIndex == index
            val isCorrectAnswer = currentQuestion.correctAnswerIndex == index
            val showCorrect = viewModel.isAnswerEvaluated && isCorrectAnswer
            val showIncorrect = viewModel.isAnswerEvaluated && isSelected && !isCorrectAnswer

            val backgroundColor = when {
                showCorrect -> PastelGreen
                showIncorrect -> CoralRed
                else -> Color.White
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .clickable(enabled = !viewModel.isAnswerEvaluated) {
                        viewModel.selectOption(index)
                        // Automatically move to the next question after brief delay for visual feedback
                        coroutineScope.launch {
                            delay(1500)
                            viewModel.nextQuestion()
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = backgroundColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = optionText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextColor,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (showCorrect) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Correct Star",
                            tint = Color(0xFF4CAF50), // Green correct star
                            modifier = Modifier.size(36.dp)
                        )
                    } else if (showIncorrect) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Incorrect",
                            tint = Color(0xFFF44336), // Red cross
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardScreen(score: Int, totalQuestions: Int, onPlayAgainClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PastelGreen)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Big Star",
            tint = BrightYellow,
            modifier = Modifier.size(160.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Masha'Allah!",
            fontSize = 52.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextColor,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "You scored",
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
            color = TextColor
        )
        Text(
            text = "$score / $totalQuestions",
            fontSize = 64.sp,
            fontWeight = FontWeight.Black,
            color = SoftBlue
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(
            onClick = onPlayAgainClick,
            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Text(
                text = "Play Again",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    LittleKidsQuizTheme {
        WelcomeScreen({})
    }
}

@Preview(showBackground = true)
@Composable
fun RewardScreenPreview() {
    LittleKidsQuizTheme {
        RewardScreen(score = 4, totalQuestions = 5, onPlayAgainClick = {})
    }
}
