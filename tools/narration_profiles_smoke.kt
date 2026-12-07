package alsistemas.alstudio

import java.io.File
import java.nio.file.Files

fun main() {
    val dir = Files.createTempDirectory("narration-profile-test").toFile()
    try {
        val store = NarrationProfileStore(dir)
        val p = NarrationProfile("Cicloviagem", "voice-1", "Voz", GeminiModels.LITE, "Calma", "pt-BR",
            DocumentaryOptions(DocumentaryStyle.CYCLING, DocumentaryPerson.FIRST, "Preserve o jeito mineiro.\nSem exageros."))
        check(store.load() == emptyList<NarrationProfile>())
        check(store.save(p))
        check(NarrationProfileStore(dir).load() == listOf(p))
        check(!store.save(p.copy(name = "CICLOVIAGEM")))
        check(!store.save(p.copy(voiceId = ""), p))
        check(!store.save(p.copy(documentary = p.documentary.copy(instructions = "x".repeat(501))), p))
        val updated = p.copy(interpretation = "Neutra")
        check(store.save(updated, p))
        check(!store.save(p, p)); check(!store.delete(p))
        check(store.load() == listOf(updated))
        check("Preserve o jeito mineiro" in DocumentaryNarrationPolicy.instruction(updated.documentary))
        check("Não invente fatos" in DocumentaryNarrationPolicy.instruction(updated.documentary))
        for (i in 1 until NarrationProfileStore.MAX_PROFILES) check(store.save(p.copy(name = "Perfil $i")))
        check(!store.save(p.copy(name = "Excedente")))
        check(store.delete(updated)); check(store.load()!!.size == 19)
        val file = File(dir, "narration_profiles_v1.properties")
        file.writeText("invalid")
        check(store.load() == null && !store.save(p) && !store.delete(p))
        check(file.readText() == "invalid")
        println("OK: round-trip, Unicode, duplicatas, limites, atualização, exclusão, concorrência obsoleta e proteção contra corrupção")
    } finally { dir.deleteRecursively() }
}
