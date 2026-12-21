package alsistemas.alstudio

import android.content.Context
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram

/** One pass, unchanged dimensions; only selected pixels incur the 25 texture taps. */
@OptIn(UnstableApi::class)
internal class LocalizedBlurEffect(private val region: LocalizedBlur) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram = try {
        Program(requireNotNull(region.safe()), useHdr)
    } catch (e: Exception) { throw VideoFrameProcessingException(e) }

    private class Program(private val region: LocalizedBlur, hdr: Boolean) : BaseGlShaderProgram(hdr, 1) {
        private val gl = GlProgram(VERTEX, FRAGMENT)
        private var stepX = 0f
        private var stepY = 0f
        override fun configure(inputWidth: Int, inputHeight: Int): Size {
            val step = minOf(inputWidth,inputHeight) * region.sampleStep()
            stepX = step/inputWidth
            stepY = step/inputHeight
            return Size(inputWidth,inputHeight)
        }
        override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
            try {
                gl.use()
                gl.setBufferAttribute("aPosition", floatArrayOf(-1f,-1f,1f,-1f,-1f,1f,1f,1f),2)
                gl.setSamplerTexIdUniform("uTexture",inputTexId,0)
                gl.setFloatUniform("uLeft",region.left)
                gl.setFloatUniform("uRight",region.right)
                gl.setFloatUniform("uTop",region.top)
                gl.setFloatUniform("uBottom",region.bottom)
                gl.setFloatUniform("uStepX",stepX)
                gl.setFloatUniform("uStepY",stepY)
                gl.bindAttributesAndUniforms()
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
            } catch (e: Exception) { throw VideoFrameProcessingException(e) }
        }
        override fun release() { try { gl.delete() } finally { super.release() } }
    }
    companion object {
        private const val VERTEX = """
            attribute vec2 aPosition;
            varying vec2 vUv;
            void main() { gl_Position = vec4(aPosition, 0.0, 1.0); vUv = aPosition*0.5+0.5; }
        """
        private const val FRAGMENT = """
            precision highp float;
            uniform sampler2D uTexture;
            uniform float uLeft, uRight, uTop, uBottom, uStepX, uStepY;
            varying vec2 vUv;
            void main() {
                float topY = 1.0-vUv.y;
                vec4 original = texture2D(uTexture,vUv);
                if (vUv.x < uLeft || vUv.x > uRight || topY < uTop || topY > uBottom) {
                    gl_FragColor = original;
                    return;
                }
                vec4 sum = vec4(0.0);
                for (int x = -2; x <= 2; x++) {
                    for (int y = -2; y <= 2; y++) {
                        float w = (3.0-abs(float(x)))*(3.0-abs(float(y)));
                        vec2 delta = vec2(float(x)*uStepX,float(y)*uStepY);
                        sum += texture2D(uTexture,clamp(vUv+delta,0.0,1.0))*w;
                    }
                }
                gl_FragColor = sum/81.0;
            }
        """
    }
}
