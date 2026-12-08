package alsistemas.alstudio
fun main() {
    val r=FacebookReelRules; var n=0
    fun test(v:Boolean) { check(v); n++ }
    val p=StatsProfile(StatsPlatform.FACEBOOK,"Página","https://facebook.com/profile.php?id=123")
    val alias=p.copy(url="https://facebook.com/page")
    test(r.pageFromProfile(p,null)=="123")
    test(r.pageFromProfile(p,"${p.url}\n456\nsecret")==null)
    test(r.pageFromProfile(alias,"${alias.url}\n123\nsecret")=="123")
    test(r.pageFromProfile(alias,"https://facebook.com/other\n123\nsecret")==null)
    test(r.pageFromProfile(alias,null)==null)
    test(r.pageFromProfile(p.copy(platform=StatsPlatform.YOUTUBE),null)==null)
    val u="https://rupload.facebook.com/video-upload/${FacebookReelRules.VERSION}/123"
    test(r.validSession(u,"123")); test(!r.validSession(u,"456")); test(!r.validSession(u.replace("https:","http:"),"123"))
    test(!r.validSession(u.replace("rupload.facebook.com","rupload.facebook.com.evil.test"),"123"))
    test(!r.validSession(u+"?redirect=bad","123")); test(!r.validSession(u+"#frag","123"))
    test(!r.validSession(u.replace("/video-upload/","/other/"),"123")); test(!r.validSession(u.replace("rupload.facebook.com","rupload.facebook.com:80"),"123"))
    test(!r.validSession(u.replace("rupload.facebook.com","user@rupload.facebook.com"),"123"))
    val d=FacebookReelDraft("Título","Descrição","#humor",true)
    test(d.valid()); test(!d.copy(ai=null).valid()); test(!d.copy(title="").valid()); test(!d.copy(title="x".repeat(101)).valid()); test(!d.copy(hashtags="humor").valid()); test(!d.copy(description="x".repeat(5001)).valid())
    test(r.validFile(1024,"video/mp4")); test(!r.validFile(0,"video/mp4")); test(!r.validFile(1024L*1024*1024+1,"video/mp4")); test(!r.validFile(1024,"video/webm"))
    test(r.form(mapOf("description" to "a&b=c"))=="description=a%26b%3Dc")
    println("OK: $n verificações de vínculo, sessão, metadados e arquivo")
}
