package alsistemas.alstudio
fun main() {
    val data = "abc".toByteArray()
    check(AppFingerprint.hex(data, "SHA-1", "") == "A9993E364706816ABA3E25717850C26C9CD0D89D")
    check(AppFingerprint.hex(data, "SHA-1") == "A9:99:3E:36:47:06:81:6A:BA:3E:25:71:78:50:C2:6C:9C:D0:D8:9D")
    check(AppFingerprint.hex(data, "SHA-256", "") == "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD")
    check(AppFingerprint.hex(data, "SHA-256").split(":").size == 32)
    println("OK: quatro verificações SHA-1/SHA-256")
}
