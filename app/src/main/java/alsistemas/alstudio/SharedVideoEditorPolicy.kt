package alsistemas.alstudio

/** A shared video never silently replaces an active draft or imports before the target is ready. */
internal object SharedVideoEditorPolicy {
    enum class Decision { WAIT, RESOLVE_DRAFT, MISSING, NEW, EXISTING, IMPORT }

    fun decide(prepared: Boolean, target: String?, current: String?, targetExists: Boolean,
        screen: String, action: String, busy: Boolean, dirty: Boolean, recovery: Boolean): Decision {
        if (busy || recovery || screen == "export") return Decision.WAIT
        if (!prepared) {
            if (dirty && (target == null || target != current)) return Decision.RESOLVE_DRAFT
            if (target != null && target != current && !targetExists) return Decision.MISSING
            return if (target == null) Decision.NEW else Decision.EXISTING
        }
        val ready = screen == "media" && if (target == null) action == "new"
            else action == "append" && current == target
        return if (ready) Decision.IMPORT else Decision.WAIT
    }
}
