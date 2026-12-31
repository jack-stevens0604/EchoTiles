package com.sidhant.echotiles.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sidhant.echotiles.R
import com.sidhant.echotiles.model.GameStatus
import com.sidhant.echotiles.model.GameTile
import com.sidhant.echotiles.model.HitFeedback
import com.sidhant.echotiles.model.HitQuality
import com.sidhant.echotiles.model.SongItem
import com.sidhant.echotiles.service.AudioService
import com.sidhant.echotiles.service.Haptics
import com.sidhant.echotiles.service.StorageService
import com.sidhant.echotiles.ui.theme.ErrorRed
import com.sidhant.echotiles.ui.theme.FredokaFontFamily
import com.sidhant.echotiles.ui.theme.LocalEchoTheme
import com.sidhant.echotiles.ui.theme.StarGold
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

private const val TARGET_LINE_FACTOR = 0.80f
private const val TILE_HEIGHT_FACTOR = 0.20f
private const val DEFAULT_BEAT_GAP = 0.06f
private const val MAX_SCROLL_SPEED_NORMAL = 0.85f
private const val MAX_SCROLL_SPEED_FAST = 1.05f

private class GameEngineState(
    val song: SongItem,
    private val storage: StorageService,
    private val audioService: AudioService,
    private val haptics: Haptics,
    private val onPlaybackError: () -> Unit
) {
    val allowMistakes: Boolean = storage.getAllowMistakes()
    val fastSpeed: Boolean = storage.getFastSpeed()
    val rng = Random.Default

    val tiles = mutableListOf<GameTile>()
    val feedbacks = mutableListOf<HitFeedback>()
    val activePointerTiles = mutableMapOf<Long, Int>()
    private val lanePatternQueue = mutableListOf<Int>()
    private val gapPatternQueue = mutableListOf<Float>()

    var status by mutableStateOf(GameStatus.READY)
    var score by mutableIntStateOf(0)
    var combo by mutableIntStateOf(0)
    var maxCombo by mutableIntStateOf(0)
    var failedLane by mutableIntStateOf(-1)
    var songProgress by mutableFloatStateOf(0f)
    var frameTick by mutableLongStateOf(0L)
    var bestScoreCached by mutableIntStateOf(storage.getHighScore(song.id))

    private var nextTileIndex = 0
    private var lastLane = -1
    private var totalNotes = song.notesCount
    private var lastWasDouble = false
    private var baseScrollSpeed = (song.bpm / 120.0).toFloat() * 0.50f
    private var audioDurationMs = 0
    private var songAudioFinished = false
    private var lastPositionPollMs = 0L

    var boardWidthPx = 400f
    var boardHeightPx = 800f
    var headerIgnoreHeightPx = 150f

    init {
        initLevel()
    }

    fun initLevel() {
        audioService.stopSong()
        status = GameStatus.READY
        score = 0
        combo = 0
        maxCombo = 0
        nextTileIndex = 0
        lastLane = -1
        failedLane = -1
        songAudioFinished = false
        lastWasDouble = false
        totalNotes = song.notesCount
        if (audioDurationMs > 0) {
            val calcNotes = ((audioDurationMs / 1000.0) * ((song.bpm / 120.0) * 2.3)).roundToInt()
            if (calcNotes > totalNotes) totalNotes = calcNotes
        }
        tiles.clear()
        feedbacks.clear()
        activePointerTiles.clear()
        lanePatternQueue.clear()
        gapPatternQueue.clear()
        baseScrollSpeed = (song.bpm / 120.0).toFloat() * 0.50f
        songProgress = 0f
        bestScoreCached = storage.getHighScore(song.id)

        spawnTile(initialY = TARGET_LINE_FACTOR)
        repeat(4) { spawnTile() }
        frameTick++
    }

    private fun generateNextLane(): Int {
        if (lanePatternQueue.isEmpty()) fillLanePatterns()
        var lane = lanePatternQueue.removeAt(0)
        if (lane == lastLane) {
            lane = (lastLane + 1 + rng.nextInt(3)) % 4
        }
        lastLane = lane
        return lane
    }

    private fun fillLanePatterns() {
        when (rng.nextInt(6)) {
            0 -> {
                val s = rng.nextInt(4)
                lanePatternQueue.addAll(listOf(s, (s + 1) % 4, (s + 2) % 4, (s + 3) % 4))
                gapPatternQueue.addAll(listOf(0.05f, 0.05f, 0.05f, 0.07f))
            }
            1 -> {
                val s = rng.nextInt(4)
                lanePatternQueue.addAll(listOf(s, (s + 3) % 4, (s + 2) % 4, (s + 1) % 4))
                gapPatternQueue.addAll(listOf(0.05f, 0.05f, 0.05f, 0.07f))
            }
            2 -> {
                val a = rng.nextInt(4)
                val b = (a + 1 + rng.nextInt(3)) % 4
                lanePatternQueue.addAll(listOf(a, b, a, b))
                gapPatternQueue.addAll(listOf(0.06f, 0.06f, 0.06f, 0.08f))
            }
            3 -> {
                val a = rng.nextInt(4)
                lanePatternQueue.addAll(listOf(a, (a + 2) % 4, (a + 1) % 4, (a + 3) % 4))
                gapPatternQueue.addAll(listOf(0.05f, 0.06f, 0.05f, 0.07f))
            }
            4 -> {
                val a = rng.nextInt(4)
                val b = (a + 1 + rng.nextInt(3)) % 4
                val c = (b + 1 + rng.nextInt(3)) % 4
                lanePatternQueue.addAll(listOf(a, b, c, b))
                gapPatternQueue.addAll(listOf(0.06f, 0.06f, 0.06f, 0.07f))
            }
            else -> {
                var current = if (lastLane == -1) rng.nextInt(4) else lastLane
                repeat(4) {
                    current = (current + 1 + rng.nextInt(3)) % 4
                    lanePatternQueue.add(current)
                    gapPatternQueue.add(0.06f)
                }
            }
        }
    }

    private fun spawnTile(initialY: Float? = null) {
        val hasAudio = song.audioSource.isNotEmpty()
        if (if (hasAudio) songAudioFinished else nextTileIndex >= totalNotes) return

        val lane = generateNextLane()
        val gap = if (gapPatternQueue.isNotEmpty()) gapPatternQueue.removeAt(0) else DEFAULT_BEAT_GAP

        val allowLong = nextTileIndex >= 10 && songProgress < 0.85f
        val isLong = initialY == null && allowLong && rng.nextDouble() < 0.14
        val length = if (isLong) 3.0f else 1.0f

        val yPos = if (initialY != null) {
            initialY
        } else if (tiles.isNotEmpty()) {
            val highestTop = tiles.minOf { it.y - (TILE_HEIGHT_FACTOR * it.length) }
            highestTop - gap
        } else {
            TARGET_LINE_FACTOR
        }

        tiles.add(
            GameTile(
                id = nextTileIndex,
                lane = lane,
                y = yPos,
                length = length,
                isLong = isLong,
                noteIndex = nextTileIndex
            )
        )
        nextTileIndex++

        val allowDouble = initialY == null &&
            nextTileIndex >= 8 &&
            !lastWasDouble &&
            rng.nextDouble() < 0.50

        if (allowDouble) {
            val candidates = (0..3).filter { abs(it - lane) >= 2 }
            val secondLane = candidates[rng.nextInt(candidates.size)]
            tiles.add(
                GameTile(
                    id = nextTileIndex,
                    lane = secondLane,
                    y = yPos,
                    length = length,
                    isLong = isLong,
                    noteIndex = nextTileIndex
                )
            )
            nextTileIndex++
            lastWasDouble = true
            lastLane = secondLane
        } else {
            lastWasDouble = false
        }
    }

    fun step(dtSeconds: Float) {
        if (status != GameStatus.PLAYING) return
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        if (dt <= 0f) return

        val nowMs = System.currentTimeMillis()
        if (song.audioSource.isNotEmpty() && nowMs - lastPositionPollMs >= 50L) {
            lastPositionPollMs = nowMs
            val dur = audioService.getDurationMs()
            if (dur > 0) {
                audioDurationMs = dur
                val pos = audioService.getCurrentPositionMs()
                val prog = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                songProgress = prog
                if (prog >= 1f) songAudioFinished = true
            }
        }

        val startMultiplier = if (fastSpeed) 1.5f else 1.0f
        val maxScrollSpeed = if (fastSpeed) MAX_SCROLL_SPEED_FAST else MAX_SCROLL_SPEED_NORMAL
        val uncappedSpeed = baseScrollSpeed * (startMultiplier + songProgress.toDouble().pow(2.5).toFloat() * 1.50f)
        val currentSpeed = uncappedSpeed.coerceAtMost(maxScrollSpeed)

        for (tile in tiles) {
            tile.y += currentSpeed * dt
            if (tile.isHolding && tile.isLong) {
                val tileHeight = TILE_HEIGHT_FACTOR * tile.length
                val prevStep = floor(tile.holdProgress * 10f).toInt()
                tile.holdProgress = (tile.holdProgress + (currentSpeed * dt) / tileHeight).coerceIn(0f, 1f)
                score += (dt * 220f).toInt()

                val currStep = floor(tile.holdProgress * 10f).toInt()
                if (currStep > prevStep) {
                    combo++
                    if (combo > maxCombo) maxCombo = combo
                    haptics.light()
                }

                if (tile.holdProgress >= 1.0f) {
                    tile.isHolding = false
                    tile.isHit = true
                    score += 150
                    combo += 2
                    if (combo > maxCombo) maxCombo = combo
                    haptics.medium()
                    feedbacks.add(
                        HitFeedback(
                            quality = HitQuality.PERFECT,
                            x = (tile.lane + 0.5f) * (boardWidthPx / 4f),
                            y = boardHeightPx * TARGET_LINE_FACTOR,
                            timestampMs = nowMs
                        )
                    )
                }
            }
        }

        val highestTop = if (tiles.isEmpty()) 1.0f else tiles.minOf { it.y - (TILE_HEIGHT_FACTOR * it.length) }
        val hasAudio = song.audioSource.isNotEmpty()
        val canSpawn = if (hasAudio) !songAudioFinished else nextTileIndex < totalNotes
        if (highestTop > -0.30f && canSpawn) {
            spawnTile()
        }

        for (tile in tiles) {
            if (!tile.isHit && !tile.isHolding && !tile.isMissed && tile.y > 1.02f) {
                tile.isMissed = true
                triggerMistake(tile.lane, null)
                if (!allowMistakes) {
                    frameTick++
                    return
                }
            }
        }

        tiles.removeAll { (it.isHit || it.isMissed) && !it.isHolding && it.y > 1.30f }
        feedbacks.removeAll { nowMs - it.timestampMs > 700L }

        if (audioDurationMs <= 0 && totalNotes > 0) {
            songProgress = (nextTileIndex.toFloat() / totalNotes.toFloat()).coerceIn(0f, 1f)
        }

        val isComplete = if (hasAudio) songAudioFinished else nextTileIndex >= totalNotes
        if (isComplete && tiles.all { it.isHit || it.isMissed }) {
            triggerVictory()
        }

        frameTick++
    }

    private fun startGame() {
        if (song.audioSource.isBlank()) {
            onPlaybackError()
            return
        }
        status = GameStatus.PLAYING
        audioService.playSong(
            audioSource = song.audioSource,
            onDurationReady = { durMs ->
                audioDurationMs = durMs
                val calcNotes = ((durMs / 1000.0) * ((song.bpm / 120.0) * 2.3)).roundToInt()
                if (calcNotes > totalNotes) totalNotes = calcNotes
            },
            onComplete = {
                songAudioFinished = true
                songProgress = 1.0f
            },
            onError = {
                onPlaybackError()
            }
        )
    }

    fun pauseGame() {
        if (status != GameStatus.PLAYING && status != GameStatus.READY) return
        status = GameStatus.PAUSED
        audioService.pauseSong()
        frameTick++
    }

    fun resumeGame() {
        if (status != GameStatus.PAUSED) return
        status = GameStatus.PLAYING
        audioService.resumeSong()
        frameTick++
    }

    private fun triggerMistake(lane: Int, mistapOffset: Offset?) {
        if (!allowMistakes) {
            triggerGameOver(lane, mistapOffset)
            return
        }
        combo = 0
        haptics.heavy()
        if (mistapOffset != null) {
            feedbacks.add(
                HitFeedback(
                    quality = HitQuality.MISS,
                    x = mistapOffset.x,
                    y = mistapOffset.y,
                    timestampMs = System.currentTimeMillis()
                )
            )
        }
        frameTick++
    }

    private fun triggerGameOver(lane: Int, mistapOffset: Offset?) {
        status = GameStatus.GAME_OVER
        failedLane = lane
        audioService.stopSong()
        haptics.heavy()
        if (mistapOffset != null) {
            feedbacks.add(
                HitFeedback(
                    quality = HitQuality.MISS,
                    x = mistapOffset.x,
                    y = mistapOffset.y,
                    timestampMs = System.currentTimeMillis()
                )
            )
        }
        storage.setHighScore(song.id, score)
        storage.setBestCombo(maxCombo)
        bestScoreCached = storage.getHighScore(song.id)
        frameTick++
    }

    private fun triggerVictory() {
        status = GameStatus.VICTORY
        audioService.stopSong()
        haptics.medium()
        val stars = calculateStars()
        storage.setHighScore(song.id, score)
        storage.setStars(song.id, stars)
        storage.setBestCombo(maxCombo)
        bestScoreCached = storage.getHighScore(song.id)
        frameTick++
    }

    fun calculateStars(): Int = when {
        songProgress >= 0.95f -> 3
        songProgress >= 0.65f -> 2
        songProgress >= 0.35f -> 1
        else -> 0
    }

    fun onPointerDown(pointerId: Long, position: Offset) {
        if (status == GameStatus.GAME_OVER || status == GameStatus.VICTORY || status == GameStatus.PAUSED) {
            return
        }
        if (position.y < headerIgnoreHeightPx) return
        if (boardWidthPx <= 0f || boardHeightPx <= 0f) return

        val laneWidth = boardWidthPx / 4f
        val tapLane = floor(position.x / laneWidth).toInt().coerceIn(0, 3)
        val tapYFraction = position.y / boardHeightPx

        val unhitTiles = tiles.filter { !it.isHit && !it.isHolding && !it.isMissed }
        val laneCandidates = unhitTiles
            .filter { it.lane == tapLane }
            .sortedByDescending { it.y }

        var hitTile: GameTile? = null
        for (t in laneCandidates) {
            val tileTop = t.y - (TILE_HEIGHT_FACTOR * t.length)
            val isDirectTap = tapYFraction >= (tileTop - 0.04f) && tapYFraction <= (t.y + 0.04f)
            val isTargetLineHit = (t.y >= TARGET_LINE_FACTOR - 0.09f && tileTop <= TARGET_LINE_FACTOR + 0.09f) &&
                abs(tapYFraction - TARGET_LINE_FACTOR) <= 0.09f
            if (isDirectTap || isTargetLineHit) {
                hitTile = t
                break
            }
        }

        if (hitTile == null) {
            triggerMistake(tapLane, position)
            return
        }

        val hasLowerMissed = unhitTiles.any {
            it.id < hitTile.id && (it.y - (TILE_HEIGHT_FACTOR * it.length)) > 1.0f
        }
        if (!allowMistakes && hasLowerMissed) {
            triggerGameOver(tapLane, position)
            return
        }

        if (status == GameStatus.READY) {
            if (hitTile.id != 0) {
                triggerMistake(tapLane, position)
                return
            }
            startGame()
        }

        haptics.light()

        val tileTop = hitTile.y - (TILE_HEIGHT_FACTOR * hitTile.length)
        val dist = if (TARGET_LINE_FACTOR in tileTop..hitTile.y) {
            0f
        } else {
            min(abs(hitTile.y - TARGET_LINE_FACTOR), abs(tileTop - TARGET_LINE_FACTOR))
        }

        val quality: HitQuality
        val addScore: Int
        when {
            dist < 0.025f -> {
                quality = HitQuality.PERFECT
                addScore = 100
            }
            dist < 0.06f -> {
                quality = HitQuality.GREAT
                addScore = 80
            }
            else -> {
                quality = HitQuality.GOOD
                addScore = 50
            }
        }

        combo++
        if (combo > maxCombo) maxCombo = combo
        score += addScore + (combo * 2)

        if (hitTile.isLong) {
            hitTile.isHolding = true
            hitTile.holdProgress = 0f
            activePointerTiles[pointerId] = hitTile.id
        } else {
            hitTile.isHit = true
        }

        feedbacks.add(
            HitFeedback(
                quality = quality,
                x = position.x,
                y = position.y,
                timestampMs = System.currentTimeMillis()
            )
        )
        frameTick++
    }

    fun onPointerMove(pointerId: Long, position: Offset) {
        val tileId = activePointerTiles[pointerId] ?: return
        val tile = tiles.firstOrNull { it.id == tileId } ?: return
        if (tile.isHolding && boardWidthPx > 0f) {
            val laneWidth = boardWidthPx / 4f
            val currentLane = floor(position.x / laneWidth).toInt().coerceIn(0, 3)
            if (currentLane != tile.lane) {
                tile.isHolding = false
                tile.isHit = true
                activePointerTiles.remove(pointerId)
                frameTick++
            }
        }
    }

    fun onPointerUp(pointerId: Long) {
        val tileId = activePointerTiles.remove(pointerId) ?: return
        val tile = tiles.firstOrNull { it.id == tileId } ?: return
        if (tile.isHolding) {
            tile.isHolding = false
            tile.isHit = true
            if (tile.holdProgress >= 0.85f) {
                score += 100
                haptics.medium()
            }
            frameTick++
        }
    }

    fun onPointerCancel(pointerId: Long) {
        val tileId = activePointerTiles.remove(pointerId) ?: return
        val tile = tiles.firstOrNull { it.id == tileId } ?: return
        if (tile.isHolding) {
            tile.isHolding = false
            tile.isHit = true
            frameTick++
        }
    }
}

