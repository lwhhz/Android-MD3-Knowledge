package com.androidmd3.mist

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.backdropBlur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(
                primary = Color(0xFFA1E7D0), onPrimary = Color(0xFF06382F),
                background = Color(0xFF101815), surface = Color(0xFF101815),
                surfaceContainer = Color(0xFF1E2A26), onSurface = Color(0xFFEBF6EF)
            ) else lightColorScheme(
                primary = Color(0xFF155F50), onPrimary = Color.White,
                background = Color(0xFFF5F7F2), surface = Color(0xFFF5F7F2),
                surfaceContainer = Color(0xFFE5EEE7), onSurface = Color(0xFF152922)
            )
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize()) { MistScreen() }
            }
        }
    }
}

private enum class Mode(val label: String) { Clear("原景"), Uniform("均匀"), Gradient("渐变") }

@Composable
private fun MistScreen() {
    val sdk = Build.VERSION.SDK_INT
    var scene by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableStateOf(Mode.Uniform) }
    var radius by rememberSaveable { mutableFloatStateOf(14f) }
    var grain by rememberSaveable { mutableFloatStateOf(.18f) }
    var x by rememberSaveable { mutableFloatStateOf(.5f) }
    var y by rememberSaveable { mutableFloatStateOf(.68f) }
    val colors = MaterialTheme.colorScheme
    val enabled = mode != Mode.Clear && sdk >= 31
    BoxWithConstraints(Modifier.safeDrawingPadding().fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 760.dp
        val previewHeight = if (wide) (maxHeight - 118.dp).coerceIn(330.dp, 610.dp)
            else (maxHeight * .43f).coerceIn(260.dp, 460.dp)
        Column(
            Modifier.widthIn(max = if (wide) 1080.dp else 550.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(40.dp).background(colors.primary, CircleShape)) {
                    drawCircle(colors.onPrimary, size.width*.22f, Offset(center.x, center.y*.85f))
                    drawRect(colors.primary, Offset(0f,center.y))
                    for (i in 0..2) {
                        val start = (.23f + i*.05f)*size.width
                        val h = (.5f + .09f*i)*size.height
                        drawLine(colors.onPrimary, Offset(start,h), Offset(size.width-start,h), 1.6.dp.toPx())
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text("雾镜", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("  MIST", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp, color = colors.primary)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    scene = 0; mode = Mode.Uniform; radius = 14f; grain = .18f; x = .5f; y = .68f
                }) { Text("重置") }
            }
            val preview: @Composable () -> Unit = {
                LandscapePanel(scene, mode, radius, grain, x, y, previewHeight) { nx, ny ->
                    x = nx.coerceIn(0f,1f); y = ny.coerceIn(0f,1f)
                }
            }
            val controls: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ChoiceRow(listOf("落日", "青岚", "星夜"), scene, 3, true) { scene = it }
                    HorizontalDivider(color = colors.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("背景模糊", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("API $sdk", style = MaterialTheme.typography.labelLarge, color = colors.primary)
                    }
                    if (sdk >= 31) {
                        ChoiceRow(Mode.entries.map { it.label }, mode.ordinal, if (sdk >= 33) 3 else 2, false) {
                            mode = Mode.entries[it]
                        }
                        Control("模糊半径", "${radius.roundToInt()} dp", radius, 32f, enabled) { radius = it }
                        if (sdk >= 33) {
                            Control("磨砂颗粒", "${(grain*100).roundToInt()}%", grain, 1f, enabled && radius > 0) { grain = it }
                        }
                    }
                    Text(when {
                        sdk < 31 -> "当前系统使用实色卡片。Android 12 起支持背景模糊。"
                        sdk < 33 -> "当前支持均匀模糊。渐变与颗粒需要 Android 13 或更高版本。"
                        mode == Mode.Clear -> "原景保留同样的卡片底色，方便对比背景细节。"
                        mode == Mode.Gradient -> "从上到下逐渐加深，底部达到指定半径。"
                        else -> "拖动卡片或轻点画面，观察景物变化。卡片上的文字始终清晰。"
                    }, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    Box(Modifier.weight(1.25f)) { preview() }
                    Box(Modifier.weight(1f)) { controls() }
                }
            } else {
                preview()
                controls()
            }
        }
    }
}

