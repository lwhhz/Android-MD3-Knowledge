package com.androidmd3.mist

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

internal data class Scene(
    val name: String, val time: String, val sky: Color, val horizon: Color,
    val sun: Color, val hills: Color, val shadows: Color, val sunX: Float, val night: Boolean = false
)

internal val scenesData = listOf(
    Scene("霞光湖畔  /  SUNSET", "18:42", Color(0xFF8C5473), Color(0xFFFF9F60),
        Color(0xFFFFDF88), Color(0xFF953E41), Color(0xFF151E30), .68f),
    Scene("青山晨雾  /  DAWN", "06:18", Color(0xFF428EA6), Color(0xFFEEEDCA),
        Color(0xFFC4F6E8), Color(0xFF468C8A), Color(0xFF092E39), .32f),
    Scene("月下松林  /  NIGHT", "22:05", Color(0xFF141B4A), Color(0xFFC589CF),
        Color(0xFFE4E0FF), Color(0xFF694F9C), Color(0xFF13142C), .64f, true)
)

// 自绘景物保留山脊、松针、水纹等高频细节，方便观察均匀与渐变模糊。
@Composable
internal fun Landscape(scene: Scene, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = min(w,h)
        val rand = Random(68)
        val shore = h*.62f
        val center = Offset(w*scene.sunX, h*.29f)
        val r = unit * if (scene.night) .087f else .135f
        drawRect(Brush.verticalGradient(listOf(scene.sky,scene.horizon), endY=shore))
        drawCircle(Brush.radialGradient(listOf(scene.sun.copy(.60f), Color.Transparent), center, r*2.9f),
            r*2.9f, center)
        if (scene.night) {
            repeat(110) {
                drawCircle(Color.White.copy(rand.nextFloat()*.8f), unit*(.0007f+rand.nextFloat()*.0018f),
                    Offset(w*rand.nextFloat(),h*.46f*rand.nextFloat()))
            }
        } else {
            repeat(26) {
                val cx = w*rand.nextFloat()
                val cy = h*(.10f+rand.nextFloat()*.30f)
                drawOval(scene.sun.copy(.10f), Offset(cx-.14f*w,cy), Size(w*rand.nextFloat()*.39f,h*.006f))
            }
        }
        drawCircle(scene.sun,r,center)
        for (layer in 0..3) {
            val ridge=Path().apply {
                moveTo(0f,shore)
                var noise=0f
                for (i in 0..220) {
                    val t=i/220f
                    noise=noise*.84f+(rand.nextFloat()-.5f)*.015f
                    val elevation=sin(10f*t+layer*2f)*.061f+sin(23f*t+layer)*.026f+
                        sin(39f*t+layer)*.009f+noise
                    lineTo(t*w, min(shore, h*(.39f+layer*.058f+elevation)))
                }
                lineTo(w,shore)
                close()
            }
            val color=if(layer==0) lerp(scene.horizon,scene.hills,.45f)
                else lerp(scene.hills,scene.shadows,layer*.23f)
            drawPath(ridge,color)
        }
        drawRect(Brush.verticalGradient(listOf(scene.horizon,scene.hills,scene.shadows),shore,h),
            Offset(0f,shore),Size(w,h-shore))
        repeat(245) {
            val t=rand.nextFloat()
            val y=shore+(h-shore)*t
            val x=if(it%3==0) center.x+(rand.nextFloat()-.5f)*w*(.07f+t*.29f) else rand.nextFloat()*w
            val len=unit*(.01f+rand.nextFloat()*.085f)
            drawLine(if(it%3==0) scene.sun.copy(.76f*(1-t)) else Color.White.copy(.22f),
                Offset(x,y),Offset(x+len,y),unit*(.001f+t*.004f))
        }
        for(side in 0..1) {
            val dir=if(side==0) 1f else -1f
            val start=if(side==0) 0f else w
            val extent=if(side==0) .46f else .36f
            val coast=Path().apply {
                moveTo(start,shore)
                quadraticTo(start+dir*w*.19f,h*.82f,start+dir*w*extent,h)
                lineTo(start,h); close()
            }
            drawPath(coast,scene.shadows)
            repeat(26) {
                val t=rand.nextFloat()
                val x=start+dir*w*t*extent
                val y=h*(.65f+t*.42f)
                val treeH=h*(.09f+rand.nextFloat()*.30f)*(1.2f-t)
                val trunk=Path().apply {
                    moveTo(x,y-treeH)
                    for(sign in listOf(1,-1)) {
                        moveTo(x,y-treeH)
                        for(j in 1..15) {
                            val p=j/15f
                            val width=sign*treeH*(.025f+.14f*p)*(.65f+rand.nextFloat()*.4f)
                            lineTo(x+width,y-treeH*(1-p))
                            lineTo(x+width*.38f,y-treeH*(1-p*.9f))
                        }
                        lineTo(x,y); close()
                    }
                }
                drawPath(trunk,scene.shadows)
            }
        }
        if(!scene.night) repeat(5) { i ->
            val x=w*(if(scene.sunX>.5f) .19f+i*.039f else .62f+i*.039f)
            val y=h*(.225f+sin(i*1.7f)*.029f)
            val wing=unit*(.008f+rand.nextFloat()*.014f)
            drawLine(scene.shadows,Offset(x-wing,y-wing*.35f),Offset(x,y),unit*.003f)
            drawLine(scene.shadows,Offset(x,y),Offset(x+wing,y-wing*.45f),unit*.003f)
        }
    }
}
