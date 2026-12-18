<p align="center">
  <img src="app/src/main/res/drawable/icon.png" width="120" alt="Achadinhos Incríveis" />
</p>

<h1 align="center">Achadinhos Incríveis</h1>

<p align="center">
  App Android de ofertas e cupons de desconto da Shopee, selecionados todos os dias.
</p>

---

## Sobre

O **Achadinhos Incríveis** (`br.com.encontreinashopee`) mostra uma vitrine de produtos da Shopee
com preço e link de afiliado, além de uma lista de cupons de desconto prontos para copiar.
O conteúdo não fica no app: ele vem de dois arquivos JSON publicados no repositório
[encontreinashopeeoffers](https://github.com/ferfilho1310/encontreinashopeeoffers), então dá para
atualizar as ofertas sem publicar uma nova versão na Play Store.

### Funcionalidades

- **Ofertas** em grade, com imagem, título, preço e botão para abrir na Shopee (app ou navegador).
- **Busca** que ignora maiúsculas e acentos.
- **Cupons** em formato de ticket: o botão copia o código e abre a Shopee. Cupons sem código
  (marcados com `-` no JSON) mostram "Ver cupons" e só abrem o link.
- **Puxar para atualizar** nas duas telas.
- **Estados de carregamento, vazio e erro**, com esqueleto animado e botão "Tentar novamente".
- **Barra de abas flutuante**, com o conteúdo passando por baixo.
- **Anúncios AdMob intercalados** nas listas (a cada 6 ofertas e a cada 5 cupons).
- **Notificações push** (Firebase Cloud Messaging). Um campo `url` nos dados do push abre a oferta direto.
- **Tema claro e escuro** com as cores da marca, tela de abertura nativa e onboarding no primeiro acesso.

## Tecnologias

| Área | Biblioteca |
|---|---|
| Linguagem | Kotlin 2.1 (Java 17) |
| Interface | Jetpack Compose + Material 3 (BoM 2025.06) |
| Navegação | Navigation Compose 2.8 com rotas tipadas (kotlinx.serialization) |
| Injeção de dependência | Koin 3.5 |
| Rede | Retrofit 2.11 + OkHttp + Gson |
| Imagens e animações | Coil 2.7, Lottie 6.6 |
| Firebase | Analytics, Crashlytics, Cloud Messaging, Remote Config, In-App Messaging (BoM 33) |
| Anúncios | Google Mobile Ads (AdMob) 24 |
| Testes | JUnit 4 + kotlinx-coroutines-test |

SDK mínimo 24 (Android 7.0), compileSdk e targetSdk 36. As versões ficam centralizadas em
[`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Arquitetura

Arquitetura em camadas, com fluxo de dados em uma direção:

```
Tela (Compose) → ViewModel (StateFlow<UiState>) → UseCase → Repository → API (Retrofit)
```

```
app/src/main/java/br/com/encontreinashopee
├── AchadinhosApplication.kt   inicia Koin, canal de notificações e AdMob
├── MainActivity.kt            splash, edge-to-edge e links vindos de notificações
├── core/
│   ├── analytics/             AnalyticsTracker (Firebase)
│   ├── common/                UiError, suspendRunCatching
│   ├── designsystem/          tema (cores, tipografia, formas) e componentes reutilizáveis
│   ├── preferences/           preferências locais (onboarding visto)
│   └── util/                  abertura de links externos
├── data/
│   ├── remote/                AchadinhosApi e DTOs
│   ├── mapper/                DTO → modelo de domínio
│   └── repository/            implementações dos repositórios
├── domain/
│   ├── model/                 Offer, Coupon
│   ├── repository/            contratos
│   └── usecase/               GetOffersUseCase, GetCouponsUseCase
├── feature/
│   ├── onboarding/
│   ├── offers/                tela, ViewModel, UiState e componentes
│   └── coupons/
├── navigation/                rotas, NavHost e barra de abas flutuante
├── messaging/                 serviço do Firebase Cloud Messaging
└── di/                        módulos do Koin
```

- **`domain`** não depende de Android nem de bibliotecas de rede.
- **`data`** converte os JSONs (campos opcionais, editados à mão) em modelos válidos e descarta
  itens sem os dados mínimos.
- **`feature`** separa cada tela em uma função `Route`, que conecta o ViewModel, e uma `Screen`
  sem estado, que recebe `UiState` e callbacks e tem `@Preview`.

## Fonte de dados

O app lê dois arquivos de `https://raw.githubusercontent.com/ferfilho1310/encontreinashopeeoffers/main/`:

**`offers.json`**

```json
{
  "id": 41,
  "offerImage": "https://cdn.jsdelivr.net/gh/ferfilho1310/encontreinashopeeoffers@<commit>/images/<hash>.webp",
  "offerTitle": "Nome do produto",
  "urlOffer": "https://s.shopee.com.br/XXXXXXXX",
  "offerPrice": "R$ 30,55"
}
```

**`cupons.json`**

```json
{
  "id": "12",
  "title": "R$15 OFF em compras acima de R$75",
  "cupom": "CODIGO",
  "imageCupom": "https://cdn.jsdelivr.net/gh/...",
  "linkCupom": "https://s.shopee.com.br/XXXXXXXX"
}
```

O app mostra os itens do maior `id` para o menor e ignora `id`s repetidos. As imagens ficam no
próprio repositório de dados e são servidas pelo jsDelivr. As Actions desse repositório criam ofertas
a partir de links de afiliado, hospedam as imagens e verificam os links toda semana
(veja o `OFERTAS.md` de lá).

## Como rodar

1. Instale o **Android Studio** (versão recente) e clone o projeto:
   ```bash
   git clone https://github.com/ferfilho1310/encontreinashopee.git
   ```
2. Em **Settings → Build, Execution, Deployment → Build Tools → Gradle**, use o **Gradle JDK jbr-21**.
   O Gradle 8.13 do projeto não roda com Java 25.
3. Coloque o `google-services.json` do projeto Firebase em `app/` (já incluído neste repositório).
4. Clique em **Sync Project with Gradle Files** e rode o app num emulador ou aparelho.

### Testes

```bash
./gradlew testDebugUnitTest
```

Os testes cobrem os ViewModels de ofertas e cupons (carregamento, erro, atualização, busca e analytics)
e os mappers dos JSONs.

### Build de release

```bash
./gradlew bundleRelease
```

O release usa **R8** (minificação e remoção de recursos sem uso). As regras ficam em
[`app/proguard-rules.pro`](app/proguard-rules.pro). Teste o release num aparelho antes de publicar.

## Notificações

Envie pelo console do Firebase (Cloud Messaging) com título e texto. Para abrir uma oferta ao tocar,
inclua em **Dados personalizados** a chave `url` com o link de afiliado.

## Configuração de anúncios

O App ID e o bloco de anúncio do AdMob ficam em `AndroidManifest.xml` e em
`core/designsystem/component/AdBanner.kt` (`AdUnits.BANNER`). Os intervalos dos anúncios nas listas
são as constantes `AD_INTERVAL_OFFERS` e `AD_INTERVAL_COUPONS`, no mesmo arquivo.