@Composable
private fun ChoiceRow(names: List<String>, selected: Int, available: Int, scenes: Boolean, choose: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        names.forEachIndexed { i, name ->
            val active = selected == i && i < available
            val bg = if (active) colors.primary else colors.surfaceContainer
            val fg = if (active) colors.onPrimary else colors.onSurface.copy(alpha = if (i < available) 1f else .38f)
            Row(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(if (active) CircleShape else RoundedCornerShape(16.dp))
                    .background(bg).selectable(active, enabled = i < available, role = Role.RadioButton) { choose(i) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) {
                if (scenes) {
                    Box(Modifier.size(18.dp).clip(CircleShape).background(scenesData[i].sun)
                        .border(1.dp, fg.copy(.5f), CircleShape))
                    Spacer(Modifier.width(6.dp))
                }
                Text((if (active) "✓ " else "") + name, color = fg, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun Control(name: String, display: String, value: Float, max: Float, enabled: Boolean, update: (Float) -> Unit) {
    val color = MaterialTheme.colorScheme
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(display, color = color.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = update, valueRange = 0f..max, enabled = enabled,
            modifier = Modifier.semantics { contentDescription = name; stateDescription = display })
    }
}

@Composable
private fun LandscapePanel(
    scene: Int, mode: Mode, radius: Float, grain: Float, x: Float, y: Float, height: Dp,
    move: (Float,Float) -> Unit
) {
    val data = scenesData[scene]
    val shape = RoundedCornerShape(28.dp)
    val sdk = Build.VERSION.SDK_INT
    var panel by remember { mutableStateOf(IntSize.Zero) }
    var card by remember { mutableStateOf(IntSize.Zero) }
    val dx = (panel.width - card.width).coerceAtLeast(1)
    val dy = (panel.height - card.height).coerceAtLeast(1)
    val drag by rememberUpdatedState<(Offset) -> Unit> { delta ->
        move(x + delta.x/dx, y + delta.y/dy)
    }
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(32.dp))
        .onSizeChanged { panel = it }
        .pointerInput(card) {
            detectTapGestures { p ->
                move((p.x - card.width/2f)/(size.width-card.width).coerceAtLeast(1),
                    (p.y - card.height/2f)/(size.height-card.height).coerceAtLeast(1))
            }
        }
    ) {
        Landscape(data, Modifier.matchParentSize())
        // 背景先绘制，模糊只作用于卡片背后。圆角须直接传给 edgeTreatment。
        val glass = when {
            sdk < 31 || mode == Mode.Clear || radius == 0f -> Modifier
            sdk >= 33 -> Modifier.backdropBlur(
                blurRadiusSpec = if (mode == Mode.Gradient)
                    BlurRadiusSpec.verticalGradient(0.dp, radius.dp) else BlurRadiusSpec.uniform(radius.dp),
                edgeTreatment = BlurredEdgeTreatment(shape),
                grainIntensity = grain
            )
            else -> Modifier.backdropBlur(radius.dp, BlurredEdgeTreatment(shape))
        }
        Column(
            Modifier.offset { IntOffset((dx*x).roundToInt(), (dy*y).roundToInt()) }
                .fillMaxWidth(.72f).onSizeChanged { card = it }
                .pointerInput(Unit) { detectDragGestures { change, delta -> change.consume(); drag(delta) } }
                .semantics(mergeDescendants = true) {
                    customActions = listOf(
                        CustomAccessibilityAction("移至上方") { move(.5f,.08f); true },
                        CustomAccessibilityAction("移至中央") { move(.5f,.5f); true },
                        CustomAccessibilityAction("移至下方") { move(.5f,.92f); true }
                    )
                }
                .then(glass)
                .background(Color(0xFF101E2C).copy(alpha = if (sdk < 31) 1f else .44f), shape)
                .border(1.dp, Color.White.copy(.55f), shape)
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Box(Modifier.width(34.dp).height(4.dp).align(Alignment.CenterHorizontally)
                .background(Color.White.copy(.74f), CircleShape))
            Spacer(Modifier.height(2.dp))
            Text(data.time, style = MaterialTheme.typography.displayMedium, color = Color.White,
                fontWeight = FontWeight.Medium, letterSpacing = (-1).sp)
            Text(data.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
        }
    }
}
