package alsistemas.uaicortes.music

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.MessageDigest

/** Conservative non-fragmented MP4/M4A editor. Never moves media data or rewrites sample offsets. */
internal object M4aTags {
    private const val LIMIT = 16 * 1024 * 1024
    private val charset = Charsets.ISO_8859_1
    private data class Box(val type: String, val raw: ByteArray) { val payload get() = raw.copyOfRange(8, raw.size) }
    private fun int(n: Int) = ByteBuffer.allocate(4).putInt(n).array()
    private fun uint(b: ByteArray, pos: Int = 0) = ByteBuffer.wrap(b, pos, 4).int.toLong() and 0xffffffffL
    private fun type(b: ByteArray, pos: Int = 4) = String(b, pos, 4, charset)
    private fun box(t: String, p: ByteArray): ByteArray {
        require(t.toByteArray(charset).size == 4 && p.size <= LIMIT - 8) { "Átomo M4A excede o limite" }
        return int(p.size + 8) + t.toByteArray(charset) + p
    }
    private fun join(parts: List<ByteArray>): ByteArray {
        require(parts.sumOf { it.size.toLong() } <= LIMIT) { "Metadados M4A excedem 16 MiB" }
        return ByteArrayOutputStream().apply { parts.forEach { write(it) } }.toByteArray()
    }
    private fun boxes(p: ByteArray): List<Box> {
        val result = mutableListOf<Box>(); var at = 0
        while (at < p.size) {
            require(p.size - at >= 8 && result.size < 100_000) { "Estrutura M4A inválida" }
            val n = uint(p, at)
            require(n in 8..(p.size - at).toLong()) { "Átomo interno M4A inválido ou não suportado" }
            val raw = p.copyOfRange(at, at + n.toInt()); result += Box(type(raw), raw); at += n.toInt()
        }
        return result
    }
    private fun moovParts(raw: ByteArray): List<Box> {
        require(raw.size in 8..LIMIT && uint(raw) == raw.size.toLong() && type(raw) == "moov") { "Cabeçalho M4A inválido" }
        val parts = boxes(raw.copyOfRange(8, raw.size))
        require(parts.count { it.type == "mvhd" } == 1 && parts.any { it.type == "trak" } && parts.count { it.type == "udta" } <= 1 && parts.all { it.type in setOf("mvhd","trak","udta","free","skip","iods") }) { "Estrutura moov não suportada" }
        return parts
    }
    fun validSnapshot(raw: ByteArray): Boolean = runCatching { moovParts(raw); true }.getOrDefault(false)
    private fun item(t: String, kind: Int, value: ByteArray) = box(t, box("data", int(kind) + int(0) + value))
    private fun edit(raw: ByteArray, patch: TagPatch, cover: ByteArray?): ByteArray {
        val parts = moovParts(raw)
        val udta = parts.singleOrNull { it.type == "udta" }?.let { boxes(it.payload) }.orEmpty()
        require(udta.count { it.type == "meta" } <= 1) { "Metadados M4A ambíguos" }
        val meta = udta.singleOrNull { it.type == "meta" }
        val children = if (meta == null) emptyList() else {
            val p = meta.payload
            require(p.size >= 4 && p.copyOfRange(0,4).all { it == 0.toByte() }) { "Meta M4A não suportado" }
            boxes(p.copyOfRange(4,p.size))
        }
        require(children.count { it.type == "ilst" } <= 1 && children.count { it.type == "hdlr" } <= 1 && children.all { it.type in setOf("hdlr","ilst","free","skip") }) { "Metadados não iTunes ou estrutura desconhecida" }
        val handler = children.singleOrNull { it.type == "hdlr" }
        if (handler != null) require(handler.payload.size >= 24 && type(handler.payload,8) == "mdir") { "Somente tags iTunes são suportadas" }
        val old = children.singleOrNull { it.type == "ilst" }?.let { boxes(it.payload) }.orEmpty()
        val fields = linkedMapOf("©nam" to patch.title,"©ART" to patch.artist,"©alb" to patch.album,"©day" to patch.year,"©gen" to patch.genre).filterValues { it.isNotBlank() }
        val replaced = fields.keys.toMutableSet()
        if (patch.genre.isNotBlank()) replaced += "gnre"
        if (patch.track.isNotBlank()) replaced += "trkn"
        if (patch.coverAction != CoverAction.KEEP) replaced += "covr"
        val items = old.filter { it.type !in replaced }.map { it.raw }.toMutableList()
        fields.forEach { (k,v) -> items += item(k,1,v.toByteArray(Charsets.UTF_8)) }
        if (patch.track.isNotBlank()) {
            val n = patch.track.split('/').map { it.toInt() }; require(n.all { it in 1..65535 }) { "Faixa M4A deve ser menor que 65536" }
            val value = ByteBuffer.allocate(8).putShort(0).putShort(n[0].toShort()).putShort((n.getOrNull(1) ?: 0).toShort()).putShort(0).array()
            items += item("trkn",0,value)
        }
        if (cover != null) items += item("covr",if (CoverFormat.mime(cover) == "image/jpeg") 13 else 14,cover)
        val hdlr = handler?.raw ?: box("hdlr", ByteArray(8) + "mdir".toByteArray(charset) + "appl".toByteArray(charset) + ByteArray(9))
        val newMeta = box("meta", ByteArray(4) + join(listOf(hdlr) + children.filter { it.type !in setOf("hdlr","ilst") }.map { it.raw } + box("ilst",join(items))))
        val newUdta = box("udta",join(udta.filter { it.type != "meta" }.map { it.raw } + newMeta))
        return box("moov",join(parts.filter { it.type != "udta" }.map { it.raw } + newUdta))
    }
    private fun stream(input: InputStream, output: OutputStream?, patch: TagPatch?, cover: ByteArray?, restore: TagBackup.Snapshot?, check: () -> Unit, progress: (Long) -> Unit): TagBackup.Snapshot {
        val data = DataInputStream(input); val digest = MessageDigest.getInstance("SHA-256"); val buffer = ByteArray(128*1024); val structure = MessageDigest.getInstance("SHA-256")
        var pos = 0L; var original: ByteArray? = null; var edited: ByteArray? = null; var pending = 0; var ftyp = false; var mdat = false
        while (true) {
            check(); val first = data.read(); if (first < 0) break
            val header = ByteArray(8); header[0] = first.toByte(); data.readFully(header,1,7)
            val t = type(header); val size = uint(header)
            require(size >= 8 && t in setOf("ftyp","mdat","moov","free","skip","wide")) { "Átomo M4A não suportado: $t (fragmentado, tamanho estendido ou inválido)" }
            if (pending > 0 && output != null) {
                output.write(int(pending)); output.write("free".toByteArray(charset)); buffer.fill(0)
                var left = pending - 8; while (left > 0) { check(); val n = minOf(left,buffer.size); output.write(buffer,0,n); left -= n }; pending = 0
            }
            if (t == "moov") {
                require(original == null && size <= LIMIT) { "moov duplicado ou muito grande" }
                val raw = ByteArray(size.toInt()); header.copyInto(raw); data.readFully(raw,8,raw.size-8)
                val parts = moovParts(raw); original = raw
                // Bind the unchanged movie structure, including sample tables and chunk offsets.
                parts.filter { it.type != "udta" }.forEach { structure.update(it.raw) }
                edited = when { restore != null -> { val old = moovParts(restore.header).filter { it.type != "udta" }; val now = parts.filter { it.type != "udta" }; require(old.size == now.size && old.zip(now).all { (a,b) -> a.raw.contentEquals(b.raw) }) { "Estrutura original do backup divergente" }; restore.header }; patch != null -> edit(raw,patch,cover); else -> null }
                pending = raw.size; pos += size; progress(pos)
            } else {
                if (t == "ftyp") { require(!ftyp && pos == 0L && size >= 16); ftyp = true }
                if (t == "mdat") mdat = true
                val bound = t == "ftyp" || t == "mdat"
                if (bound) { digest.update(ByteBuffer.allocate(8).putLong(pos).array()); digest.update(header) }
                output?.write(header); var left = size - 8; pos += 8
                while (left > 0) { check(); val n = minOf(left,buffer.size.toLong()).toInt(); data.readFully(buffer,0,n); if (bound) digest.update(buffer,0,n); output?.write(buffer,0,n); left -= n; pos += n; progress(pos) }
            }
        }
        require(ftyp && mdat && original != null) { "M4A incompleto" }
        digest.update(structure.digest()); val body = digest.digest()
        if (restore != null) require(MessageDigest.isEqual(body,restore.bodyHash)) { "Áudio ou estrutura M4A alterados" }
        if (output != null) { output.write(requireNotNull(edited)); output.flush() }
        return TagBackup.Snapshot(original,body)
    }
    fun capture(input: InputStream, check: () -> Unit = {}, progress: (Long) -> Unit = {}) = stream(input,null,null,null,null,check,progress)
    fun rewrite(input: InputStream, output: OutputStream, patch: TagPatch, check: () -> Unit = {}, cover: ByteArray? = null, progress: (Long) -> Unit = {}) {
        patch.validate(); require((patch.coverAction == CoverAction.REPLACE) == (cover != null)); require(patch.values().isNotEmpty() || patch.coverAction != CoverAction.KEEP)
        stream(input,output,patch,cover,null,check,progress)
    }
    fun restore(input: InputStream, output: OutputStream, snapshot: TagBackup.Snapshot, check: () -> Unit = {}, progress: (Long) -> Unit = {}) { stream(input,output,null,null,snapshot,check,progress) }
}
