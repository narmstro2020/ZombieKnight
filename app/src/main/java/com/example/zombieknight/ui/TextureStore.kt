package com.example.zombieknight.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.zombieknight.game.Rect
import com.example.zombieknight.game.Surface
import com.example.zombieknight.game.Texture
import kotlin.math.roundToInt

interface TextureStore {
    fun get(path: Texture): ImageBitmap?
    fun preload(paths: List<Texture>)
}

class ComposeSurface(private val scope: DrawScope, private val textures: TextureStore) : Surface {
    override fun drawImage(
        texture: Texture,
        rect: Rect,
        flipH: Boolean
    ) {
        val image = textures.get(texture) ?: return
        val dstOffset = IntOffset(rect.pos.x.roundToInt(), rect.pos.y.roundToInt())
        val dstSize = IntSize(rect.size.x.roundToInt(), rect.size.y.roundToInt())
        if (flipH) {
            val c = rect.center
            scope.withTransform({ scale(-1f, 1f, pivot = Offset(c.x, c.y)) }){
                drawImage(image, dstOffset = dstOffset, dstSize = dstSize, filterQuality = FilterQuality.None)
            }
        }else {
            scope.drawImage(image, dstOffset = dstOffset, dstSize = dstSize, filterQuality = FilterQuality.None)
        }
    }

}