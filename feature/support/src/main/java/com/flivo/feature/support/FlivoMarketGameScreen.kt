package com.flivo.feature.support

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private data class ProduceType(
    val emoji: String,
    val name: String,
    val points: Int,
    val isPowerUp: Boolean = false
)

private data class FallingProduce(
    val id: String = UUID.randomUUID().toString(),
    val type: ProduceType,
    var x: Float,
    var y: Float,
    val speed: Float,
    var rotation: Float,
    val rotationSpeed: Float
)

private data class FloatingTextItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val color: Color,
    val x: Float,
    var y: Float,
    var alpha: Float = 1f
)

private val ProduceCatalog = listOf(
    ProduceType("🍎", "Manzana", 10),
    ProduceType("🍌", "Plátano", 10),
    ProduceType("🍊", "Naranja", 10),
    ProduceType("🍓", "Fresa", 15),
    ProduceType("🍇", "Uvas", 15),
    ProduceType("🍉", "Sandía", 20),
    ProduceType("🥕", "Zanahoria", 10),
    ProduceType("🥦", "Brócoli", 15),
    ProduceType("🍅", "Tomate", 10),
    ProduceType("🌽", "Choclo", 15),
    ProduceType("🥑", "Palta", 20),
    ProduceType("🍍", "Piña", 25)
)

private val PowerUpProduce = ProduceType("⭐", "Súper Carrito", 30, isPowerUp = true)

