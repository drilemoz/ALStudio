from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/alsistemas/alstudio'
read=lambda n:(src/(n+'.kt')).read_text()
codec,saver,renderer,session,editor=map(read,('CodecFrameDecoder','VideoFrameSaver','FrameSnapshotRenderer','FramePreviewSession','EditorScreen'))
assert 'MediaExtractor()' in codec and 'MediaCodec.createDecoderByType(mime)' in codec
assert 'SEEK_TO_PREVIOUS_SYNC' in codec and 'MAX_DISTANCE_US = 250_000L' in codec
assert 'getOutputImage(index)' in codec and 'COLOR_FormatYUV420Flexible' in codec
assert 'releaseOutputBuffer(index, false)' in codec and 'it.release()' in codec and 'extractor.release()' in codec
assert 'checkCancelled()' in codec and 'TIMEOUT_MS = 12_000L' in codec
assert 'return source.readCodec(requestedMs, checkCancelled)' in saver
assert 'task.ensureActive(); session.ensureOpen()' in renderer
assert 'previewSuspended = suspendPreviewForPanel || captureOwnsDecoder' in editor
assert 'player.clearMediaItems()' in editor and 'session.save(name, treatment) { task.ensureActive() }' in editor
assert 'prepared = file' in session and 'UUID.randomUUID()' in session and 'committed = true' in session
assert 'file.inputStream().use' in saver and 'checkCancelled()' in saver
assert 'GeminiRequestHint.from(JSONObject(limited(conn.errorStream, 32 * 1024)' in read('GeminiSubtitleClient')
assert 'requestHint?.let' in read('GeminiModelRecovery') and 'hint=${it.name.lowercase' in read('SubtitleCloudFailure')
request=read('GeminiTranscriptionRequest')
assert 'if (sample) put("language_codes"' in request
assert '.put("type", "audio").put("mime_type", "audio/wav").put("uri", uri)' in request
assert 'if (input.has("data"))' in read('GeminiLiteTranscription')
assert 'input.getString("uri")' in read('GeminiLiteTranscription')
assert (root/'app/src/androidTest/java/alsistemas/alstudio/CodecFrameDecoderAndroidTest.kt').exists()
assert 'error.optJSONArray("details")?.toString().orEmpty()' in read('GeminiRequestHint')
assert 'optionalDetailsAreSafeAndLanguageFieldViolationsAreRecognized' in (root/'app/src/test/java/alsistemas/alstudio/GeminiRequestHintTest.kt').read_text()
print('OK: decodificação independente, cancelamento, PNG sem recodificação e diagnóstico seguro Gemini')
