package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuizData
import com.example.model.QuizLogic
import com.example.model.QuizQuestion
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TagPill
import com.example.ui.components.quizIcon
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NexaTheme
import kotlinx.coroutines.delay

@Composable
fun QuizRunnerScreen(
    quizId: String,
    isDaily: Boolean,
    autoShowExplanation: Boolean,
    savedBestScore: Int = 0,
    lastReward: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {},
    onBack: () -> Unit,
    onQuizCompleted: (quizId: String, isDaily: Boolean, score: Int, totalQuestions: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val baseQuizSet = remember(quizId, isDaily) {
        if (isDaily) QuizData.getDailyChallengeSet()
        else QuizData.getQuizById(quizId)
    }

    if (baseQuizSet == null || baseQuizSet.questions.isEmpty()) {
        Column(modifier = modifier.fillMaxSize()) {
            SubScreenTopBar(title = "الاختبار", onBack = onBack)
            EmptyStateBox(
                title = "الاختبار غير متوفر حالياً",
                description = "عذراً، لم يتم العثور على أسئلة لهذا الاختبار. اختر قسماً آخر من الرئيسية."
            )
        }
        return
    }

    // Start screen state (optional timer selection before question 1)
    var started by remember(baseQuizSet) { mutableStateOf(false) }
    var timerSecondsPerQuestion by remember(baseQuizSet) { mutableIntStateOf(0) } // 0 = disabled

    var attemptSeed by remember(baseQuizSet) { mutableIntStateOf(0) }
    val questions = remember(baseQuizSet, attemptSeed) {
        if (attemptSeed == 0) baseQuizSet.questions
        else baseQuizSet.questions.shuffled()
    }

    var currentIndex by remember(baseQuizSet, attemptSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(baseQuizSet, attemptSeed) { mutableStateOf<Int?>(null) }
    var timedOutCurrent by remember(baseQuizSet, attemptSeed, currentIndex) { mutableStateOf(false) }
    var showExplanationManual by remember(baseQuizSet, attemptSeed, currentIndex) { mutableStateOf(false) }
    var answersHistory by remember(baseQuizSet, attemptSeed) { mutableStateOf(listOf<Int>()) }
    var score by remember(baseQuizSet, attemptSeed) { mutableIntStateOf(0) }
    var finished by remember(baseQuizSet, attemptSeed) { mutableStateOf(false) }
    var recordedCompletion by remember(baseQuizSet, attemptSeed) { mutableStateOf(false) }
    var questionTimeLeft by remember(baseQuizSet, attemptSeed, currentIndex, timerSecondsPerQuestion) {
        mutableIntStateOf(timerSecondsPerQuestion)
    }

    val total = questions.size

    // Optional per-question countdown timer (only active once started and unanswered)
    LaunchedEffect(started, finished, currentIndex, selectedOption, timerSecondsPerQuestion) {
        if (started && !finished && timerSecondsPerQuestion > 0 && selectedOption == null) {
            questionTimeLeft = timerSecondsPerQuestion
            while (questionTimeLeft > 0) {
                delay(1000)
                questionTimeLeft -= 1
            }
            if (selectedOption == null) {
                timedOutCurrent = true
                selectedOption = -1 // locked as unanswered/wrong
                answersHistory = answersHistory + (-1)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = baseQuizSet.title, onBack = onBack)

        when {
            !started -> {
                QuizStartIntroView(
                    title = baseQuizSet.title,
                    quizId = baseQuizSet.id,
                    description = baseQuizSet.description,
                    questionCount = total,
                    savedBestScore = savedBestScore,
                    selectedTimerSeconds = timerSecondsPerQuestion,
                    onSelectTimer = { timerSecondsPerQuestion = it },
                    onStart = {
                        currentIndex = 0
                        selectedOption = null
                        timedOutCurrent = false
                        showExplanationManual = false
                        answersHistory = emptyList()
                        score = 0
                        finished = false
                        recordedCompletion = false
                        onClearReward()
                        started = true
                    },
                    onBackToSections = onBack
                )
            }

            finished -> {
                QuizResultView(
                    title = baseQuizSet.title,
                    questions = questions,
                    userAnswers = answersHistory,
                    score = score,
                    total = total,
                    previousBest = savedBestScore,
                    isDaily = isDaily,
                    rewardReceipt = lastReward,
                    onRetry = {
                        currentIndex = 0
                        selectedOption = null
                        timedOutCurrent = false
                        showExplanationManual = false
                        answersHistory = emptyList()
                        score = 0
                        finished = false
                        recordedCompletion = false
                        onClearReward()
                    },
                    onShuffleRetry = {
                        onClearReward()
                        attemptSeed += 1
                    },
                    onBackHome = onBack
                )
            }

            else -> {
                val question = questions[currentIndex]
                val remaining = QuizLogic.remainingAfterCurrent(currentIndex, total)
                val progress = (currentIndex + 1).toFloat() / total.toFloat()
                val isAnswered = selectedOption != null
                val shouldShowExplanation = isAnswered && (autoShowExplanation || showExplanationManual || timedOutCurrent)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "السؤال ${currentIndex + 1} من $total",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (remaining > 0) "المتبقي: $remaining سؤال" else "السؤال الأخير",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (timerSecondsPerQuestion > 0) {
                                TagPill(
                                    text = "${questionTimeLeft}ث",
                                    bgColor = if (questionTimeLeft <= 5) NexaTheme.colors.dangerContainer else NexaTheme.colors.cyanContainer,
                                    textColor = if (questionTimeLeft <= 5) NexaTheme.colors.danger else NexaTheme.colors.onCyanContainer
                                )
                            }
                            TagPill(
                                text = "النقاط: $score",
                                bgColor = NexaTheme.colors.goldContainer,
                                textColor = NexaTheme.colors.onGoldContainer
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("quiz_progress_bar"),
                        color = NexaTheme.colors.cyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.75f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TagPill(
                                text = question.categoryTitle,
                                bgColor = NexaTheme.colors.cyanContainer,
                                textColor = NexaTheme.colors.onCyanContainer
                            )
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEachIndexed { idx, optionText ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == question.correctIndex

                            val bgColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isCorrect -> NexaTheme.colors.successContainer
                                isSelected && !isCorrect -> NexaTheme.colors.dangerContainer
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            }
                            val borderColor = when {
                                !isAnswered -> NexaTheme.colors.cardBorder
                                isCorrect -> NexaTheme.colors.success
                                isSelected && !isCorrect -> NexaTheme.colors.danger
                                else -> NexaTheme.colors.cardBorder.copy(alpha = 0.5f)
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    // Strict single-answer locking: prevents changing or answering twice
                                    .clickable(enabled = !isAnswered) {
                                        if (selectedOption == null) {
                                            selectedOption = idx
                                            answersHistory = answersHistory + idx
                                            if (idx == question.correctIndex) {
                                                score += 1
                                            }
                                        }
                                    }
                                    .testTag("quiz_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(1.4.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isAnswered && isCorrect -> NexaTheme.colors.success
                                                    isAnswered && isSelected -> NexaTheme.colors.danger
                                                    else -> NexaTheme.colors.cyanContainer
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isAnswered && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "إجابة صحيحة",
                                                tint = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else if (isAnswered && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = "إجابة خاطئة",
                                                tint = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = listOf("أ", "ب", "ج", "د").getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NexaTheme.colors.onCyanContainer
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected || (isAnswered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (isAnswered && !shouldShowExplanation) {
                        TextButton(
                            onClick = { showExplanationManual = true },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(imageVector = Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("عرض توضيح الإجابة", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    AnimatedVisibility(visible = shouldShowExplanation) {
                        val wasCorrect = selectedOption == question.correctIndex
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (wasCorrect) NexaTheme.colors.successContainer else NexaTheme.colors.goldContainer,
                            border = BorderStroke(
                                1.dp,
                                if (wasCorrect) NexaTheme.colors.success else NexaTheme.colors.gold
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = "شرح الإجابة",
                                    tint = if (wasCorrect) NexaTheme.colors.success else NexaTheme.colors.onGoldContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = when {
                                            timedOutCurrent -> "انتهى الوقت — إليك الإجابة الصحيحة"
                                            wasCorrect -> "أحسنت! إجابة صحيحة"
                                            else -> "توضيح الإجابة الصحيحة"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (isAnswered) {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < total) {
                                    currentIndex += 1
                                    selectedOption = null
                                    timedOutCurrent = false
                                    showExplanationManual = false
                                } else {
                                    finished = true
                                    if (!recordedCompletion) {
                                        recordedCompletion = true
                                        onQuizCompleted(baseQuizSet.id, isDaily, score, total)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text(
                                text = if (currentIndex + 1 < total) "السؤال التالي" else "عرض النتيجة النهائية",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizStartIntroView(
    title: String,
    quizId: String,
    description: String,
    questionCount: Int,
    savedBestScore: Int,
    selectedTimerSeconds: Int,
    onSelectTimer: (Int) -> Unit,
    onStart: () -> Unit,
    onBackToSections: () -> Unit
) {
    val timerOptions = listOf(
        0 to "بدون مؤقت",
        20 to "20 ثانية",
        30 to "30 ثانية"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(NexaTheme.colors.cyanContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = quizIcon(quizId),
                contentDescription = title,
                tint = NexaTheme.colors.cyan,
                modifier = Modifier.size(44.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.75f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$questionCount",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NexaTheme.colors.cyan
                    )
                    Text(
                        text = "عدد الأسئلة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (savedBestScore > 0) "$savedBestScore / $questionCount" else "—",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NexaTheme.colors.gold
                    )
                    Text(
                        text = "أفضل نتيجة محلية",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = NexaTheme.colors.cyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "مؤقت اختياري لكل سؤال",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    timerOptions.forEach { (secs, label) ->
                        FilterChip(
                            selected = selectedTimerSeconds == secs,
                            onClick = { onSelectTimer(secs) },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexaTheme.colors.cyanContainer,
                                selectedLabelColor = NexaTheme.colors.onCyanContainer
                            ),
                            modifier = Modifier.testTag("quiz_timer_opt_$secs")
                        )
                    }
                }
            }
        }

        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldBright,
                contentColor = NavyDeep
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quiz_start_confirm_button")
        ) {
            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("ابدأ الاختبار الآن", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackToSections,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("عودة للأقسام", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun QuizResultView(
    title: String,
    questions: List<QuizQuestion>,
    userAnswers: List<Int>,
    score: Int,
    total: Int,
    previousBest: Int,
    isDaily: Boolean,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onRetry: () -> Unit,
    onShuffleRetry: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    var showReview by remember { mutableStateOf(false) }

    val stats = remember(score, total) { QuizLogic.computeStats(total = total, correct = score) }
    val isNewRecord = remember(score, previousBest) { score > previousBest && score > 0 }
    val displayBest = remember(score, previousBest) { QuizLogic.updateBestScore(previousBest, score) }
    val headline = when {
        stats.percentage >= 85 -> "أداء متميز ورائع!"
        stats.percentage >= 60 -> "نتيجة جيدة جداً!"
        else -> "محاولة موفقة — واصل التعلم"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(NexaTheme.colors.goldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "النتيجة",
                tint = NexaTheme.colors.gold,
                modifier = Modifier.size(46.dp)
            )
        }
        Text(
            text = headline,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = NexaTheme.colors.cyan
        )

        if (rewardReceipt != null) {
            RewardEarnedBanner(receipt = rewardReceipt)
        }

        // Complete Result Stats: Score, Percentage, Correct, Wrong
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${stats.correct} / ${stats.total}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NexaTheme.colors.cyan
                        )
                        Text(
                            text = "النتيجة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${stats.percentage}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NexaTheme.colors.gold
                        )
                        Text(
                            text = "النسبة المئوية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = NexaTheme.colors.successContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${stats.correct}",
                                style = MaterialTheme.typography.titleLarge,
                                color = NexaTheme.colors.success
                            )
                            Text(
                                text = "الصح",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = NexaTheme.colors.dangerContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${stats.wrong}",
                                style = MaterialTheme.typography.titleLarge,
                                color = NexaTheme.colors.danger
                            )
                            Text(
                                text = "الخطأ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (isNewRecord) {
            TagPill(
                text = "رقم قياسي جديد محلياً: $displayBest / $total",
                bgColor = NexaTheme.colors.goldContainer,
                textColor = NexaTheme.colors.onGoldContainer
            )
        }

        Text(
            text = if (isDaily) "تم حفظ نتيجتك اليومية محلياً على جهازك فقط (الأفضل: $displayBest / $total)."
            else "أفضل نتيجة محفوظة محلياً لهذا القسم: $displayBest / $total.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = NavyDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("quiz_retry_button")
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إعادة", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onShuffleRetry,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ترتيب عشوائي", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedButton(
            onClick = {
                val shareText = "حصلت على ${stats.correct} من ${stats.total} (${stats.percentage}%) في «$title» على Nexa World — عالم المعرفة والتحديات التعليمية!"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(intent, "مشاركة النتيجة"))
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quiz_share_result_button")
        ) {
            Icon(imageVector = Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("مشاركة النتيجة", style = MaterialTheme.typography.labelLarge)
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { showReview = !showReview }
                .testTag("quiz_toggle_review_button"),
            shape = RoundedCornerShape(16.dp),
            color = NexaTheme.colors.cyanContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "مراجعة إجاباتك (${stats.total} سؤال)",
                    style = MaterialTheme.typography.titleMedium,
                    color = NexaTheme.colors.onCyanContainer
                )
                Icon(
                    imageVector = if (showReview) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showReview) "إخفاء المراجعة" else "عرض المراجعة",
                    tint = NexaTheme.colors.onCyanContainer
                )
            }
        }

        AnimatedVisibility(visible = showReview) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                questions.forEachIndexed { idx, q ->
                    val chosen = userAnswers.getOrNull(idx)
                    val correct = chosen == q.correctIndex
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (correct) NexaTheme.colors.success else NexaTheme.colors.danger
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = if (correct) NexaTheme.colors.success else NexaTheme.colors.danger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "سؤال ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (correct) NexaTheme.colors.success else NexaTheme.colors.danger
                                )
                            }
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (chosen != null && !correct) {
                                Text(
                                    text = if (chosen == -1) "إجابتك: لم يُجب (انتهى الوقت)"
                                    else "إجابتك: ${q.options.getOrElse(chosen) { "" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexaTheme.colors.danger
                                )
                            }
                            Text(
                                text = "الإجابة الصحيحة: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = NexaTheme.colors.success
                            )
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBackHome,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quiz_back_to_sections_button")
        ) {
            Text("عودة للأقسام", style = MaterialTheme.typography.labelLarge)
        }
    }
}
