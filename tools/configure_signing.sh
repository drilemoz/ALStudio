#!/usr/bin/env bash
# Executar localmente; não é parte do CI. Nunca imprimir senhas.
set +x
set -euo pipefail
repo=drilemoz/ALStudio
store=${1:-}
[[ -n "$store" && -f "$store" ]] || { echo 'Uso: bash tools/configure_signing.sh /caminho/da/chave.p12' >&2; exit 1; }
for cmd in gh java base64; do
  command -v "$cmd" >/dev/null || { echo "Instale $cmd." >&2; exit 1; }
done
gh auth status >/dev/null
existing=$(gh secret list --repo "$repo" --json name --jq '.[].name')
for name in KEYSTORE_BASE64 KEYSTORE_PASSWORD KEY_ALIAS KEY_PASSWORD; do
  if grep -Fxq "$name" <<< "$existing"; then
    echo 'Já existem Secrets de assinatura. Complete manualmente sem substituir a chave existente.' >&2
    exit 1
  fi
done
read -r -p 'Alias da chave: ' KEY_ALIAS
read -rs -p 'Senha do keystore: ' KEYSTORE_PASSWORD; echo
read -rs -p 'Senha da chave: ' KEY_PASSWORD; echo
[[ -n "$KEY_ALIAS" && -n "$KEYSTORE_PASSWORD" && -n "$KEY_PASSWORD" ]] || { echo 'Nenhum campo pode ficar vazio.' >&2; exit 1; }
export KEYSTORE_PASSWORD KEY_PASSWORD KEY_ALIAS
root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
trap 'unset KEYSTORE_PASSWORD KEY_PASSWORD KEY_ALIAS' EXIT
if ! java "$root/ValidateSigningKey.java" "$store" >/dev/null 2>&1; then
  echo 'Chave ou credenciais inválidas. Nada foi enviado.' >&2; exit 1
fi
base64 < "$store" | tr -d '\r\n' | gh secret set KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$KEYSTORE_PASSWORD" | gh secret set KEYSTORE_PASSWORD --repo "$repo"
printf '%s' "$KEY_ALIAS" | gh secret set KEY_ALIAS --repo "$repo"
printf '%s' "$KEY_PASSWORD" | gh secret set KEY_PASSWORD --repo "$repo"
echo 'Secrets configurados. Execute o workflow Gerar APK ALStudio.'
