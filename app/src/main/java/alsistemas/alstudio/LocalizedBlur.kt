package alsistemas.alstudio

import org.json.JSONObject

/** Source-relative coordinates, measured from the top-left of the oriented video. */
data class LocalizedBlur(val left: Float, val top: Float, val right: Float, val bottom: Float,
    val strength: Float = .6f) {
    fun safe(): LocalizedBlur? {
        if (!listOf(left, top, right, bottom, strength).all { it.isFinite() }) return null
        val l = minOf(left, right).coerceIn(0f, 1f)
        val r = maxOf(left, right).coerceIn(0f, 1f)
        val t = minOf(top, bottom).coerceIn(0f, 1f)
        val b = maxOf(top, bottom).coerceIn(0f, 1f)
        if (r-l < .015f || b-t < .015f) return null
        return LocalizedBlur(l,t,r,b,strength.coerceIn(.1f,1f))
    }
    // Distance between weighted taps relative to the shorter side, independent of resolution.
    fun sampleStep() = .002f + .016f * strength
    fun json() = JSONObject().put("left",left.toDouble()).put("top",top.toDouble())
        .put("right",right.toDouble()).put("bottom",bottom.toDouble()).put("strength",strength.toDouble())
    companion object {
        fun read(j: JSONObject?): LocalizedBlur? = j?.let {
            LocalizedBlur(it.optDouble("left").toFloat(),it.optDouble("top").toFloat(),
                it.optDouble("right").toFloat(),it.optDouble("bottom").toFloat(),
                it.optDouble("strength",.6).toFloat()).safe()
        }
    }
}
