#!/usr/bin/env python3
"""Offline host smoke test for a trusted Sherpa Pocket model (not Android certification)."""
import argparse
import json
import shutil
import subprocess
import tempfile
import time
import wave
from array import array
from pathlib import Path
import sys

FILES = {'lm-flow': 'lm_flow.int8.onnx', 'lm-main': 'lm_main.int8.onnx',
         'encoder': 'encoder.onnx', 'text-conditioner': 'text_conditioner.onnx',
         'vocab-json': 'vocab.json', 'token-scores-json': 'token_scores.json'}
MAX_MODEL = 512 * 1024**2
MAX_WAV = 24 * 1024**2


def model_files(directory):
    files = {key: directory / name for key, name in FILES.items()}
    decoders = [directory / n for n in ('decoder.int8.onnx', 'decoder.onnx') if (directory / n).is_file()]
    if len(decoders) != 1:
        raise ValueError('Exatamente um decoder Sherpa é obrigatório.')
    files['decoder'] = decoders[0]
    if any(not p.is_file() or p.stat().st_size == 0 for p in files.values()):
        raise ValueError('Pacote Sherpa incompleto; não renomeie grafos de outro runtime.')
    if sum(p.stat().st_size for p in files.values()) > MAX_MODEL:
        raise ValueError('Modelo acima de 512 MiB.')
    for key in ('vocab-json', 'token-scores-json'):
        path = files[key]
        if path.stat().st_size > 2 * 1024**2:
            raise ValueError('Tokenizador acima do limite.')
        data = json.loads(path.read_text(encoding='utf-8'))
        if not isinstance(data, (list, dict)) or not data:
            raise ValueError('Tokenizador inválido.')
    return files


def wav_info(path, reference=False):
    if not path.is_file() or not 44 < path.stat().st_size <= MAX_WAV:
        raise ValueError('WAV ausente ou acima do limite.')
    with wave.open(str(path), 'rb') as audio:
        rate, channels, count = audio.getframerate(), audio.getnchannels(), audio.getnframes()
        if audio.getsampwidth() != 2 or channels not in (1, 2) or not 8000 <= rate <= 48000 or count <= 0:
            raise ValueError('WAV PCM16 inválido.')
        duration = count / rate
        if reference and not 3 <= duration <= 30:
            raise ValueError('Referência deve ter 3 a 30 segundos.')
        remaining = count
        peak = 0
        while remaining:
            frames = min(remaining, 4096)
            raw = audio.readframes(frames)
            if len(raw) != frames * channels * 2:
                raise ValueError('WAV truncado.')
            samples = array('h', raw)
            if sys.byteorder != 'little':
                samples.byteswap()
            peak = max(peak, max(map(abs, samples)))
            remaining -= frames
        if peak <= 32:
            raise ValueError('WAV sem sinal audível.')
    return {'sample_rate': rate, 'channels': channels, 'duration_s': round(duration, 3), 'peak_pcm16': peak}


def probe(engine, model, reference, text, output, timeout=180):
    if not text.strip() or len(text) > 400 or text.startswith('-'):
        raise ValueError('Use uma frase de 1 a 400 caracteres, sem hífen inicial.')
    if output.exists():
        raise ValueError('Saída já existe; não será sobrescrita.')
    files = model_files(model)
    wav_info(reference, reference=True)
    with tempfile.TemporaryDirectory(prefix='pocket-probe-') as tmp:
        result = Path(tmp) / 'probe.wav'
        command = [str(engine.resolve()), *[f'--pocket-{k}={p.resolve()}' for k, p in files.items()],
                   f'--reference-audio={reference.resolve()}', '--num-steps=5', '--num-threads=2',
                   f'--output-filename={result}', text]
        start = time.monotonic()
        run = subprocess.run(command, timeout=timeout, check=False, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        elapsed = time.monotonic() - start
        if run.returncode != 0:
            raise ValueError(f'Motor falhou (código {run.returncode}); confira a versão e os grafos ONNX.')
        info = wav_info(result)
        # Exclusive creation prevents overwriting an existing WAV even after inference.
        with output.open('xb') as dest:
            try:
                with result.open('rb') as src:
                    shutil.copyfileobj(src, dest)
            except BaseException:
                dest.close()
                output.unlink(missing_ok=True)
                raise
    return {**info, 'generation_s': round(elapsed, 3), 'rtf': round(elapsed / info['duration_s'], 3) if info['duration_s'] else None,
            'scope': 'host_only', 'language_and_voice_quality': 'manual_review_required', 'android_verified': False}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--engine', type=Path, required=True, help='Executável Sherpa confiável, idealmente 2.0.1.')
    parser.add_argument('--model', type=Path, required=True)
    parser.add_argument('--reference', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--text', default='Olá! Este é um teste de voz em português brasileiro.')
    parser.add_argument('--consent', action='store_true', help='Confirma autorização de uso da voz.')
    args = parser.parse_args()
    if not args.consent:
        parser.error('Confirme autorização da referência com --consent.')
    try:
        print(json.dumps(probe(args.engine, args.model, args.reference, args.text, args.output), ensure_ascii=False, indent=2))
    except (OSError, ValueError, wave.Error, EOFError, subprocess.TimeoutExpired) as exc:
        parser.exit(1, f'Falha: {exc}\n')


if __name__ == '__main__':
    main()
