# Assinatura persistente do ALStudio

No workflow 2 os quatro valores de assinatura estavam vazios. A compilação não foi executada. A publicação oficial exige a mesma chave privada em todas as versões; não use uma chave debug temporária como substituição.

1. Abra https://github.com/drilemoz/ALStudio/settings/secrets/actions.
2. Em **New repository secret**, cadastre `KEYSTORE_BASE64` (arquivo da chave codificado em Base64), `KEYSTORE_PASSWORD` (senha do arquivo), `KEY_ALIAS` (alias da chave) e `KEY_PASSWORD` (senha da chave).
3. Use a chave original, se já houver APKs ALStudio instalados que devam ser atualizados. Os valores existentes em outro repositório não são copiados automaticamente e não podem ser lidos pela interface de Secrets. Recupere-os de seu backup privado.
4. Execute novamente o workflow **Gerar APK ALStudio**. Os quatro valores serão verificados antes do SDK.

## Se ainda não existir uma chave

Em um computador com Java 17 e GitHub CLI (`gh`) autenticada, crie uma chave nova **uma única vez**, fora do repositório:

```bash
mkdir -p "$HOME/.alstudio-signing"
chmod 700 "$HOME/.alstudio-signing"
keytool -genkeypair -storetype PKCS12 -keystore "$HOME/.alstudio-signing/alstudio-release.p12" -alias alstudio -keyalg RSA -keysize 3072 -validity 10000
chmod 600 "$HOME/.alstudio-signing/alstudio-release.p12"
```

O `keytool` solicita a senha e os dados do certificado. Com PKCS12, use a mesma senha para o arquivo e a chave. Guarde o arquivo e a senha em backup privado. Se o arquivo já existir, não o substitua nem gere outra chave.

Para cadastrar os Secrets sem colocar senhas na linha de comando, execute:

```bash
bash tools/configure_signing.sh "$HOME/.alstudio-signing/alstudio-release.p12"
```

O auxiliar exige acesso administrativo ao repositório, verifica a chave e recusa sobrescrever Secrets de assinatura existentes. Se a configuração estiver parcialmente preenchida, complete manualmente na página de Secrets. Também é possível cadastrar os quatro Secrets diretamente pela interface do GitHub. Nunca envie a chave ou senhas para o repositório, logs ou chats.
