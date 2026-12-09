package alsistemas.alstudio
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
private fun input(frames:Int,channels:Int=1, signal:Int=1000) = ByteBuffer.allocate(frames*channels*2).order(ByteOrder.nativeOrder()).apply { repeat(frames) { repeat(channels) { putShort((signal*(it+1)).toShort()) } }; flip() }
fun main() {
    val f=File.createTempFile("reference", ".wav")
    try {
        val down=VoiceReferencePcm(48000); down.append(input(144000,2),2,16); check(down.writeWav(f)==3000)
        val header=ByteBuffer.wrap(f.readBytes()).order(ByteOrder.LITTLE_ENDIAN); check(header.getInt(24)==16000 && header.getShort(22).toInt()==1 && header.getShort(44).toInt()==1500 && f.length()==96044L)
        val up=VoiceReferencePcm(8000); up.append(input(24000),1,16); check(up.writeWav(f)==3000)
        val short=VoiceReferencePcm(16000); short.append(input(47999),1,16); check(runCatching{short.writeWav(f)}.isFailure)
        val silence=VoiceReferencePcm(16000); silence.append(input(48000,signal=0),1,16); check(runCatching{silence.writeWav(f)}.isFailure)
        val long=VoiceReferencePcm(16000); check(runCatching{long.append(input(480001),1,16)}.isFailure)
        val max=VoiceReferencePcm(16000); max.append(input(480000),1,16); check(max.writeWav(f)==30000 && f.length()==960044L)
        check(runCatching{max.writeWav(f){error("cancel")}}.isFailure)
        val float=VoiceReferencePcm(16000); val buf=ByteBuffer.allocate(48000*4).order(ByteOrder.nativeOrder()); repeat(48000){buf.putFloat(.25f)}; buf.flip(); float.append(buf,1,32); check(float.writeWav(f)==3000)
        println("OK: 8 cenários PCM: downmix, upsample, mínimo, silêncio, excesso, máximo, cancelamento e float")
    } finally { f.delete() }
}
