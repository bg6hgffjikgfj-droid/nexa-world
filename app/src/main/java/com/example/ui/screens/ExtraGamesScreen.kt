package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GamesContentData
import com.example.model.GameDifficulty
import com.example.ui.components.TagPill
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatDaily
import com.example.ui.theme.CatEnglish
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ExtraGamePhase { INTRO, PLAYING, RESULT }

// =========================================================================
// Game 8: Quick Wit (سرعة البديهة — short timed questions + speed bonus!)
// =========================================================================

@Composable
fun QuickWitGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(ExtraGamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var questions by remember {
        mutableStateOf(GamesContentData.quickWitQuestions.filter { it.difficulty == GameDifficulty.MEDIUM })
    }
    var index by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var lastEarned by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }

    val secondsPerQuestion = when (difficulty) {
        GameDifficulty.EASY -> 15
        GameDifficulty.MEDIUM -> 10
        GameDifficulty.HARD -> 7
    }
    val basePoints = when (difficulty) {
        GameDifficulty.EASY -> 10
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 20
    }

    fun startRound() {
        onClearReward()
        questions = GamesContentData.quickWitQuestions.filter { it.difficulty == difficulty }.shuffled()
        index = 0
        selectedIdx = null
        score = 0
        correctCount = 0
        lastEarned = 0
        isNewRecord = false
        timeLeft = secondsPerQuestion
        phase = ExtraGamePhase.PLAYING
    }

    fun advance() {
        if (index + 1 < questions.size) {
            index += 1
            selectedIdx = null
            lastEarned = 0
            timeLeft = secondsPerQuestion
        } else {
            if (score > localBest) {
                isNewRecord = true
                localBest = score
            }
            onFinished(score)
            phase = ExtraGamePhase.RESULT
        }
    }

    LaunchedEffect(phase, index, selectedIdx) {
        if (phase == ExtraGamePhase.PLAYING && selectedIdx == null) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            selectedIdx = -1 // timed out
            lastEarned = 0
        }
    }

    when (phase) {
        ExtraGamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Bolt,
            accentColor = CatDaily,
            title = "سرعة البديهة",
            instructions = "أجب عن الأسئلة القصيرة بأقصى سرعة! كل ثانية متبقية على المؤقت تمنحك نقاطاً إضافية أعلى.",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 15 ثانية لكل سؤال • +10 أساسية + مكافأة سرعة"
                GameDifficulty.MEDIUM -> "متوسط: 10 ثوانٍ لكل سؤال • +15 أساسية + مكافأة سرعة"
                GameDifficulty.HARD -> "صعب: 7 ثوانٍ لكل سؤال • +20 أساسية + مكافأة سرعة"
            },
            timerLabel = "$secondsPerQuestion ثانية لكل سؤال",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startRound,
            onBackToList = onBackToList,
            startTestTag = "quickwit_start_button"
        )

        ExtraGamePhase.RESULT -> GameResultPanel(
            title = "أنهيت تحدي سرعة البديهة!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$correctCount/${questions.size}" to "إجابات صحيحة",
                "${questions.size - correctCount}" to "فائتة / خاطئة",
                "$score" to "مجموع النقاط"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startRound,
            onBackToList = onBackToList
        )

        ExtraGamePhase.PLAYING -> {
            val current = questions[index]
            val locked = selectedIdx != null

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameHudChip("السؤال ${index + 1}/${questions.size}", modifier = Modifier.weight(1f))
                    GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                    GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                }

                LinearProgressIndicator(
                    progress = { (timeLeft.toFloat() / secondsPerQuestion.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (timeLeft <= 3) NexaTheme.colors.danger else NexaTheme.colors.gold
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, NexaTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TagPill(
                            text = "كل ثانية متبقية = +3 نقاط إضافية",
                            bgColor = NexaTheme.colors.goldContainer,
                            textColor = NexaTheme.colors.onGoldContainer
                        )
                        Text(
                            text = current.question,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                current.options.forEachIndexed { optIdx, optionText ->
                    val isSelected = selectedIdx == optIdx
                    val isCorrect = optIdx == current.correctIndex
                    val bgColor = when {
                        !locked -> MaterialTheme.colorScheme.surface
                        isCorrect -> NexaTheme.colors.successContainer
                        isSelected && !isCorrect -> NexaTheme.colors.dangerContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                    val borderColor = when {
                        !locked -> NexaTheme.colors.cardBorder
                        isCorrect -> NexaTheme.colors.success
                        isSelected && !isCorrect -> NexaTheme.colors.danger
                        else -> NexaTheme.colors.cardBorder.copy(alpha = 0.4f)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !locked) {
                                selectedIdx = optIdx
                                if (optIdx == current.correctIndex) {
                                    val speedBonus = timeLeft * 3
                                    val earned = basePoints + speedBonus
                                    score += earned
                                    correctCount += 1
                                    lastEarned = earned
                                } else {
                                    lastEarned = 0
                                }
                            }
                            .testTag("quickwit_opt_$optIdx"),
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(1.3.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (locked && isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "إجابة صحيحة",
                                    tint = NexaTheme.colors.success
                                )
                            } else if (locked && isSelected && !isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إجابة خاطئة",
                                    tint = NexaTheme.colors.danger
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = locked) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (lastEarned > 0) NexaTheme.colors.successContainer else NexaTheme.colors.dangerContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when {
                                        lastEarned > 0 -> "أحسنت! +$lastEarned نقطة (تتضمن مكافأة السرعة)"
                                        selectedIdx == -1 -> "انتهى الوقت!"
                                        else -> "إجابة غير صحيحة"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = current.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Button(
                            onClick = ::advance,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quickwit_next_button")
                        ) {
                            Text(
                                text = if (index + 1 < questions.size) "السؤال التالي" else "عرض النتيجة النهائية",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// Game 3: Odd One Out (اكتشف المختلف)
// =========================================================================

@Composable
fun OddOneOutGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(ExtraGamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.EASY) }
    var puzzles by remember {
        mutableStateOf(GamesContentData.oddOneOutPuzzles.filter { it.difficulty == GameDifficulty.EASY })
    }
    var index by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var timeLeft by remember { mutableIntStateOf(18) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }

    val secondsPerPuzzle = when (difficulty) {
        GameDifficulty.EASY -> 20
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 12
    }
    val ptsPerHit = when (difficulty) {
        GameDifficulty.EASY -> 10
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 20
    }

    fun startRound() {
        onClearReward()
        puzzles = GamesContentData.oddOneOutPuzzles.filter { it.difficulty == difficulty }.shuffled()
        index = 0
        selectedIdx = null
        score = 0
        correctCount = 0
        isNewRecord = false
        timeLeft = secondsPerPuzzle
        phase = ExtraGamePhase.PLAYING
    }

    fun nextPuzzle() {
        if (index + 1 < puzzles.size) {
            index += 1
            selectedIdx = null
            timeLeft = secondsPerPuzzle
        } else {
            if (score > localBest) {
                isNewRecord = true
                localBest = score
            }
            onFinished(score)
            phase = ExtraGamePhase.RESULT
        }
    }

    LaunchedEffect(phase, index, selectedIdx) {
        if (phase == ExtraGamePhase.PLAYING && selectedIdx == null) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            selectedIdx = -1
        }
    }

    when (phase) {
        ExtraGamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.FilterCenterFocus,
            accentColor = CatCulture,
            title = "اكتشف المختلف",
            instructions = "اقرأ العناصر الأربعة واختر العنصر الوحيد الذي لا ينتمي لبقية المجموعة منطقياً أو علمياً أو لغوياً.",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 6 تحديات يومية • 20 ثانية لكل سؤال"
                GameDifficulty.MEDIUM -> "متوسط: 6 تحديات معرفية • 15 ثانية لكل سؤال"
                GameDifficulty.HARD -> "صعب: 6 تحديات علمية ومنطقية • 12 ثانية لكل سؤال"
            },
            timerLabel = "$secondsPerPuzzle ثانية لكل سؤال",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startRound,
            onBackToList = onBackToList,
            startTestTag = "ooo_start_button"
        )

        ExtraGamePhase.RESULT -> GameResultPanel(
            title = "أنهيت لعبة اكتشف المختلف!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$correctCount/${puzzles.size}" to "إجابات صحيحة",
                "${puzzles.size - correctCount}" to "فائتة / خاطئة",
                "$score" to "مجموع النقاط"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startRound,
            onBackToList = onBackToList
        )

        ExtraGamePhase.PLAYING -> {
            val current = puzzles[index]
            val locked = selectedIdx != null

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameHudChip("السؤال ${index + 1}/${puzzles.size}", modifier = Modifier.weight(1f))
                    GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                    GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                }

                LinearProgressIndicator(
                    progress = { (timeLeft.toFloat() / secondsPerPuzzle.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (timeLeft <= 4) NexaTheme.colors.danger else NexaTheme.colors.cyan
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, NexaTheme.colors.cardBorder)
                ) {
                    Text(
                        text = current.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(22.dp)
                    )
                }

                AdaptiveChunkedGrid(
                    items = current.items.mapIndexed { i, label -> i to label },
                    columns = 2,
                    horizontalSpacing = 12.dp,
                    verticalSpacing = 12.dp
                ) { (idx, label) ->
                    val isSelected = selectedIdx == idx
                    val isOdd = idx == current.oddIndex
                    val bgColor = when {
                        !locked -> MaterialTheme.colorScheme.surface
                        isOdd -> NexaTheme.colors.successContainer
                        isSelected && !isOdd -> NexaTheme.colors.dangerContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        !locked -> NexaTheme.colors.cardBorder
                        isOdd -> NexaTheme.colors.success
                        isSelected && !isOdd -> NexaTheme.colors.danger
                        else -> NexaTheme.colors.cardBorder.copy(alpha = 0.4f)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !locked) {
                                selectedIdx = idx
                                if (idx == current.oddIndex) {
                                    correctCount += 1
                                    score += ptsPerHit
                                }
                            }
                            .testTag("ooo_opt_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(1.4.dp, borderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = locked) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selectedIdx == current.oddIndex) NexaTheme.colors.successContainer else NexaTheme.colors.goldContainer
                        ) {
                            Text(
                                text = current.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Button(
                            onClick = ::nextPuzzle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (index + 1 < puzzles.size) "السؤال التالي" else "عرض النتيجة النهائية",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// Game 4: Sequence Memory (ذاكرة التسلسل — Simon-says glowing tiles)
// =========================================================================

@Composable
fun SequenceMemoryGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    val tileColors = remember {
        listOf(
            Color(0xFF0EA5E9), // sky cyan
            Color(0xFF10B981), // emerald
            Color(0xFFF59E0B), // gold
            Color(0xFFEF4444)  // coral red
        )
    }
    val tileLabels = remember { listOf("سماوي", "أخضر", "ذهبي", "أحمر") }

    var phase by remember { mutableStateOf(ExtraGamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var userInput by remember { mutableStateOf(listOf<Int>()) }
    var isShowingSequence by remember { mutableStateOf(false) }
    var highlightedTile by remember { mutableStateOf<Int?>(null) }
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("راقب التسلسل المضيء...") }
    var roundTrigger by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(20) }
    val scope = rememberCoroutineScope()

    val flashMs = when (difficulty) {
        GameDifficulty.EASY -> 620L
        GameDifficulty.MEDIUM -> 460L
        GameDifficulty.HARD -> 330L
    }
    val inputTimeSeconds = when (difficulty) {
        GameDifficulty.EASY -> 22
        GameDifficulty.MEDIUM -> 18
        GameDifficulty.HARD -> 14
    }
    val startLength = when (difficulty) {
        GameDifficulty.EASY -> 2
        GameDifficulty.MEDIUM -> 3
        GameDifficulty.HARD -> 4
    }
    val pointsPerRound = when (difficulty) {
        GameDifficulty.EASY -> 10
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 25
    }

    fun endGame() {
        if (score > localBest) {
            isNewRecord = true
            localBest = score
        }
        onFinished(score)
        phase = ExtraGamePhase.RESULT
    }

    fun startRound() {
        onClearReward()
        val initial = List(startLength) { (0..3).random() }
        sequence = initial
        userInput = emptyList()
        round = 1
        score = 0
        isNewRecord = false
        timeLeft = inputTimeSeconds
        statusText = "راقب التسلسل المضيء..."
        phase = ExtraGamePhase.PLAYING
        roundTrigger += 1
    }

    LaunchedEffect(phase, roundTrigger) {
        if (phase == ExtraGamePhase.PLAYING && sequence.isNotEmpty()) {
            isShowingSequence = true
            userInput = emptyList()
            statusText = "راقب التسلسل المضيء (${sequence.size} خطوات)..."
            delay(450)
            for (tileIdx in sequence) {
                highlightedTile = tileIdx
                delay(flashMs)
                highlightedTile = null
                delay(200)
            }
            isShowingSequence = false
            timeLeft = inputTimeSeconds
            statusText = "دورك! أعد الضغط بنفس الترتيب."
        }
    }

    LaunchedEffect(phase, isShowingSequence, roundTrigger) {
        if (phase == ExtraGamePhase.PLAYING && !isShowingSequence) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            endGame()
        }
    }

    when (phase) {
        ExtraGamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.GridView,
            accentColor = CatEnglish,
            title = "ذاكرة التسلسل",
            instructions = "شاهد المربعات وهي تضيء بالتتابع، ثم أعد الضغط عليها بالترتيب نفسه! في كل جولة يزيد التسلسل بخطوة إضافية.",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: يبدأ بخطوتين • سرعة هادئة • 22 ثانية للإدخال"
                GameDifficulty.MEDIUM -> "متوسط: يبدأ بـ 3 خطوات • سرعة متوسطة • 18 ثانية للإدخال"
                GameDifficulty.HARD -> "صعب: يبدأ بـ 4 خطوات • سرعة عالية • 14 ثانية للإدخال"
            },
            timerLabel = "$inputTimeSeconds ثانية لكل جولة",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startRound,
            onBackToList = onBackToList,
            startTestTag = "sequence_start_button"
        )

        ExtraGamePhase.RESULT -> GameResultPanel(
            title = "انتهت جولة ذاكرة التسلسل!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$round" to "الجولة التي وصلت لها",
                "${sequence.size}" to "أطول تسلسل",
                "$score" to "مجموع النقاط"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startRound,
            onBackToList = onBackToList
        )

        ExtraGamePhase.PLAYING -> Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameHudChip("الجولة: $round", modifier = Modifier.weight(1f))
                GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                GameHudChip(
                    if (isShowingSequence) "شاهد..." else "الوقت: ${timeLeft}ث",
                    modifier = Modifier.weight(1f)
                )
            }

            TagPill(
                text = statusText,
                bgColor = if (isShowingSequence) NexaTheme.colors.goldContainer else NexaTheme.colors.cyanContainer,
                textColor = if (isShowingSequence) NexaTheme.colors.onGoldContainer else NexaTheme.colors.onCyanContainer
            )

            Text(
                text = "التقدم: ${userInput.size} / ${sequence.size}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            AdaptiveChunkedGrid(
                items = (0..3).toList(),
                columns = 2,
                horizontalSpacing = 14.dp,
                verticalSpacing = 14.dp
            ) { tileIdx ->
                val baseColor = tileColors[tileIdx]
                val lit = highlightedTile == tileIdx
                val animatedBg by animateColorAsState(
                    targetValue = if (lit) baseColor else baseColor.copy(alpha = 0.28f),
                    label = "seqTileBg"
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = !isShowingSequence) {
                            scope.launch {
                                highlightedTile = tileIdx
                                delay(160)
                                highlightedTile = null
                            }
                            val expected = sequence.getOrNull(userInput.size)
                            if (tileIdx == expected) {
                                val nextInput = userInput + tileIdx
                                userInput = nextInput
                                if (nextInput.size == sequence.size) {
                                    score += pointsPerRound
                                    round += 1
                                    sequence = sequence + (0..3).random()
                                    roundTrigger += 1
                                }
                            } else {
                                endGame()
                            }
                        }
                        .testTag("seq_tile_$tileIdx"),
                    shape = RoundedCornerShape(22.dp),
                    color = animatedBg,
                    border = BorderStroke(
                        width = if (lit) 3.dp else 1.5.dp,
                        color = if (lit) PureWhite else baseColor
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tileLabels[tileIdx],
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (lit) PureWhite else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اضغط على المربعات بنفس ترتيب إضاءتها دون خطأ.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
