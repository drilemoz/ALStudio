package alsistemas.alstudio

fun main() {
    val r=ExportChannelHandoffRules
    var n=0
    fun test(v:Boolean){ check(v); n++ }
    val a="UC"+"a".repeat(22); val b="UC"+"b".repeat(22)
    fun profile(name:String,id:String?)=StatsProfile(StatsPlatform.YOUTUBE,name,"https://youtube.com/@$name",id)
    val root=StatsBrand("root","Marca",mapOf(StatsPlatform.YOUTUBE to profile("Canal",a)))
    val child=StatsBrand("child","Outro",mapOf(StatsPlatform.YOUTUBE to profile("Outro",b)),"root")
    val unlinked=StatsBrand("manual","Manual",mapOf(StatsPlatform.YOUTUBE to profile("Manual",null)))
    val fb=StatsBrand("fb","Facebook",mapOf(StatsPlatform.FACEBOOK to StatsProfile(StatsPlatform.FACEBOOK,"FB","https://facebook.com/test")))
    val result=r.destinations(listOf(root,child,unlinked,fb))
    test(result.size==2);test(result.map{it.channelId}==listOf(a,b));test(result.all{it.brandName=="Marca"});test(result[1].accountId=="child")
    test(r.destinations(listOf(child)).isEmpty());test(r.destinations(listOf(unlinked,fb)).isEmpty())
    test(r.destinations(listOf(root,child.copy(profiles=mapOf(StatsPlatform.YOUTUBE to profile("Outro",a))))).isEmpty())
    test(r.destinations(listOf(root.copy(profiles=mapOf(StatsPlatform.YOUTUBE to profile("Canal","invalid"))))).isEmpty())
    test(r.title("Meu vídeo","export.mp4")=="export");test(r.title("","export.mp4")=="export");test(r.title("Título do projeto","export.mp4")=="Título do projeto")
    test(r.title("x".repeat(101),"export.mp4").length==101)
    println("OK: $n verificações de destino e título")
}
