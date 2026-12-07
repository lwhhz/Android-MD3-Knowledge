package com.androidmd3.prism.ui.screen

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RotateLeft
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.androidmd3.prism.data.ImageDecoding
import com.androidmd3.prism.data.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class CropAspect(val label: String, val ratio: Float?) {
    Free("自由", null),
    Square("1:1", 1f),
    FourThree("4:3", 4f / 3f),
    SixteenNine("16:9", 16f / 9f),
}

/**
 * 编辑（旋转 / 翻转 / 裁剪）。
 *
 * 交互设计说明：
 * - 裁剪用「视口 + 图片」模型（类似相机 App）：视口比例可切换，图片在视口里缩放/拖动，
 *   保存时按视口在图片坐标系里的矩形取样。比「四个角手柄」少一半代码，且不容易出现
 *   越界、aspect 冲突这类边角 bug。
 * - 旋转/翻转**立即作用在 working 位图**上，不是保存时才应用 —— 预览即最终结果，
 *   不会出现「预览转过了、保存没转」的错位。
 * - 保存为**新文件**（`xxx-edited-HHmmss.jpg`），原图不动，避免不可逆破坏。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    item: MediaItem,
    onClose: () -> Unit,
    onSave: (Bitmap) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var working by remember(item.key) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(item.key) { mutableStateOf(false) }
    var saving by remember(item.key) { mutableStateOf(false) }
    var aspect by remember(item.key) { mutableStateOf(CropAspect.Free) }
    var scale by remember(item.key) { mutableFloatStateOf(1f) }
    var offset by remember(item.key) { mutableStateOf(Offset.Zero) }
    var viewport by remember(item.key) { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(item.key) {
        val bitmap = withContext(Dispatchers.IO) {
            ImageDecoding.decode(context, item.uri, MAX_EDIT_PX)
        }
        if (bitmap == null) failed = true else working = bitmap
    }

    fun resetTransform() {
        scale = 1f
        offset = Offset.Zero
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, contentDescription = "放弃编辑")
                    }
                },
                title = { Text(if (saving) "正在保存…" else "编辑") },
                actions = {
                    TextButton(
                        enabled = working != null && !saving,
                        onClick = {
                            val bitmap = working ?: return@TextButton
                            saving = true
                            val vp = viewport
                            val s = scale
                            val o = offset
                            scope.launch {
                                val cropped = withContext(Dispatchers.Default) {
                                    cropToViewport(bitmap, vp, s, o)
                                }
                                saving = false
                                if (cropped != null) onSave(cropped)
                            }
                        },
                    ) {
                        Text("保存副本")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                val ratio = aspect.ratio ?: (maxWidth / maxHeight)
                var frameWidth = maxWidth
                var frameHeight = maxWidth / ratio
                if (frameHeight > maxHeight) {
                    frameHeight = maxHeight
                    frameWidth = maxHeight * ratio
                }

                Box(
                    modifier = Modifier
                        .size(frameWidth, frameHeight)
                        .clipToBounds()
                        .onSizeChanged { viewport = it }
                        .pointerInput(working, aspect) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val bitmap = working ?: return@detectTransformGestures
                                val next = (scale * zoom).coerceIn(1f, 5f)
                                scale = next
                                offset = clampOffset(offset + pan, next, viewport, bitmap)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        failed -> Text(
                            text = "这张图无法解码，可能格式不受支持",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        working == null -> CircularProgressIndicator(color = Color.White)

                        else -> {
                            val bitmap = working!!
                            val image = remember(bitmap) { bitmap.asImageBitmap() }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bitmapWidth = bitmap.width.toFloat()
                                val bitmapHeight = bitmap.height.toFloat()
                                val base = maxOf(
                                    size.width / bitmapWidth,
                                    size.height / bitmapHeight,
                                )
                                val effective = base * scale
                                withTransform({
                                    translate(
                                        (size.width - bitmapWidth * effective) / 2f + offset.x,
                                        (size.height - bitmapHeight * effective) / 2f + offset.y,
                                    )
                                    scale(effective, effective, pivot = Offset.Zero)
                                }) {
                                    drawImage(
                                        image = image,
                                        dstOffset = IntOffset.Zero,
                                        dstSize = IntSize(bitmap.width, bitmap.height),
                                    )
                                }
                            }
                            CropGridOverlay()
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CropAspect.entries.forEach { entry ->
                    ToggleButton(
                        checked = aspect == entry,
                        onCheckedChange = {
                            aspect = entry
                            resetTransform()
                        },
                    ) {
                        Text(entry.label)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                IconButton(
                    onClick = {
                        working?.let { working = ImageDecoding.rotate(it, -90) }
                        resetTransform()
                    },
                ) {
                    Icon(Icons.Outlined.RotateLeft, contentDescription = "向左旋转 90°")
                }
                IconButton(
                    onClick = {
                        working?.let { working = ImageDecoding.rotate(it, 90) }
                        resetTransform()
                    },
                ) {
                    Icon(Icons.Outlined.RotateRight, contentDescription = "向右旋转 90°")
                }
                IconButton(onClick = { working?.let { working = ImageDecoding.flip(it, true) } }) {
                    Icon(Icons.Outlined.Flip, contentDescription = "水平翻转")
                }
                IconButton(onClick = { resetTransform() }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "重置缩放")
                }
            }
        }
    }
}

/** 三分线辅助构图（不参与触摸，纯绘制）。 */
@Composable
private fun CropGridOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineColor = Color.White.copy(alpha = 0.35f)
        val stroke = 1.dp.toPx()
        for (index in 1..2) {
            val x = size.width * index / 3f
            val y = size.height * index / 3f
            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), stroke)
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), stroke)
        }
    }
}

private fun clampOffset(
    candidate: Offset,
    scale: Float,
    viewport: IntSize,
    bitmap: Bitmap,
): Offset {
    if (viewport.width == 0 || viewport.height == 0) return Offset.Zero
    val base = maxOf(
        viewport.width / bitmap.width.toFloat(),
        viewport.height / bitmap.height.toFloat(),
    )
    val effective = base * scale
    val maxX = ((bitmap.width * effective - viewport.width) / 2f).coerceAtLeast(0f)
    val maxY = ((bitmap.height * effective - viewport.height) / 2f).coerceAtLeast(0f)
    return Offset(candidate.x.coerceIn(-maxX, maxX), candidate.y.coerceIn(-maxY, maxY))
}

/** 把「视口在图片坐标系里覆盖的矩形」取出来。 */
private fun cropToViewport(
    bitmap: Bitmap,
    viewport: IntSize,
    scale: Float,
    offset: Offset,
): Bitmap? {
    if (viewport.width <= 0 || viewport.height <= 0) return null
    val base = maxOf(
        viewport.width / bitmap.width.toFloat(),
        viewport.height / bitmap.height.toFloat(),
    )
    val effective = base * scale

    val cropWidth = (viewport.width / effective).roundToInt().coerceIn(1, bitmap.width)
    val cropHeight = (viewport.height / effective).roundToInt().coerceIn(1, bitmap.height)
    val centerX = bitmap.width / 2f - offset.x / effective
    val centerY = bitmap.height / 2f - offset.y / effective
    val left = (centerX - cropWidth / 2f).roundToInt().coerceIn(0, bitmap.width - cropWidth)
    val top = (centerY - cropHeight / 2f).roundToInt().coerceIn(0, bitmap.height - cropHeight)

    return Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight)
}

/** 编辑用解码上限：太大既浪费内存也拖慢交互；2000 万像素足够日常裁剪输出。 */
private const val MAX_EDIT_PX = 4096
