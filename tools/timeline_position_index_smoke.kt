package alsistemas.alstudio
fun main() {
 val cases = listOf(emptyList(), listOf(0L,-1L,100L), listOf(Long.MAX_VALUE,100L), List(500){(it*17L)%1000})
 var n=0
 for(d in cases) { val idx=TimelinePositionIndex(d); for(i in -1..d.size) for(t in listOf(-1L,0L,1L,99L,1000L,Long.MAX_VALUE)) { check(idx.projectPosition(i,t)==TimelinePlaybackCoordinator.projectPosition(d,i,t)); n++ } }
 println("OK: $n comparisons")
}
