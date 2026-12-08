package alsistemas.alstudio
fun main() {
    var n = 0
    fun test(value: Boolean) { check(value); n++ }
    val d = ChannelVideoUploadDraft("Teste", "Descrição", "#uai #video", "private", false, true)
    test(d.valid()); test(d.fullDescription == "Descrição\n\n#uai #video")
    test(!d.copy(title="").valid()); test(!d.copy(title="a".repeat(101)).valid()); test(!d.copy(title="<x>").valid())
    test(!d.copy(description="á".repeat(2501)).valid()); test(!d.copy(hashtags="uai").valid()); test(!d.copy(hashtags="#").valid())
    test(!d.copy(kids=null).valid()); test(!d.copy(synthetic=null).valid()); test(!d.copy(visibility="invalid").valid())
    test(d.copy(visibility="public").valid()); test(d.copy(visibility="unlisted").valid())
    test(ChannelVideoUploadRules.validMime("video/mp4")); test(ChannelVideoUploadRules.validMime("video/x-matroska")); test(!ChannelVideoUploadRules.validMime("image/png")); test(!ChannelVideoUploadRules.validMime("video/mp4\r\nX-Header: invalid"))
    val base = "https://www.googleapis.com/upload/youtube/v3/videos?upload_id=123"
    test(ChannelVideoUploadRules.validSession(base)); test(ChannelVideoUploadRules.validSession(base.replace("www.googleapis.com", "youtube.googleapis.com")))
    for (bad in listOf(base.replace("https", "http"), base.replace("www.googleapis.com", "evil.example"), base.replace("www.googleapis.com", "www.googleapis.com.evil.example"), base.replace("www.googleapis.com", "user@www.googleapis.com"), base.replace("www.googleapis.com", "www.googleapis.com:8080"), "$base#x", base.replace("upload_id=123", "other=123"), base.replace("v3/videos", "v3/channels"))) test(!ChannelVideoUploadRules.validSession(bad))
    test(ChannelVideoUploadRules.validSize(1)); test(!ChannelVideoUploadRules.validSize(0)); test(ChannelVideoUploadRules.validSize(ChannelVideoUploadRules.MAX_BYTES)); test(!ChannelVideoUploadRules.validSize(ChannelVideoUploadRules.MAX_BYTES+1))
    test(ChannelVideoUploadRules.validVideoId("abcdef_1234")); test(!ChannelVideoUploadRules.validVideoId("../bad"))
    println("OK: $n verificações JVM")
}
