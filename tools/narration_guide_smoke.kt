package alsistemas.alstudio

fun main() {
    val steps = NarrationGuideStep.entries
    check(steps.size == 7)
    check(steps.first().previous() == steps.first())
    check(steps.last().next() == steps.last())
    steps.forEachIndexed { index, step ->
        check(step.blocker(false, false) != null)
        check(step.blocker(false, true) != null)
        check(step.blocker(true, true) == null)
        check((step.blocker(true, false) == null) == (index < 3))
        if (index < steps.lastIndex) check(step.next().previous() == step)
    }
    val initial = NarrationGuideSession().forProject("a")
    check(initial.guided && initial.step == NarrationGuideStep.MEDIA)
    val session = initial.copy(step = NarrationGuideStep.VOICE, guided = false)
    check(session.forProject("a") == session)
    check(session.copy(guided = true).step == NarrationGuideStep.VOICE)
    check(session.forProject("b") == NarrationGuideSession("b"))
    println("OK: sete etapas, limites, bloqueios, alternância e isolamento de sessão")
}
