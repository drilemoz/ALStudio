package alsistemas.alstudio
fun main() {
    val r=ChannelUploadAuthorizationRules
    val channel="UC"+"a".repeat(22)
    var count=0
    fun test(value:Boolean) { check(value); count++ }
    test(r.eligible(channel,true,true)); test(!r.eligible(null,true,true)); test(!r.eligible("bad",true,true)); test(!r.eligible(channel,false,true)); test(!r.eligible(channel,true,false))
    test(r.granted(r.scopes,"token")); test(r.granted(r.scopes+"extra","token")); test(!r.granted(listOf(r.UPLOAD_SCOPE),"token")); test(!r.granted(listOf(r.READ_SCOPE),"token")); test(!r.granted(emptyList(),"token")); test(!r.granted(r.scopes,null)); test(!r.granted(r.scopes,"")); test(!r.granted(r.scopes,"a b")); test(!r.granted(r.scopes,"a\nb")); test(!r.granted(r.scopes,"a\u0000b"))
    println("OK: $count verificações")
}