@Composable
fun FlivoMarketGameDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("flivo_game", Context.MODE_PRIVATE) }

    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(prefs.getInt("FlivoMarketHighScore", 0)) }
    var lives by remember { mutableIntStateOf(3) }
    var currentLevel by remember { mutableIntStateOf(1) }
    var caughtCount by remember { mutableIntStateOf(0) }

    var isPlaying by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var showBanner by remember { mutableStateOf(true) }
    var bannerTitle by remember { mutableStateOf("¡Lluvia en la Bodega! 🛒") }
    var bannerSubtitle by remember {
        mutableStateOf("Arrastra el carrito para recolectar frutas y verduras.\nSi dejas caer 3, pierdes.\n\nToca para comenzar")
    }

    var cartX by remember { mutableFloatStateOf(0f) }
    var isCartExpanded by remember { mutableStateOf(false) }
    var powerUpRemaining by remember { mutableFloatStateOf(0f) }
    val cartWidthDp = if (isCartExpanded) 160.dp else 104.dp
    val cartHeightDp = 54.dp

    val fallingItems = remember { mutableStateListOf<FallingProduce>() }
    val floatingTexts = remember { mutableStateListOf<FloatingTextItem>() }

    var areaWidthPx by remember { mutableFloatStateOf(0f) }
    var areaHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    fun levelTarget(lvl: Int): Int = when (lvl) {
        1 -> 10
        2 -> 22
        3 -> 36
        4 -> 52
        else -> 52 + (lvl - 4) * 20
    }

    fun startNewGame() {
        score = 0
        lives = 3
        currentLevel = 1
        caughtCount = 0
        isCartExpanded = false
        powerUpRemaining = 0f
        fallingItems.clear()
        floatingTexts.clear()
        if (areaWidthPx > 0f) cartX = areaWidthPx / 2f
        isGameOver = false
        showBanner = false
        isPlaying = true
    }

    LaunchedEffect(isPlaying, areaWidthPx, areaHeightPx) {
        if (!isPlaying || areaWidthPx <= 0f || areaHeightPx <= 0f) return@LaunchedEffect
        var timeSinceSpawn = 0f
        val cartYPx = areaHeightPx - with(density) { 80.dp.toPx() }
        val itemHalfPx = with(density) { 22.dp.toPx() }

        while (isPlaying) {
            delay(16L)
            val dt = 0.016f
            timeSinceSpawn += dt

            if (powerUpRemaining > 0f) {
                powerUpRemaining = (powerUpRemaining - dt).coerceAtLeast(0f)
                if (powerUpRemaining == 0f) isCartExpanded = false
            }

            val spawnInterval = maxOf(0.38f, 1.08f - (currentLevel - 1) * 0.14f)
            if (timeSinceSpawn >= spawnInterval) {
                timeSinceSpawn = 0f
                val isStar = Random.nextFloat() < 0.08f
                val type = if (isStar) PowerUpProduce else ProduceCatalog.random()
                val mult = 1f + (currentLevel - 1) * 0.22f
                val speed = Random.nextFloat() * (250f * mult - 175f * mult) + 175f * mult
                val x = Random.nextFloat() * (areaWidthPx - itemHalfPx * 4) + itemHalfPx * 2
                fallingItems.add(
                    FallingProduce(
                        type = type,
                        x = x,
                        y = -itemHalfPx,
                        speed = speed,
                        rotation = 0f,
                        rotationSpeed = Random.nextFloat() * 120f - 60f
                    )
                )
            }

            val cartHalfW = with(density) { (if (isCartExpanded) 80.dp else 52.dp).toPx() }
            val cartHalfH = with(density) { 27.dp.toPx() }
            val toRemove = mutableListOf<FallingProduce>()

            for (i in fallingItems.indices) {
                val item = fallingItems[i]
                item.y += item.speed * dt
                item.rotation += item.rotationSpeed * dt

                val hitX = abs(item.x - cartX) <= cartHalfW + itemHalfPx * 0.6f
                val hitY = abs(item.y - cartYPx) <= cartHalfH + itemHalfPx * 0.6f

                if (hitX && hitY) {
                    toRemove.add(item)
                    score += item.type.points
                    caughtCount += 1
                    if (score > highScore) {
                        highScore = score
                        prefs.edit().putInt("FlivoMarketHighScore", highScore).apply()
                    }
                    if (item.type.isPowerUp) {
                        isCartExpanded = true
                        powerUpRemaining = 6f
                        floatingTexts.add(FloatingTextItem(text = "¡Súper Carrito!", color = Color.Cyan, x = item.x, y = cartYPx - 40f))
                    } else {
                        floatingTexts.add(FloatingTextItem(text = "+${item.type.points}", color = FiColors.FiGold, x = item.x, y = cartYPx - 36f))
                    }

                    if (caughtCount >= levelTarget(currentLevel)) {
                        currentLevel += 1
                        floatingTexts.add(FloatingTextItem(text = "¡Nivel $currentLevel!", color = FiColors.FiTealSoft, x = areaWidthPx / 2f, y = areaHeightPx * 0.35f))
                    }
                } else if (item.y > areaHeightPx + itemHalfPx) {
                    toRemove.add(item)
                    if (!item.type.isPowerUp) {
                        lives -= 1
                        floatingTexts.add(FloatingTextItem(text = "-1 Vida", color = FiColors.FiDanger, x = item.x.coerceIn(80f, areaWidthPx - 80f), y = areaHeightPx - 80f))
                        if (lives <= 0) {
                            isPlaying = false
                            isGameOver = true
                            bannerTitle = "¡Juego Terminado!"
                            bannerSubtitle = "Puntaje final: $score\nRécord: $highScore\n\nToca para volver a jugar"
                            showBanner = true
                        }
                    }
                }
            }
            fallingItems.removeAll(toRemove)

            val deadTexts = mutableListOf<FloatingTextItem>()
            for (ft in floatingTexts) {
                ft.y -= 50f * dt
                ft.alpha -= 1.2f * dt
                if (ft.alpha <= 0f) deadTexts.add(ft)
            }
            floatingTexts.removeAll(deadTexts)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0F1729), Color(0xFF17293D), Color(0xFF121C2E))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // HUD Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Flivo Market · Nivel $currentLevel",
                        style = poppins(14.sp, FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Puntos: $score  ·  Récord: $highScore",
                        style = poppins(12.sp),
                        color = FiColors.FiGold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = if (idx < lives) FiColors.FiDanger else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (isPlaying) {
                                val halfW = with(density) { (cartWidthDp / 2).toPx() }
                                cartX = (cartX + dragAmount.x).coerceIn(halfW, (areaWidthPx - halfW).coerceAtLeast(halfW))
                            }
                        }
                    }
                    .pointerInput(showBanner) {
                        detectTapGestures {
                            if (showBanner) startNewGame()
                        }
                    }
            ) {
                areaWidthPx = constraints.maxWidth.toFloat()
                areaHeightPx = constraints.maxHeight.toFloat()
                if (cartX == 0f && areaWidthPx > 0f) {
                    cartX = areaWidthPx / 2f
                }

                // Grid sutil
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 60.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(Color.White.copy(alpha = 0.04f), Offset(x, 0f), Offset(x, size.height))
                        x += step
                    }
                }

                // Items cayendo
                fallingItems.forEach { item ->
                    Text(
                        text = item.type.emoji,
                        fontSize = 34.sp,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (item.x - 22.dp.toPx()).roundToInt(),
                                    (item.y - 22.dp.toPx()).roundToInt()
                                )
                            }
                            .rotate(item.rotation)
                    )
                }

                // Textos flotantes
                floatingTexts.forEach { ft ->
                    Text(
                        text = ft.text,
                        style = poppins(15.sp, FontWeight.Bold),
                        color = ft.color,
                        modifier = Modifier
                            .offset { IntOffset((ft.x - 30f).roundToInt(), ft.y.roundToInt()) }
                            .alpha(ft.alpha.coerceIn(0f, 1f))
                    )
                }

                // Carrito
                val cartYPx = areaHeightPx - with(density) { 80.dp.toPx() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (cartX - (cartWidthDp / 2).toPx()).roundToInt(),
                                (cartYPx - (cartHeightDp / 2).toPx()).roundToInt()
                            )
                        }
                        .width(cartWidthDp)
                        .height(cartHeightDp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isCartExpanded) FiColors.FiGold else FiColors.FiTeal)
                        .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Carrito",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Banner inicio / game over
                androidx.compose.animation.AnimatedVisibility(
                    visible = showBanner,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xEE18263A))
                            .border(1.5.dp, FiColors.FiTeal, RoundedCornerShape(24.dp))
                            .padding(24.dp)
                    ) {
                        Text(
                            text = bannerTitle,
                            style = poppins(20.sp, FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = bannerSubtitle,
                            style = poppins(14.sp),
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = ::startNewGame,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = FiColors.FiGold)
                        ) {
                            Text(
                                text = if (isGameOver) "Jugar de nuevo" else "Comenzar",
                                style = poppins(15.sp, FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
