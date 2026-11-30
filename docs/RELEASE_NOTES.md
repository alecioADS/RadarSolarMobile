Entrega acadêmica do Radar Solar 1.0, Android nativo em Kotlin, Jetpack Compose e Material 3.

Anexos: relatório técnico ilustrado em PDF, projeto portável para Android Studio em ZIP e APK de debug. O APK da release é compilado pelo GitHub Actions a partir do commit apontado pela tag. A assinatura de debug da CI pode diferir da assinatura do APK local; ambos usam o mesmo código documentado.

Inclui sete telas, autenticação local, Room por conta, integração NASA/NOAA e enciclopédia offline. As evidências usam dados de demonstração e boletins reais preservados em cache histórico. As falhas de acesso às fontes observadas no emulador estão descritas no relatório. A consulta online das imagens NASA não foi comprovada na sessão de captura.

Requer Android 8.0/API 26 ou superior. Abrir o ZIP no Android Studio, usar JDK 21 e SDK 35 e executar `./gradlew assembleDebug testDebugUnitTest`. Primeiro build e consultas remotas exigem internet; leitura do catálogo e de registros persistidos funciona localmente.
