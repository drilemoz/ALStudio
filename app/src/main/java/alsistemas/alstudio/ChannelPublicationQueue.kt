package alsistemas.alstudio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Only user-entered drafts and local attempt state. No URI grants, tokens, session URLs or API data. */
internal data class QueuedChannelDraft(val id: String, val draft: ChannelVideoUploadDraft, val fileHint: String, val state: String)
internal class ChannelPublicationQueue(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("channel_publication_queue_v1", Context.MODE_PRIVATE)
    private fun key(account: String, channel: String): String {
        require(account.isNotBlank() && YouTubeVideoRules.validChannel(channel))
        return "$account:$channel"
    }
    fun load(account: String, channel: String): List<QueuedChannelDraft> = synchronized(lock) {
        val array = JSONArray(prefs.getString(key(account, channel), "[]") ?: "[]")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            QueuedChannelDraft(item.getString("id"), ChannelVideoUploadDraft(item.getString("title"), item.getString("description"),
                item.getString("hashtags"), item.getString("visibility"), item.getBoolean("kids"), item.getBoolean("synthetic"),
                item.optString("publishAt").takeIf { it.isNotBlank() }), item.optString("fileHint"), item.getString("state"))
        }
    }
    private fun write(account: String, channel: String, rows: List<QueuedChannelDraft>) {
        val array = JSONArray()
        rows.forEach { row ->
            val d = row.draft
            array.put(JSONObject().put("id", row.id).put("title", d.title).put("description", d.description)
                .put("hashtags", d.hashtags).put("visibility", d.visibility).put("kids", d.kids).put("synthetic", d.synthetic)
                .put("publishAt", d.publishAt ?: "").put("fileHint", row.fileHint).put("state", row.state))
        }
        check(prefs.edit().putString(key(account, channel), array.toString()).commit()) { "Não foi possível salvar a fila." }
    }
    fun save(account: String, channel: String, id: String?, draft: ChannelVideoUploadDraft, hint: String): String = synchronized(lock) {
        require(draft.valid())
        val rows = load(account, channel)
        val existing = rows.firstOrNull { it.id == id }
        if (id != null) check(existing?.state == "pending") else check(rows.size < 30) { "Limite de 30 rascunhos. Remova um item." }
        val row = QueuedChannelDraft(id ?: UUID.randomUUID().toString(), draft, hint.take(200), "pending")
        write(account, channel, if (id == null) rows + row else rows.map { if (it.id == id) row else it })
        row.id
    }
    fun begin(account: String, channel: String, id: String, draft: ChannelVideoUploadDraft, hint: String) = synchronized(lock) {
        require(draft.valid())
        val rows = load(account, channel)
        check(rows.any { it.id == id && it.state == "pending" }) { "Rascunho já utilizado." }
        write(account, channel, rows.map { if (it.id == id) it.copy(draft = draft, fileHint = hint.take(200), state = "uncertain") else it })
    }
    fun accepted(account: String, channel: String, id: String) = synchronized(lock) {
        val rows = load(account, channel)
        check(rows.any { it.id == id && it.state == "uncertain" })
        write(account, channel, rows.map { if (it.id == id) it.copy(state = "accepted") else it })
    }
    fun remove(account: String, channel: String, id: String) = synchronized(lock) {
        write(account, channel, load(account, channel).filterNot { it.id == id })
    }
    private companion object { val lock = Any() }
}
