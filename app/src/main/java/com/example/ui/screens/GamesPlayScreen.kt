package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameDifficulty
import com.example.model.GameType
import com.example.model.UserPreferences
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TagPill
import com.example.ui.theme.CatBrain
import com.example.ui.theme.CatGeneral
import com.example.ui.theme.CatScience
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GamePlayerScreen(
    gameType: GameType,
    preferences: UserPreferences,
    lastReward: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {},
    onMemoryWon: (Int) -> Unit,
    onStroopFinished: (Int) -> Unit,
    onMathFinished: (Int) -> Unit,
    onGameCompleted: (String, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(gameType) {
        onClearReward()
    }

    val title = when (gameType) {
        GameType.MEMORY_MATCH -> "مطابقة الذاكرة"
        GameType.COLOR_FOCUS -> "سرعة الانتباه والألوان"
        GameType.WORD_SCRAMBLE -> "ترتيب الحروف"
        GameType.RIDDLES -> "تحدي الألغاز الذكية"
        GameType.MENTAL_MATH -> "تحدي الحساب السريع"
        GameType.ODD_ONE_OUT -> "اكتشف المختلف"
        GameType.SEQUENCE_MEMORY -> "ذاكرة التسلسل"
        GameType.QUICK_WIT -> "سرعة البديهة"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = title, onBack = onBack)
        when (gameType) {
            GameType.MEMORY_MATCH -> MemoryMatchGame(
                savedBestScore = preferences.gameBestScores[GameType.MEMORY_MATCH.name] ?: 0,
                onWon = { moves, score ->
                    onMemoryWon(moves)
                    onGameCompleted(GameType.MEMORY_MATCH.name, score)
                },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.COLOR_FOCUS -> ColorFocusGame(
                savedBestScore = maxOf(
                    preferences.bestStroopScore,
                    preferences.gameBestScores[GameType.COLOR_FOCUS.name] ?: 0
                ),
                onFinished = { score ->
                    onStroopFinished(score)
                    onGameCompleted(GameType.COLOR_FOCUS.name, score)
                },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.WORD_SCRAMBLE -> WordScrambleGame(
                savedBestScore = preferences.gameBestScores[GameType.WORD_SCRAMBLE.name] ?: 0,
                onFinished = { score -> onGameCompleted(GameType.WORD_SCRAMBLE.name, score) },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.RIDDLES -> RiddlesGame(
                savedBestScore = preferences.gameBestScores[GameType.RIDDLES.name] ?: 0,
                onFinished = { score -> onGameCompleted(GameType.RIDDLES.name, score) },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.MENTAL_MATH -> MentalMathGame(
                savedBestScore = maxOf(
                    preferences.bestMathScore,
                    preferences.gameBestScores[GameType.MENTAL_MATH.name] ?: 0
                ),
                onFinished = { score ->
                    onMathFinished(score)
                    onGameCompleted(GameType.MENTAL_MATH.name, score)
                },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.ODD_ONE_OUT -> OddOneOutGame(
                savedBestScore = preferences.gameBestScores[GameType.ODD_ONE_OUT.name] ?: 0,
                onFinished = { score -> onGameCompleted(GameType.ODD_ONE_OUT.name, score) },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.SEQUENCE_MEMORY -> SequenceMemoryGame(
                savedBestScore = preferences.gameBestScores[GameType.SEQUENCE_MEMORY.name] ?: 0,
                onFinished = { score -> onGameCompleted(GameType.SEQUENCE_MEMORY.name, score) },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
            GameType.QUICK_WIT -> QuickWitGame(
                savedBestScore = preferences.gameBestScores[GameType.QUICK_WIT.name] ?: 0,
                onFinished = { score -> onGameCompleted(GameType.QUICK_WIT.name, score) },
                onBackToList = onBack,
                rewardReceipt = lastReward,
                onClearReward = onClearReward
            )
        }
    }
}

private enum class GamePhase { INTRO, PLAYING, RESULT }

// =========================================================================
// Game 6: Memory Match (pairs scale by difficulty: 4 / 6 / 8 pairs)
// =========================================================================

private data class MemoryTile(
    val id: Int,
    val pairKey: Int,
    val label: String,
    val icon: ImageVector,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

private fun memoryPairsFor(diff: GameDifficulty): Int = when (diff) {
    GameDifficulty.EASY -> 4
    GameDifficulty.MEDIUM -> 6
    GameDifficulty.HARD -> 8
}

private fun memoryTimeLimitFor(diff: GameDifficulty): Int = when (diff) {
    GameDifficulty.EASY -> 60
    GameDifficulty.MEDIUM -> 80
    GameDifficulty.HARD -> 105
}

private fun memoryColumnsFor(diff: GameDifficulty): Int = when (diff) {
    GameDifficulty.EASY -> 2
    GameDifficulty.MEDIUM -> 3
    GameDifficulty.HARD -> 4
}

private fun buildMemoryDeck(difficulty: GameDifficulty): List<MemoryTile> {
    val allSymbols = listOf(
        Triple(1, "العلم", Icons.Rounded.Science),
        Triple(2, "الكتاب", Icons.AutoMirrored.Rounded.MenuBook),
        Triple(3, "الفكرة", Icons.Rounded.Lightbulb),
        Triple(4, "البوصلة", Icons.Rounded.Explore),
        Triple(5, "العقل", Icons.Rounded.Psychology),
        Triple(6, "النجوم", Icons.Rounded.AutoAwesome),
        Triple(7, "الكوكب", Icons.Rounded.Public),
        Triple(8, "التميز", Icons.Rounded.Star)
    )
    val selected = allSymbols.take(memoryPairsFor(difficulty))
    var nextId = 0
    return selected.flatMap { (key, label, icon) ->
        listOf(
            MemoryTile(id = nextId++, pairKey = key, label = label, icon = icon),
            MemoryTile(id = nextId++, pairKey = key, label = label, icon = icon)
        )
    }.shuffled()
}

@Composable
private fun MemoryMatchGame(
    savedBestScore: Int,
    onWon: (moves: Int, score: Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(GamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var deck by remember { mutableStateOf(buildMemoryDeck(GameDifficulty.MEDIUM)) }
    var firstSelectedIdx by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var isBusy by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(memoryTimeLimitFor(GameDifficulty.MEDIUM)) }
    var finalScore by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var wonAll by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val totalPairs = memoryPairsFor(difficulty)
    val matchedCount = deck.count { it.isMatched } / 2
    val totalTime = memoryTimeLimitFor(difficulty)
    val columns = memoryColumnsFor(difficulty)

    fun startNewGame() {
        onClearReward()
        deck = buildMemoryDeck(difficulty)
        firstSelectedIdx = null
        moves = 0
        isBusy = false
        timeLeft = memoryTimeLimitFor(difficulty)
        finalScore = 0
        isNewRecord = false
        wonAll = false
        phase = GamePhase.PLAYING
    }

    fun finishRound(completedAll: Boolean) {
        if (phase != GamePhase.PLAYING) return
        wonAll = completedAll
        val mult = when (difficulty) {
            GameDifficulty.EASY -> 1
            GameDifficulty.MEDIUM -> 2
            GameDifficulty.HARD -> 3
        }
        val matchPts = matchedCount * 20 * mult
        val timeBonus = if (completedAll) timeLeft * 2 else 0
        val efficiencyBonus = if (completedAll) ((totalPairs * 3 - moves).coerceAtLeast(0)) * 5 else 0
        val computedScore = matchPts + timeBonus + efficiencyBonus
        finalScore = computedScore
        if (computedScore > localBest) {
            isNewRecord = true
            localBest = computedScore
        }
        if (completedAll) {
            onWon(moves.coerceAtLeast(1), computedScore)
        } else if (computedScore > 0) {
            onWon(moves.coerceAtLeast(1), computedScore)
        }
        phase = GamePhase.RESULT
    }

    LaunchedEffect(phase, matchedCount) {
        if (phase == GamePhase.PLAYING && matchedCount == totalPairs) {
            delay(350)
            finishRound(completedAll = true)
        }
    }

    LaunchedEffect(phase) {
        if (phase == GamePhase.PLAYING) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            finishRound(completedAll = false)
        }
    }

    when (phase) {
        GamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Psychology,
            accentColor = CatBrain,
            title = "مطابقة الذاكرة",
            instructions = "اقلب بطاقتين في كل مرة وابحث عن الأزواج المتطابقة من رموز المعرفة قبل نفاد الوقت.",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 8 بطاقات (4 أزواج) • 60 ثانية"
                GameDifficulty.MEDIUM -> "متوسط: 12 بطاقة (6 أزواج) • 80 ثانية"
                GameDifficulty.HARD -> "صعب: 16 بطاقة (8 أزواج) • 105 ثانية"
            },
            timerLabel = "المؤقت: $totalTime ثانية",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startNewGame,
            onBackToList = onBackToList,
            startTestTag = "memory_start_button"
        )

        GamePhase.RESULT -> GameResultPanel(
            title = if (wonAll) "رائع! طابقت كل البطاقات" else "انتهى الوقت!",
            score = finalScore,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$matchedCount/$totalPairs" to "الأزواج المطابقة",
                "$moves" to "المحاولات",
                "${totalTime - timeLeft}ث" to "الوقت المستغرق"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startNewGame,
            onBackToList = onBackToList
        )

        GamePhase.PLAYING -> Column(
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
                GameHudChip("الأزواج: $matchedCount/$totalPairs", modifier = Modifier.weight(1f))
                GameHudChip("المحاولات: $moves", modifier = Modifier.weight(1f))
                GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
            }

            LinearProgressIndicator(
                progress = { (timeLeft.toFloat() / totalTime.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (timeLeft <= 15) NexaTheme.colors.danger else NexaTheme.colors.cyan
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                deck.chunked(columns).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, tile ->
                            val actualIdx = rowIdx * columns + colIdx
                            val revealed = tile.isFlipped || tile.isMatched
                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    tile.isMatched -> NexaTheme.colors.successContainer
                                    tile.isFlipped -> NexaTheme.colors.cyanContainer
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                label = "memoryTileBg"
                            )

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(if (columns == 4) 0.86f else 0.96f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !revealed && !isBusy) {
                                        deck = deck.toMutableList().also {
                                            it[actualIdx] = tile.copy(isFlipped = true)
                                        }
                                        val first = firstSelectedIdx
                                        if (first == null) {
                                            firstSelectedIdx = actualIdx
                                        } else {
                                            moves += 1
                                            val firstTile = deck[first]
                                            if (firstTile.pairKey == tile.pairKey) {
                                                deck = deck.toMutableList().also {
                                                    it[first] = it[first].copy(isMatched = true)
                                                    it[actualIdx] = it[actualIdx].copy(isMatched = true)
                                                }
                                                firstSelectedIdx = null
                                            } else {
                                                isBusy = true
                                                scope.launch {
                                                    delay(600)
                                                    deck = deck.toMutableList().also {
                                                        it[first] = it[first].copy(isFlipped = false)
                                                        it[actualIdx] = it[actualIdx].copy(isFlipped = false)
                                                    }
                                                    firstSelectedIdx = null
                                                    isBusy = false
                                                }
                                            }
                                        }
                                    }
                                    .testTag("memory_tile_$actualIdx"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (tile.isMatched) NexaTheme.colors.success else NexaTheme.colors.cardBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (revealed) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.label,
                                            tint = if (tile.isMatched) NexaTheme.colors.success else NexaTheme.colors.cyan,
                                            modifier = Modifier.size(if (columns == 4) 24.dp else 30.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = tile.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.QuestionMark,
                                            contentDescription = "بطاقة مخفية",
                                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = ::startNewGame,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("memory_restart_button")
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إعادة توزيع البطاقات", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// =========================================================================
// Game 1: Color Focus (Stroop test with Easy / Medium / Hard)
// =========================================================================

private data class StroopOption(val name: String, val color: Color)

@Composable
private fun ColorFocusGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    val palette = remember {
        listOf(
            StroopOption("أزرق", Color(0xFF0284C7)),
            StroopOption("أخضر", Color(0xFF10B981)),
            StroopOption("أحمر", Color(0xFFEF4444)),
            StroopOption("ذهبي", Color(0xFFF59E0B))
        )
    }

    var phase by remember { mutableStateOf(GamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var wordIndex by remember { mutableIntStateOf(0) }
    var inkIndex by remember { mutableIntStateOf(1) }
    var lastCorrect by remember { mutableStateOf<Boolean?>(null) }

    val duration = when (difficulty) {
        GameDifficulty.EASY -> 40
        GameDifficulty.MEDIUM -> 30
        GameDifficulty.HARD -> 22
    }

    val pointsPerHit = when (difficulty) {
        GameDifficulty.EASY -> 1
        GameDifficulty.MEDIUM -> 2
        GameDifficulty.HARD -> 3
    }

    fun nextRound() {
        val w = (0 until palette.size).random()
        var c = (0 until palette.size).random()
        if (c == w) c = (c + 1) % palette.size
        wordIndex = w
        inkIndex = c
    }

    fun startGame() {
        onClearReward()
        score = 0
        correctCount = 0
        wrongCount = 0
        timeLeft = duration
        lastCorrect = null
        isNewRecord = false
        nextRound()
        phase = GamePhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase == GamePhase.PLAYING) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            if (score > localBest) {
                isNewRecord = true
                localBest = score
            }
            onFinished(score)
            phase = GamePhase.RESULT
        }
    }

    when (phase) {
        GamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Speed,
            accentColor = CatScience,
            title = "سرعة الانتباه والألوان",
            instructions = "اختر الزر الذي يطابق «لون الحبر» الذي كُتبت به الكلمة — وتجاهل معنى الكلمة نفسه!",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: 40 ثانية • نقطة واحدة لكل إجابة صحيحة"
                GameDifficulty.MEDIUM -> "متوسط: 30 ثانية • نقطتان لكل إجابة صحيحة"
                GameDifficulty.HARD -> "صعب: 22 ثانية • 3 نقاط لكل إجابة صحيحة"
            },
            timerLabel = "المؤقت: $duration ثانية",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startGame,
            onBackToList = onBackToList,
            startTestTag = "stroop_start_button"
        )

        GamePhase.RESULT -> GameResultPanel(
            title = "انتهى تحدي الألوان!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$correctCount" to "إجابات صحيحة",
                "$wrongCount" to "أخطاء",
                "${duration}ث" to "مدة الجولة"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startGame,
            onBackToList = onBackToList
        )

        GamePhase.PLAYING -> Column(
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
                GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                GameHudChip("الأفضل: $localBest", modifier = Modifier.weight(1f))
            }

            LinearProgressIndicator(
                progress = { (timeLeft.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (timeLeft <= 8) NexaTheme.colors.danger else NexaTheme.colors.cyan
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, NexaTheme.colors.cardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ما لون الحبر؟",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = palette[wordIndex].name,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette[inkIndex].color
                        )
                        if (lastCorrect != null) {
                            TagPill(
                                text = if (lastCorrect == true) "صحيح +$pointsPerHit" else "خطأ!",
                                bgColor = if (lastCorrect == true) NexaTheme.colors.successContainer else NexaTheme.colors.dangerContainer,
                                textColor = if (lastCorrect == true) NexaTheme.colors.success else NexaTheme.colors.danger
                            )
                        }
                    }
                }
            }

            AdaptiveChunkedGrid(
                items = palette.mapIndexed { idx, opt -> idx to opt },
                columns = 2,
                horizontalSpacing = 12.dp,
                verticalSpacing = 12.dp
            ) { (idx, option) ->
                Button(
                    onClick = {
                        val correct = idx == inkIndex
                        lastCorrect = correct
                        if (correct) {
                            score += pointsPerHit
                            correctCount += 1
                        } else {
                            wrongCount += 1
                        }
                        nextRound()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = option.color,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("stroop_btn_$idx")
                ) {
                    Text(text = option.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// =========================================================================
// Game 2: Mental Math (aligned with shared intro, levels, result)
// =========================================================================

private data class MathProblem(
    val expression: String,
    val answer: Int,
    val options: List<Int>
)

private fun generateMathProblem(diff: GameDifficulty): MathProblem {
    val maxBase = when (diff) {
        GameDifficulty.EASY -> 12
        GameDifficulty.MEDIUM -> 18
        GameDifficulty.HARD -> 26
    }
    val opType = when (diff) {
        GameDifficulty.EASY -> (0..1).random()
        else -> (0..2).random()
    }
    val a: Int
    val b: Int
    val ans: Int
    val symbol: String
    when (opType) {
        0 -> {
            a = (3..maxBase * 2).random()
            b = (2..maxBase).random()
            ans = a + b
            symbol = "+"
        }
        1 -> {
            val x = (5..maxBase * 2).random()
            val y = (2..x).random()
            a = x
            b = y
            ans = x - y
            symbol = "−"
        }
        else -> {
            a = (2..if (diff == GameDifficulty.HARD) 12 else 9).random()
            b = (2..if (diff == GameDifficulty.HARD) 12 else 9).random()
            ans = a * b
            symbol = "×"
        }
    }

    val choices = mutableSetOf(ans)
    while (choices.size < 4) {
        val delta = listOf(-10, -5, -3, -2, -1, 1, 2, 3, 5, 10).random()
        val candidate = ans + delta
        if (candidate >= 0) choices.add(candidate)
    }
    return MathProblem("$a $symbol $b = ?", ans, choices.shuffled())
}

@Composable
private fun MentalMathGame(
    savedBestScore: Int,
    onFinished: (Int) -> Unit,
    onBackToList: () -> Unit,
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onClearReward: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(GamePhase.INTRO) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }
    var localBest by remember(savedBestScore) { mutableIntStateOf(savedBestScore) }
    var isNewRecord by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf(generateMathProblem(GameDifficulty.MEDIUM)) }
    var lastCorrect by remember { mutableStateOf<Boolean?>(null) }

    val duration = when (difficulty) {
        GameDifficulty.EASY -> 50
        GameDifficulty.MEDIUM -> 45
        GameDifficulty.HARD -> 40
    }

    fun startGame() {
        onClearReward()
        score = 0
        streak = 0
        correctCount = 0
        wrongCount = 0
        timeLeft = duration
        lastCorrect = null
        isNewRecord = false
        problem = generateMathProblem(difficulty)
        phase = GamePhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase == GamePhase.PLAYING) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
            }
            if (score > localBest) {
                isNewRecord = true
                localBest = score
            }
            onFinished(score)
            phase = GamePhase.RESULT
        }
    }

    when (phase) {
        GamePhase.INTRO -> GameStartIntroPanel(
            icon = Icons.Rounded.Calculate,
            accentColor = CatGeneral,
            title = "تحدي الحساب السريع",
            instructions = "حلّ أكبر عدد ممكن من المسائل الحسابية قبل نفاد الوقت. كل سلسلة من 3 إجابات صحيحة تمنحك نقاطاً مضاعفة!",
            levelSummary = when (difficulty) {
                GameDifficulty.EASY -> "سهل: جمع وطرح بأرقام بسيطة • 50 ثانية"
                GameDifficulty.MEDIUM -> "متوسط: جمع وطرح وضرب أساسي • 45 ثانية"
                GameDifficulty.HARD -> "صعب: أرقام أكبر وجدول ضرب حتى 12 • 40 ثانية"
            },
            timerLabel = "المؤقت: $duration ثانية",
            savedBestScore = localBest,
            selectedDifficulty = difficulty,
            onSelectDifficulty = { difficulty = it },
            onStart = ::startGame,
            onBackToList = onBackToList,
            startTestTag = "math_start_button"
        )

        GamePhase.RESULT -> GameResultPanel(
            title = "انتهى تحدي الحساب!",
            score = score,
            bestScore = localBest,
            isNewRecord = isNewRecord,
            difficulty = difficulty,
            stats = listOf(
                "$correctCount" to "إجابات صحيحة",
                "$wrongCount" to "أخطاء",
                "${duration}ث" to "مدة الجولة"
            ),
            rewardReceipt = rewardReceipt,
            onReplay = ::startGame,
            onBackToList = onBackToList
        )

        GamePhase.PLAYING -> Column(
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
                GameHudChip("الوقت: ${timeLeft}ث", modifier = Modifier.weight(1f))
                GameHudChip("النقاط: $score", modifier = Modifier.weight(1f))
                GameHudChip("الأفضل: $localBest", modifier = Modifier.weight(1f))
            }

            LinearProgressIndicator(
                progress = { (timeLeft.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (timeLeft <= 10) NexaTheme.colors.danger else NexaTheme.colors.cyan
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, NexaTheme.colors.cardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (streak >= 3) {
                            TagPill(
                                text = "سلسلة ×$streak 🔥",
                                bgColor = NexaTheme.colors.goldContainer,
                                textColor = NexaTheme.colors.onGoldContainer
                            )
                        }
                        Text(
                            text = problem.expression,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (lastCorrect != null) {
                            TagPill(
                                text = if (lastCorrect == true) "إجابة صحيحة!" else "جرّب التالية",
                                bgColor = if (lastCorrect == true) NexaTheme.colors.successContainer else NexaTheme.colors.dangerContainer,
                                textColor = if (lastCorrect == true) NexaTheme.colors.success else NexaTheme.colors.danger
                            )
                        }
                    }
                }
            }

            AdaptiveChunkedGrid(
                items = problem.options,
                columns = 2,
                horizontalSpacing = 12.dp,
                verticalSpacing = 12.dp
            ) { value ->
                Button(
                    onClick = {
                        val correct = value == problem.answer
                        lastCorrect = correct
                        if (correct) {
                            correctCount += 1
                            streak += 1
                            score += if (streak >= 3) 2 else 1
                        } else {
                            wrongCount += 1
                            streak = 0
                        }
                        problem = generateMathProblem(difficulty)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("math_opt_$value")
                ) {
                    Text(
                        text = value.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
