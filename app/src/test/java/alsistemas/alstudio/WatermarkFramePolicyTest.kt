package alsistemas.alstudio

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class WatermarkFramePolicyTest {
    @Test fun recommendedDraftIsExplicitAndLegacyTextRemains() {
        val mark = TextWatermark.aiNotice("clip")
        assertEquals("Cena fictícia criada com IA", mark.text)
        assertEquals(10, mark.sizeSp)
        assertEquals(.85f, mark.opacity, .0001f)
        assertEquals(.10f, mark.x, .0001f)
        assertEquals(.85f, mark.y, .0001f)
        assertEquals(1, mark.outlineWidth)
        assertEquals("clip", mark.clipId)
        assertNull(TextWatermark().toSubtitle(1000))
        val legacy = TextWatermark.read(JSONObject().put("text", "Atenção: IA Comete Erros"))
        assertEquals("Atenção: IA Comete Erros", legacy.text)
        assertEquals(14, legacy.sizeSp)
        assertEquals(.82f, legacy.x, .0001f)
    }
    @Test fun wideMarkStaysInsideSafeAreaOnEitherEdge() {
        val p = WatermarkFramePolicy.place(.9f, .95f, 600, 86, 720, 1280)
        val half = 600f * p.scale / 1440f
        assertEquals(.96f, p.centerX + half, .0001f)
        assertEquals(.85f, p.bottomY, .0001f)
        val left = WatermarkFramePolicy.place(.1f, .85f, 600, 86, 720, 1280)
        assertEquals(.04f, left.centerX - half, .0001f)
    }
    @Test fun oversizeMarkFitsBothAxesAcrossPortraitAndLandscape() {
        for ((w,h) in listOf(720 to 1280, 1920 to 1080, 1080 to 1080)) {
            val p = WatermarkFramePolicy.place(-1f, -1f, w * 3, h * 4, w, h)
            val half = 1.5f * p.scale
            val height = 4f * p.scale
            assertTrue(p.centerX - half >= .0399f)
            assertTrue(p.centerX + half <= .9601f)
            assertTrue(p.bottomY - height >= .0599f)
            assertTrue(p.bottomY <= .8501f)
            assertTrue(p.scale < 1f)
        }
    }
}
