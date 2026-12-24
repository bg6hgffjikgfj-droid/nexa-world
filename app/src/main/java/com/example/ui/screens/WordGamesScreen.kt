package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GamesContentData
import com.example.model.GameDifficulty
import com.example.ui.components.TagPill
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatWords
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NexaTheme
import kotlinx.coroutines.delay

private enum class WordGamePhase { INTRO, PLAYING, RESULT }

// =========================================================================
// Game 5: Word Scramble (30 unique words across Easy / Medium / Hard)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordScrambleGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(WordGamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.EASY) }
    var roundItems by remember {
        mutableStateOf(GamesContentData.wordScrambles.filter { it.difficulty == GameDifficulty.EASY })
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isSolved by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(40) }
    var timedOut by remember { mutableStateOf(false) }

    val timePerWord = when (difficulty) {
        GameDifficulty.EASY -> 45
        GameDifficulty.MEDIUM -> 35
        GameDifficulty.HARD -> 30
    }
    val basePoints = when (difficulty) {
        GameDifficulty.EASY -> 10
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 20
    }

    fun startRound() {
        onClearReward()
        roundItems = GamesContentData.wordScrambles.filter { it.difficulty == difficulty }.shuffled()
        index = 0
        score = 0
        solvedCount = 0
        isNewRecord = false
        showHint = false
        feedback = null
        isSolved = false
        timedOut = false
        timeLeft = timePerWord
        phase = WordGamePhase.PLAYING
    }

    fun finishGame() {
        if (score > localBest) {
            isNewRecord = true
            localBest = score
        }
        onFinished(score)
        phase = WordGamePhase.RESULT
    }

    fun moveToNext() {
        if (index + 1 < roundItems.size) {
            index += 1
            showHint = false
            feedback = null
            isSolved = false
            timedOut = false
            timeLeft = timePerWord
        } else {
            finishGame()
        }
    }

    LaunchedEffect(phase, index, isSolved, timedOut) {
        if (phase == WordGamePhase.PLAYING && !isSolved && !timedOut) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            timedOut = true
            feedback = "انتهى الوقت! الكلمة الصحيحة هي «${roundItems[index].word}»"
        }
    }

    when (phase) {
        WordGamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Translate,
            accentColor = CatWords,
            title = "ترتيب الحروف",
            instructions = "أعد ترتيب الحروف المبعثرة لتكوين كلمة عربية صحيحة بالاستعانة بالوصف والتلميح (30 كلمة موزعة على 3 مستويات).",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 10 كلمات قصيرة • 45 ثانية لكل كلمة • 10 نقاط"
                GameDifficulty.MEDIUM -> "متوسط: 10 كلمات ثقافية وعلمية • 35 ثانية لكل كلمة • 15 نقطة"
                GameDifficulty.HARD -> "صعب: 10 مصطلحات متقدمة • 30 ثانية لكل كلمة • 20 نقطة"
            },
            timerLabel = "$timePerWord ثانية لكل كلمة",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startRound,
            onBackToList = onBackToList,
            startTestTag = "scramble_start_button"
        )

        WordGamePhase.RESULT -> GameResultPanel(
            title = "أنهيت جولة ترتيب الحروف!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$solvedCount/${roundItems.size}" to "كلمات صحيحة",
                "${GamesContentData.wordScrambles.size}" to "إجمالي الكلمات",
                "$score" to "مجموع النقاط"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startRound,
            onBackToList = onBackToList
        )

        WordGamePhase.PLAYING -> {
            val current = roundItems[index]
            val letters = remember(index, current.id) {
                val original = current.word.toList()
                var shuffled = original.shuffled()
                if (shuffled.joinToString("") == current.word && original.size > 1) {
                    shuffled = original.reversed()
                }
                shuffled.mapIndexed { i, ch -> i to ch }
            }
            var pickedIndices by remember(index, current.id) { mutableStateOf(listOf<Int>()) }
            val assembled = pickedIndices.mapNotNull { i -> letters.firstOrNull { it.first == i }?.second }.joinToString("")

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
                    GameHudChip("الكلمة: ${index + 1}/${roundItems.size}", modifier = Modifier.weight(1f))
                    GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                    GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                }

                LinearProgressIndicator(
                    progress = { (timeLeft.toFloat() / timePerWord.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (timeLeft <= 8) NexaTheme.colors.danger else NexaTheme.colors.cyan
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NexaTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TagPill(
                            text = "${current.topic} • ${current.difficulty.label}",
                            bgColor = NexaTheme.colors.cyanContainer,
                            textColor = NexaTheme.colors.onCyanContainer
                        )
                        Text(
                            text = current.clue,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = assembled.ifEmpty { "اضغط على الحروف بالأسفل لتكوين الكلمة" },
                                fontSize = if (assembled.isEmpty()) 14.sp else 26.sp,
                                fontWeight = if (assembled.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                                color = if (assembled.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else NexaTheme.colors.cyan,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    letters.forEach { (letterId, ch) ->
                        val used = pickedIndices.contains(letterId)
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !used && !isSolved && !timedOut) {
                                    pickedIndices = pickedIndices + letterId
                                    feedback = null
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (used) MaterialTheme.colorScheme.surfaceVariant else NexaTheme.colors.cyanContainer,
                            border = BorderStroke(
                                1.2.dp,
                                if (used) NexaTheme.colors.cardBorder.copy(alpha = 0.4f) else NexaTheme.colors.cyan
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch.toString(),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f) else NexaTheme.colors.onCyanContainer
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = feedback != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSolved) NexaTheme.colors.successContainer else NexaTheme.colors.dangerContainer
                    ) {
                        Text(
                            text = feedback.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showHint && !isSolved) {
                    Text(
                        text = "تلميح: تبدأ الكلمة بحرف «${current.word.first()}» وتتكون من ${current.word.length} أحرف (استخدام التلميح يقلل نقاط السرعة قليلاً).",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexaTheme.colors.gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (pickedIndices.isNotEmpty() && !isSolved && !timedOut) {
                                pickedIndices = pickedIndices.dropLast(1)
                                feedback = null
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "حذف حرف",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مسح", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { showHint = true },
                        enabled = !isSolved && !timedOut,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "تلميح",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تلميح", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = ::moveToNext,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "تخطي",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تخطي", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (!isSolved && !timedOut) {
                    Button(
                        onClick = {
                            if (assembled == current.word) {
                                val bonus = if (!showHint) (timeLeft / 5) else 0
                                val earned = basePoints + bonus
                                score += earned
                                solvedCount += 1
                                isSolved = true
                                feedback = "ممتاز! الكلمة «${current.word}» (+$earned نقطة)"
                            } else {
                                feedback = "حاول مجدداً — ترتيب الحروف غير صحيح بعد."
                            }
                        },
                        enabled = assembled.length == current.word.length,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("scramble_check_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تحقق من الكلمة", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = ::moveToNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldBright,
                            contentColor = NavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("scramble_next_button")
                    ) {
                        Text(
                            text = if (index + 1 < roundItems.size) "الكلمة التالية" else "عرض النتيجة النهائية",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// Game 7: Riddles (20 unique original logic & cultural riddles)
// =========================================================================

@Composable
fun RiddlesGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(WordGamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.EASY) }
    var roundRiddles by remember {
        mutableStateOf(GamesContentData.riddles.filter { it.difficulty == GameDifficulty.EASY })
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var showAnswer by remember { mutableStateOf(false) }
    var ratedCurrent by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(35) }
    var timedOut by remember { mutableStateOf(false) }

    val timePerRiddle = when (difficulty) {
        GameDifficulty.EASY -> 40
        GameDifficulty.MEDIUM -> 35
        GameDifficulty.HARD -> 30
    }
    val basePoints = when (difficulty) {
        GameDifficulty.EASY -> 10
        GameDifficulty.MEDIUM -> 15
        GameDifficulty.HARD -> 20
    }

    fun startRound() {
        onClearReward()
        roundRiddles = GamesContentData.riddles.filter { it.difficulty == difficulty }
        index = 0
        score = 0
        solvedCount = 0
        isNewRecord = false
        showHint = false
        showAnswer = false
        ratedCurrent = false
        timedOut = false
        timeLeft = timePerRiddle
        phase = WordGamePhase.PLAYING
    }

    fun finishGame() {
        if (score > localBest) {
            isNewRecord = true
            localBest = score
        }
        onFinished(score)
        phase = WordGamePhase.RESULT
    }

    fun nextRiddle() {
        if (index + 1 < roundRiddles.size) {
            index += 1
            showHint = false
            showAnswer = false
            ratedCurrent = false
            timedOut = false
            timeLeft = timePerRiddle
        } else {
            finishGame()
        }
    }

    LaunchedEffect(phase, index, showAnswer, timedOut) {
        if (phase == WordGamePhase.PLAYING && !showAnswer && !timedOut) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            timedOut = true
            showAnswer = true
        }
    }

    when (phase) {
        WordGamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Extension,
            accentColor = CatHistory,
            title = "تحدي الألغاز الذكية",
            instructions = "اقرأ اللغز وفكّر فيه جيداً قبل انتهاء المؤقت. يمكنك إظهار التلميح ثم كشف الحل وتسجيل ما إذا كنت قد عرفته (20 لغزاً أصلياً!).",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 7 ألغاز كلاسيكية • 40 ثانية للغز • 10 نقاط"
                GameDifficulty.MEDIUM -> "متوسط: 7 ألغاز لغوية وذكية • 35 ثانية للغز • 15 نقطة"
                GameDifficulty.HARD -> "صعب: 6 ألغاز منطقية مركزة • 30 ثانية للغز • 20 نقطة"
            },
            timerLabel = "$timePerRiddle ثانية للغز",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startRound,
            onBackToList = onBackToList,
            startTestTag = "riddle_start_button"
        )

        WordGamePhase.RESULT -> GameResultPanel(
            title = "أنهيت تحدي الألغاز!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$solvedCount/${roundRiddles.size}" to "ألغاز عرفتها",
                "${GamesContentData.riddles.size}" to "إجمالي الألغاز",
                "$score" to "مجموع النقاط"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startRound,
            onBackToList = onBackToList
        )

        WordGamePhase.PLAYING -> {
            val current = roundRiddles[index]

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
                    GameHudChip("اللغز ${index + 1}/${roundRiddles.size}", modifier = Modifier.weight(1f))
                    GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                    GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                }

                LinearProgressIndicator(
                    progress = { (timeLeft.toFloat() / timePerRiddle.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (timeLeft <= 8) NexaTheme.colors.danger else NexaTheme.colors.gold
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, NexaTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TagPill(
                            text = "مستوى: ${current.difficulty.label}",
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

                AnimatedVisibility(visible = showHint) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = NexaTheme.colors.goldContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = NexaTheme.colors.onGoldContainer
                            )
                            Text(
                                text = "تلميح: ${current.hint}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NexaTheme.colors.onGoldContainer
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showAnswer) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NexaTheme.colors.successContainer,
                        border = BorderStroke(1.dp, NexaTheme.colors.success)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (timedOut) "انتهى الوقت! الإجابة: ${current.answer}" else "الإجابة: ${current.answer}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = current.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!showAnswer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showHint = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("أظهر التلميح", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { showAnswer = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("riddle_reveal_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("كشف الحل", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else if (!ratedCurrent && !timedOut) {
                    Text(
                        text = "هل توصّلت إلى الحل قبل كشفه؟",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val pts = if (showHint) (basePoints * 2 / 3) else basePoints
                                score += pts
                                solvedCount += 1
                                ratedCurrent = true
                                nextRiddle()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NexaTheme.colors.success,
                                contentColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("riddle_knew_it_button")
                        ) {
                            Text("نعم، عرفته!", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                ratedCurrent = true
                                nextRiddle()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("riddle_missed_it_button")
                        ) {
                            Text("لم أعرفه", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Button(
                        onClick = ::nextRiddle,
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
                            text = if (index + 1 < roundRiddles.size) "اللغز التالي" else "عرض النتيجة النهائية",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