@Composable
fun GameScreen(
    song: SongItem,
    storage: StorageService,
    audioService: AudioService,
    haptics: Haptics,
    onExit: () -> Unit
) {
    val theme = LocalEchoTheme.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val unplayableMessage = stringResource(R.string.error_audio_unplayable)
    val engine = remember(song.id) {
        GameEngineState(
            song = song,
            storage = storage,
            audioService = audioService,
            haptics = haptics,
            onPlaybackError = {
                audioService.stopSong()
                Toast.makeText(context, unplayableMessage, Toast.LENGTH_SHORT).show()
                onExit()
            }
        )
    }

    val startLabel = stringResource(R.string.start)
    val perfectLabel = stringResource(R.string.quality_perfect)
    val greatLabel = stringResource(R.string.quality_great)
    val goodLabel = stringResource(R.string.quality_good)
    val missLabel = stringResource(R.string.quality_miss)

    val fredokaTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.fredoka) ?: Typeface.DEFAULT_BOLD
    }

    val startTextPaint = remember(fredokaTypeface, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = with(density) { 16.sp.toPx() }
            typeface = Typeface.create(fredokaTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.09f
        }
    }

    val feedbackTextPaint = remember(fredokaTypeface, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = with(density) { 20.sp.toPx() }
            typeface = Typeface.create(fredokaTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.06f
        }
    }

    val headerIgnorePx = with(density) { 105.dp.toPx() }

    LaunchedEffect(headerIgnorePx) {
        engine.headerIgnoreHeightPx = headerIgnorePx
    }

    // Intercept system back button cleanly
    BackHandler {
        if (engine.status == GameStatus.PLAYING) {
            engine.pauseGame()
        } else {
            audioService.stopSong()
            onExit()
        }
    }

    // Stop music when leaving screen, pause when app backgrounds
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && engine.status == GameStatus.PLAYING) {
                engine.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioService.stopSong()
        }
    }

    // High-FPS frame loop while playing
    LaunchedEffect(engine.status) {
        if (engine.status == GameStatus.PLAYING) {
            var lastNanos = 0L
            while (engine.status == GameStatus.PLAYING) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = (frameNanos - lastNanos) / 1_000_000_000f
                        engine.step(dt)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("game_screen")
    ) {
        // Full-bleed interactive 4-lane game canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size: IntSize ->
                    engine.boardWidthPx = size.width.toFloat()
                    engine.boardHeightPx = size.height.toFloat()
                }
                .pointerInput(engine) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Press -> {
                                    event.changes.forEach { change ->
                                        if (change.pressed && !change.previousPressed) {
                                            engine.onPointerDown(change.id.value, change.position)
                                            change.consume()
                                        }
                                    }
                                }
                                PointerEventType.Move -> {
                                    event.changes.forEach { change ->
                                        if (change.pressed) {
                                            engine.onPointerMove(change.id.value, change.position)
                                        }
                                    }
                                }
                                PointerEventType.Release -> {
                                    event.changes.forEach { change ->
                                        if (!change.pressed && change.previousPressed) {
                                            engine.onPointerUp(change.id.value)
                                        }
                                    }
                                }
                                else -> {
                                    event.changes.forEach { change ->
                                        if (!change.pressed && change.previousPressed) {
                                            engine.onPointerCancel(change.id.value)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            // Read frameTick so Compose invalidates this Canvas every frame.
            @Suppress("UNUSED_EXPRESSION")
            engine.frameTick

            val laneWidth = size.width / 4f
            val dividerColor = theme.border.copy(alpha = 0.35f)
            val dividerWidth = 1.5.dp.toPx()

            for (i in 1 until 4) {
                val x = i * laneWidth
                drawLine(
                    color = dividerColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = dividerWidth
                )
            }

            // Target judgment line
            val targetLineY = size.height * TARGET_LINE_FACTOR
            drawLine(
                color = theme.playBg.copy(alpha = 0.55f),
                start = Offset(0f, targetLineY),
                end = Offset(size.width, targetLineY),
                strokeWidth = 2.5.dp.toPx()
            )

            // Failed lane red highlight
            if (engine.failedLane >= 0) {
                drawRect(
                    color = ErrorRed.copy(alpha = 0.35f),
                    topLeft = Offset(engine.failedLane * laneWidth, 0f),
                    size = Size(laneWidth, size.height)
                )
            }

            val tilePad = 2.dp.toPx()
            val tileBorderWidth = 2.dp.toPx()
            val nowMs = System.currentTimeMillis()

            for (tile in engine.tiles) {
                if (tile.isHit && !tile.isHolding) continue

                val tileX = tile.lane * laneWidth
                val tileHeight = size.height * TILE_HEIGHT_FACTOR * tile.length
                val tileY = (tile.y * size.height) - tileHeight
                val topLeft = Offset(tileX + tilePad, tileY)
                val rectSize = Size((laneWidth - tilePad * 2f).coerceAtLeast(1f), tileHeight)

                if (tile.isLong) {
                    drawRect(
                        color = theme.tileTailColor.copy(alpha = 0.70f),
                        topLeft = topLeft,
                        size = rectSize
                    )

                    if (tile.isHolding) {
                        val progressHeight = tileHeight * tile.holdProgress
                        val contactY = tileY + tileHeight - progressHeight
                        drawRect(
                            color = theme.tileHitColor.copy(alpha = 0.85f),
                            topLeft = Offset(tileX + tilePad, contactY),
                            size = Size(rectSize.width, progressHeight)
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(tileX + 3.dp.toPx(), contactY),
                            end = Offset(tileX + laneWidth - 3.dp.toPx(), contactY),
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    drawRect(
                        color = if (tile.isHolding) theme.tileHitColor else theme.tileBorder,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = tileBorderWidth)
                    )

                    val centerX = tileX + laneWidth / 2f
                    val circleRadius = min(16.dp.toPx(), (laneWidth - 14.dp.toPx()) / 2f)
                    val circleCenter = Offset(centerX, tileY + tileHeight - circleRadius - 8.dp.toPx())
                    val lineTop = tileY + 8.dp.toPx()
                    val lineBottom = circleCenter.y - circleRadius

                    if (lineBottom > lineTop) {
                        val stemColor = Color.White.copy(alpha = if (tile.isHolding) 0.95f else 0.75f)
                        drawLine(
                            color = stemColor,
                            start = Offset(centerX, lineTop),
                            end = Offset(centerX, lineBottom),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = stemColor,
                            radius = 3.5.dp.toPx(),
                            center = Offset(centerX, lineTop)
                        )
                    }

                    drawCircle(
                        color = if (tile.isHolding) theme.tileHitColor else Color.White.copy(alpha = 0.95f),
                        radius = circleRadius,
                        center = circleCenter
                    )
                    drawCircle(
                        color = if (tile.isHolding) Color.White else theme.tileBorder,
                        radius = circleRadius,
                        center = circleCenter,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawCircle(
                        color = if (tile.isHolding) Color.White else theme.tileColor,
                        radius = circleRadius * 0.45f,
                        center = circleCenter
                    )
                } else {
                    drawRect(
                        color = theme.tileColor,
                        topLeft = topLeft,
                        size = rectSize
                    )
                    drawRect(
                        color = theme.tileBorder,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = tileBorderWidth)
                    )
                }

                if (engine.status == GameStatus.READY && tile.id == 0) {
                    val textBaseline = tileY + tileHeight / 2f - (startTextPaint.descent() + startTextPaint.ascent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(
                        startLabel,
                        tileX + laneWidth / 2f,
                        textBaseline,
                        startTextPaint
                    )
                }
            }

            // Floating hit quality feedback labels
            val floatDist = 36.dp.toPx()
            for (fb in engine.feedbacks) {
                val elapsed = (nowMs - fb.timestampMs).coerceAtLeast(0L)
                val progress = (elapsed / 700f).coerceIn(0f, 1f)
                val alpha = (1f - progress).coerceIn(0f, 1f)
                val baseColor = when (fb.quality) {
                    HitQuality.PERFECT -> StarGold
                    HitQuality.GREAT -> theme.playBg
                    HitQuality.GOOD -> theme.songsBg
                    HitQuality.MISS -> ErrorRed
                }
                val label = when (fb.quality) {
                    HitQuality.PERFECT -> perfectLabel
                    HitQuality.GREAT -> greatLabel
                    HitQuality.GOOD -> goodLabel
                    HitQuality.MISS -> missLabel
                }
                feedbackTextPaint.color = baseColor.copy(alpha = alpha).toArgb()
                val textY = fb.y - (progress * floatDist) - (feedbackTextPaint.descent() + feedbackTextPaint.ascent()) / 2f
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    fb.x,
                    textY,
                    feedbackTextPaint
                )
            }
        }

        // Translucent top HUD header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(theme.surface.copy(alpha = 0.88f))
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptics.select()
                            audioService.stopSong()
                            onExit()
                        },
                        modifier = Modifier.testTag("game_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = theme.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = engine.score.toString(),
                            style = TextStyle(
                                fontFamily = FredokaFontFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = theme.textPrimary
                            ),
                            modifier = Modifier.testTag("game_score_text")
                        )
                        if (engine.combo > 1) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.playBg)
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.combo_label, engine.combo),
                                    style = TextStyle(
                                        fontFamily = FredokaFontFamily,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.0.sp
                                    )
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.select()
                            when (engine.status) {
                                GameStatus.PLAYING, GameStatus.READY -> engine.pauseGame()
                                GameStatus.PAUSED -> engine.resumeGame()
                                else -> Unit
                            }
                        },
                        modifier = Modifier.testTag("game_pause_button")
                    ) {
                        Icon(
                            imageVector = if (engine.status == GameStatus.PAUSED) {
                                Icons.Rounded.PlayArrow
                            } else {
                                Icons.Rounded.Pause
                            },
                            contentDescription = stringResource(
                                if (engine.status == GameStatus.PAUSED) R.string.cd_resume else R.string.cd_pause
                            ),
                            tint = theme.textPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { engine.songProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = theme.playBg,
                    trackColor = theme.surfaceVariant.copy(alpha = 0.6f),
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.8.dp)
                    .background(theme.border.copy(alpha = 0.4f))
            )
        }

        // Pause Overlay
        if (engine.status == GameStatus.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = theme.dialogBg,
                    shadowElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.paused),
                            style = TextStyle(
                                fontFamily = FredokaFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                color = theme.textPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                haptics.select()
                                engine.resumeGame()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("resume_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.playBg,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.resume),
                                style = TextStyle(
                                    fontFamily = FredokaFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                haptics.select()
                                audioService.stopSong()
                                onExit()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_home_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, theme.border)
                        ) {
                            Text(
                                text = stringResource(R.string.home),
                                style = TextStyle(
                                    fontFamily = FredokaFontFamily,
                                    color = theme.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Game Over / Victory Overlay
        if (engine.status == GameStatus.GAME_OVER || engine.status == GameStatus.VICTORY) {
            val isWin = engine.status == GameStatus.VICTORY
            val stars = engine.calculateStars()
            val accent = if (isWin) theme.playBg else ErrorRed

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 28.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = theme.dialogBg,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(
                                if (isWin) R.string.song_completed else R.string.out_of_rhythm
                            ),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = FredokaFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.0.sp,
                                color = accent
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 3) {
                                val active = i < stars
                                Icon(
                                    imageVector = if (active) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                    contentDescription = stringResource(
                                        if (active) R.string.cd_star_filled else R.string.cd_star_empty
                                    ),
                                    tint = if (active) StarGold else theme.border,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceVariant
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.score),
                                        style = TextStyle(
                                            fontFamily = FredokaFontFamily,
                                            color = theme.textMuted,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = engine.score.toString(),
                                        style = TextStyle(
                                            fontFamily = FredokaFontFamily,
                                            color = theme.textPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.best_score),
                                        style = TextStyle(
                                            fontFamily = FredokaFontFamily,
                                            color = theme.textMuted,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = engine.bestScoreCached.toString(),
                                        style = TextStyle(
                                            fontFamily = FredokaFontFamily,
                                            color = theme.textPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = {
                                haptics.select()
                                engine.initLevel()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("retry_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (isWin) R.string.play_again else R.string.try_again
                                ),
                                style = TextStyle(
                                    fontFamily = FredokaFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                haptics.select()
                                audioService.stopSong()
                                onExit()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("end_home_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, theme.border)
                        ) {
                            Text(
                                text = stringResource(R.string.home),
                                style = TextStyle(
                                    fontFamily = FredokaFontFamily,
                                    color = theme.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
