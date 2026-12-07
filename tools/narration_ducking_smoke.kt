package alsistemas.alstudio

private fun near(a: Float, b: Float) = check(kotlin.math.abs(a-b) < .0001f) { "$a != $b" }
fun main() {
    val w = NarrationDucking.windows(listOf(NarrationDucking.Window(1000,2000),
        NarrationDucking.Window(1500,2500), NarrationDucking.Window(2800,3000),
        NarrationDucking.Window(5000,7000), NarrationDucking.Window(9000,9000)), 6000)
    check(w == listOf(NarrationDucking.Window(1000,2500), NarrationDucking.Window(2800,3000), NarrationDucking.Window(5000,6000)))
    fun s(t: Long) = NarrationDucking.strength(w,t)
    near(s(0),0f); near(s(800),0f); near(s(900),.5f); near(s(1000),1f)
    near(s(2000),1f); near(s(2500),1f); near(s(2650),.5f); near(s(2800),1f)
    near(s(3150),.5f); near(s(3300),0f); near(s(6000),1f)
    near(NarrationDucking.strength(emptyList(),1000),0f)
    fun gain(base: Float, n: Float, d: Float, p: Int) = NarrationDucking.gain(base,n,d,p,.1f)
    near(gain(.8f,1f,0f,25),.2f); near(gain(.8f,.5f,0f,25),.5f)
    near(gain(.8f,0f,0f,25),.8f); near(gain(0f,1f,1f,25),0f)
    near(gain(.8f,1f,0f,100),.8f); near(gain(.8f,1f,1f,100),.1f)
    near(gain(.05f,0f,1f,25),.05f); near(gain(.8f,1f,1f,25),.1f)
    val long = NarrationDucking.windows((0..119).map { NarrationDucking.Window(it*5000L,it*5000L+1000) }, 600000)
    check(long.size == 120); near(NarrationDucking.strength(long,595500),1f)
    println("OK: rampas, união, limites, volume base, Off, dublagem e 120 capítulos")
}
