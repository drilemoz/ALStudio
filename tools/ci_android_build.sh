#!/usr/bin/env bash
# Isola as etapas Debug e Release para liberar o heap entre compilações.
set -euo pipefail
memory_kib=$(awk '/^MemTotal:/ {print $2; exit}' /proc/meminfo)
# Em containers, respeitar também o limite de memória do cgroup v2/v1.
for limit_path in /sys/fs/cgroup/memory.max /sys/fs/cgroup/memory/memory.limit_in_bytes; do
    if [[ -r "$limit_path" ]]; then
        limit=$(cat "$limit_path")
        if [[ "$limit" =~ ^[0-9]+$ ]] && (( limit / 1024 < memory_kib )); then
            memory_kib=$((limit / 1024))
        fi
    fi
done
heap=5g
if (( memory_kib >= 12 * 1024 * 1024 )); then
    heap=8g
fi
# O runner normal deve ter espaço para o heap e o restante do sistema.
if (( memory_kib < 6 * 1024 * 1024 )); then
    echo '::error::Runner com menos de 6 GiB de RAM: use um runner com mais memória.'
    exit 1
fi
printf 'Memória total/limite: %s MiB; heap Gradle/Kotlin: %s; workers: 1\n' "$((memory_kib / 1024))" "$heap"
args=(--no-daemon --no-parallel --max-workers=1 "-Dorg.gradle.jvmargs=-Xmx${heap} -Dfile.encoding=UTF-8" -Pkotlin.compiler.execution.strategy=in-process)
gradle "${args[@]}" :subtitle-core:test :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug
gradle "${args[@]}" :app:assembleRelease
