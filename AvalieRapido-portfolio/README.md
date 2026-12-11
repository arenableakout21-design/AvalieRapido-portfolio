# AvalieRapido · AvalieAí

Protótipo Android em **Kotlin e Jetpack Compose** que transforma um link em cartão digital. O mesmo cartão aparece como **QR Code** e pode ser compartilhado por aproximação via **NFC** em um aparelho compatível.

![Identidade visual do AvalieAí](brand_kit/playstore_banner_1024x500.png)

## O que dá para testar

- Criar cartões, editar o link, escolher um tema e adicionar um logo.
- Gerar o QR Code do cartão ativo e conferir o link em outro celular.
- Apresentar o mesmo link por NFC usando Host Card Emulation (HCE).
- Usar o protótipo sem criar conta ou configurar um backend.

Para uma demo, crie um cartão chamado **Cartão demo** com o link de teste **https://example.com/**. Abra o cartão em tela cheia e vire para o lado do QR Code. Para o teste NFC, apresente a frente do cartão em um Android com NFC e HCE habilitados.

## Como compilar

Use JDK 17 ou 21 e Android SDK 36. O primeiro build precisa baixar dependências.

**Windows (PowerShell):**

~~~powershell
.\gradlew.bat testDebugUnitTest assembleDebug
~~~

**Linux/macOS:**

~~~bash
bash ./gradlew testDebugUnitTest assembleDebug
~~~

O APK de teste fica em `app/build/outputs/apk/debug/app-debug.apk`. O pacote desta demo é `com.avalieai.app.portfolio`.

O build padrão usa armazenamento local e não precisa de Firebase. Para testar o código de sincronização, registre o pacote desta demo em **um projeto Firebase próprio** e coloque o `google-services.json` em `app/`. Esse arquivo é ignorado pelo Git. As páginas em `public/` podem ser abertas localmente.

## About this prototype

AvalieRapido is a native Android prototype built with Kotlin and Jetpack Compose. It turns a web link into a digital card you can share via QR code or NFC. The portfolio build runs locally without an account or a configured backend.
