# Refatoração — Achadinhos Incríveis 13.0

## Arquitetura

```
br.com.encontreinashopee
├── AchadinhosApplication / MainActivity
├── core/            analytics, preferências, utilidades e design system (tema + componentes)
├── data/            API Retrofit, DTOs, mappers e repositórios
├── domain/          modelos, contratos de repositório e casos de uso
├── feature/         onboarding, offers e coupons (Screen + ViewModel + UiState)
├── navigation/      rotas tipadas, NavHost e barra de abas flutuante
├── messaging/       Firebase Cloud Messaging
└── di/              módulos do Koin
```

Fluxo: Tela → ViewModel (StateFlow de UiState) → UseCase → Repository → API.

## O que mudou

- Build: Kotlin 2.1, version catalog (`gradle/libs.versions.toml`), Firebase BoM,
  compileSdk/targetSdk 36, Java 17 e R8 ligado no release.
- Removidos: KSP/Moshi, accompanist, ExoPlayer, YouTube player, Firestore, Storage e
  o código das pastas antigas (`intent`, `model`, `repository`, `retrofit`, `state`,
  `track`, `ui`, `util`, `view`, `viewmodel`), além de imagens e sons sem uso.
- Telas: grade de ofertas com busca, cupons em formato de ticket, puxar para atualizar,
  estados de carregamento/erro/vazio, barra de abas flutuante e anúncios intercalados.
- Cupons só de link (código `-` no JSON) mostram o botão "Ver cupons".
- Notificações: canal próprio, ícone monocromático e campo `url` no push para abrir a oferta.

## Para rodar

1. Gradle JDK: **jbr-21** (Settings → Build Tools → Gradle). O Gradle 8.13 não roda com Java 25.
2. Sync Project with Gradle Files.
3. Testes: `./gradlew testDebugUnitTest`.
4. Antes de publicar, teste um build de release no aparelho (R8 ligado).
