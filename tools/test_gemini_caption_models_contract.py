#!/usr/bin/env python3
"""Contrato estático: consulta de modelos e geração sob consentimento; não faz requisições."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = root/'app/src/main/java/alsistemas/alstudio'
client = (source/'GeminiVideoCaptionClient.kt').read_text()
model = (source/'GeminiCaptionModelPolicy.kt').read_text()
ui = (source/'VideoSavedDialog.kt').read_text()
policy = (source/'VideoCaptionPolicy.kt').read_text()
assert 'v1beta/models?pageSize=100' in client and 'nextPageToken' in client
assert 'supportedGenerationMethods' in client and 'generateContent' in model
assert 'responseJsonSchema' in client and 'responseMimeType' in client
assert 'minItems", 5' in client and 'maxItems", 5' in client
assert 'MAX_CHARACTERS = 100' in policy and 'words.size == 5' in policy
assert 'GeminiCaptionModelPolicy.validId(model)' in client
assert '"x-goog-api-key"' in client and 'readTextLimited' in client
assert 'http.errorStream' in client and 'messageForStatus' in client
assert 'generator.listModels(key)' in ui and 'selectedModel' in ui
assert 'generator.generate(key, contextToSend, selectedModel)' in ui
assert 'showGeminiConsent = true' in ui and 'Autorizar geração' in ui
assert 'GeminiCredentialStore(context).read()' in ui
assert 'putString("model",' in ui and 'MODE_PRIVATE' in ui
assert 'no MP4' not in client # nenhuma mídia é enviada ou anexada
assert '"video/mp4"' not in client and 'multipart' not in client.lower()
assert 'Thread.sleep(' not in client
# Não procurar palavras soltas em comentários: a política deve verificar o fluxo executável.
# O transporte de estratégia é intencionalmente de uma única tentativa.
# A recuperação controlada de descrição/voz é coberta pelo contrato 311.
strategy = client.split('suspend fun generateChannelStrategy', 1)[1].split('/** Estúdio de Voz', 1)[0]
assert strategy.count('requestJsonOnce(') == 1
assert all(token not in strategy for token in ('generateRecovering(', 'requestJson(', 'failover.', 'GeminiModelRecovery', 'repeat(', 'while (', 'delay('))
transport = client.split('private suspend fun requestJsonOnce(', 1)[1].split('private fun java.io.Reader', 1)[0]
assert transport.count('openConnection()') == 1 and transport.count('http.responseCode') == 1
assert all(token not in transport for token in ('requestJsonOnce(', 'generateRecovering(', 'repeat(', 'while (', 'delay('))

assert (root/'app/src/test/java/alsistemas/alstudio/GeminiCaptionModelPolicyTest.kt').exists()
print('OK: modelos sob demanda, JSON com schema, cinco hashtags, 100 caracteres e consentimento')
