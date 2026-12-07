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

/** One input texture: sharp FIT foreground over a blurred center-cropped background. */
@OptIn(UnstableApi::class)
internal class BlurBackgroundEffect(private val width: Int, private val height: Int, private val backgroundStyle: Int = 0) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram = try {
        Program(width, height, useHdr, backgroundStyle)
    } catch (e: Exception) {
        throw VideoFrameProcessingException(e)
    }

    private class Program(private val width: Int, private val height: Int, hdr: Boolean, private val backgroundStyle: Int) :
        BaseGlShaderProgram(hdr, 1) {
        private val gl = GlProgram(VERTEX, FRAGMENT)
        private var ratio = 1f
        override fun configure(inputWidth: Int, inputHeight: Int): Size {
            ratio = (inputWidth.toFloat() / inputHeight) / (width.toFloat() / height)
            return Size(width, height)
        }
        override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
            try {
                gl.use()
                gl.setBufferAttribute("aPosition", floatArrayOf(-1f,-1f, 1f,-1f, -1f,1f, 1f,1f), 2)
                gl.setSamplerTexIdUniform("uTexture", inputTexId, 0)
                gl.setFloatUniform("uRatio", ratio)
                gl.setFloatUniform("uStyle", backgroundStyle.toFloat())
                gl.bindAttributesAndUniforms()
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            } catch (e: Exception) {
                throw VideoFrameProcessingException(e)
            }
        }
        override fun release() {
            try { gl.delete() } finally { super.release() }
        }
    }
    companion object {
        private const val VERTEX = """
            attribute vec2 aPosition;
            varying vec2 vUv;
            void main() { gl_Position = vec4(aPosition, 0.0, 1.0); vUv = aPosition * 0.5 + 0.5; }
        """
        private const val FRAGMENT = """
            precision highp float;
            uniform sampler2D uTexture;
            uniform float uRatio;
            uniform float uStyle;
            varying vec2 vUv;
            void main() {
                vec2 p = vUv - 0.5;
                vec2 fit = vec2(min(1.0, uRatio), min(1.0, 1.0/uRatio));
                if (abs(p.x) <= fit.x*0.5 && abs(p.y) <= fit.y*0.5) {
                    gl_FragColor = texture2D(uTexture, p/fit + 0.5);
                } else if (uStyle > 0.5) {
                    vec3 color = uStyle < 1.5 ? vec3(0.055, 0.106, 0.188) :
                        (uStyle < 2.5 ? vec3(0.15, 0.16, 0.18) : vec3(0.91, 0.86, 0.77));
                    gl_FragColor = vec4(color, 1.0);
                } else {
                    vec2 crop = vec2(min(1.0, 1.0/uRatio), min(1.0, uRatio));
                    vec2 uv = p*crop + 0.5;
                    vec4 sum = vec4(0.0);
                    float weight = 0.0;
                    for (int x = -2; x <= 2; x++) {
                        for (int y = -2; y <= 2; y++) {
                            float w = (3.0-abs(float(x)))*(3.0-abs(float(y)));
                            vec2 offset = vec2(float(x), float(y))*0.035*crop;
                            sum += texture2D(uTexture, clamp(uv+offset, 0.0, 1.0))*w;
                            weight += w;
                        }
                    }
                    gl_FragColor = vec4((sum/weight).rgb*0.75, 1.0);
                }
            }
        """
    }
}
