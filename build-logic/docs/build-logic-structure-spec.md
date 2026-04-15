# Спецификация структуры `build-logic`

## 1. Назначение документа

Этот документ фиксирует целевую структуру каталога `build-logic` в репозитории `kotlin-architecture-kit` и задаёт для неё единые правила.

Документ описывает:

- назначение каждой директории;
- краткое назначение каждого файла;
- границы ответственности каждого слоя;
- что соответствующая директория или файл **должны** делать;
- что соответствующая директория или файл **не должны** делать;
- как использовать эту структуру как переносимый шаблон для будущих проектов.

Документ исходит из следующей архитектурной идеи:

- репозиторий `kotlin-architecture-kit` — это **container repository / kit repository**;
- каталог `build-logic` — это **самостоятельная reusable Gradle build-logic сборка**;
- `build-logic` должен быть пригоден для повторного использования в разных Android/Kotlin проектах;
- `build-logic` не должен быть жёстко привязан к конкретному продукту, домену, namespace, `applicationId` или конкретному UI/data stack, если это не вынесено в отдельные опциональные слои.

---

## 2. Архитектурная роль `build-logic`

### 2.1. Что такое `build-logic`

`build-logic` — это отдельная сборка, содержащая:

- precompiled script plugins;
- внутренние Kotlin helper-классы и convention utilities;
- reusable build policies;
- функциональные и unit-тесты build logic;
- шаблоны и служебные ресурсы для генерации и проверки структуры.

### 2.2. Что `build-logic` должен делать

`build-logic` **должен**:

- задавать единый стандарт сборки для модулей;
- централизовать build policy;
- устранять copy-paste в `build.gradle.kts` модулей;
- поставлять reusable convention plugins;
- предоставлять безопасные и проверяемые defaults;
- разделять базовую и опциональную сборочную функциональность;
- быть пригодным для тестирования как отдельный артефакт;
- быть достаточно общим, чтобы использоваться в будущих проектах как шаблон.

### 2.3. Что `build-logic` не должен делать

`build-logic` **не должен**:

- содержать бизнес-логику приложения;
- содержать runtime-код приложения;
- быть жёстко привязан к одному домену или одному бренду;
- зашивать продуктовые `namespace`, `applicationId`, `versionName`, `versionCode`, URL, backend endpoints и т.п.;
- смешивать обязательные и опциональные зависимости;
- навязывать feature-specific стек в базовых плагинах;
- заменять собой документацию верхнего уровня всего `kotlin-architecture-kit`.

### 2.4. Базовые принципы проектирования

Структура построена на следующих принципах:

1. **Ядро отдельно, опции отдельно.**
   Базовые Android/Kotlin plugins должны быть узкими и минимальными. Compose, Hilt, Room, публикация, quality tooling и иные расширения должны жить в отдельных capability-layer plugins.

2. **Precompiled script plugins отдельно от внутренней реализации.**
   Файлы `*.gradle.kts` — это внешний слой plugin entrypoints.
   Пакет `buildlogic/**` — внутренняя реализация.

3. **Тестируемость обязательна.**
   Любая критичная логика должна быть проверяема через `src/test` и `src/functionalTest`.

4. **Шаблонность.**
   Структура должна служить не только для текущего проекта, но и как reusable reference implementation.

---

## 3. Верхний уровень `build-logic`

```text
build-logic/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
├── docs/
├── scripts/
├── src/
└── wrapper/
```

### 3.1. `README.md`

**Назначение:**
Главная точка входа в `build-logic` для разработчика.

**Должен содержать:**

- краткое объяснение, что такое `build-logic`;
- как подключать его к проекту;
- какие plugin IDs предоставляет сборка;
- как запускать тесты;
- как читать документацию;
- какие слои считаются стабильными, а какие экспериментальными.

**Не должен содержать:**

- детальную пофайловую документацию всей структуры;
- длинные design notes, которые логичнее вынести в `docs/`;
- скрытые или непроверенные инструкции.

### 3.2. `build.gradle.kts`

**Назначение:**
Корневой build script самой сборки `build-logic`.

**Должен делать:**

- включать `kotlin-dsl`;
- объявлять plugin marker dependencies, которые реально используются precompiled script plugins;
- подключать нужные tool/test dependencies;
- регистрировать source sets и test suites для unit/functional tests;
- задавать общую политику сборки самого `build-logic`.

**Не должен делать:**

- содержать продуктовые зависимости конкретного приложения;
- содержать лишние plugin marker dependencies "на будущее", если им не соответствует реальный plugin;
- превращаться в место, где живёт вся логика плагинов.

### 3.3. `settings.gradle.kts`

**Назначение:**
Настройки самой сборки `build-logic`.

**Должен делать:**

- задавать `rootProject.name`;
- централизованно подключать repositories;
- импортировать version catalog;
- контролировать dependency resolution policy.

**Не должен делать:**

- включать модули прикладного проекта;
- содержать продуктовый layout основного репозитория;
- смешивать настройки `build-logic` и настройки потребляющего проекта.

### 3.4. `gradle.properties`

**Назначение:**
Локальные свойства Gradle для самой сборки `build-logic`.

**Должен содержать:**

- безопасные default-флаги;
- свойства производительности Gradle;
- общие флаги для тестов или experimental mode, если это оправдано.

**Не должен содержать:**

- секреты;
- продуктовые подписи;
- CI-specific секретные ключи;
- то, что лучше вычислять из окружения.

### 3.5. `.gitignore`

**Назначение:**
Исключение generated output и локального шума.

**Должен покрывать:**

- `.gradle/`
- `build/`
- `.kotlin/`
- IDE-артефакты
- временные test fixtures output

**Не должен:**

- скрывать исходники;
- скрывать шаблоны, ресурсы и тестовые фикстуры, которые являются source of truth.

---

## 4. Директория `docs/`

```text
docs/
├── architecture.md
├── plugin-catalog.md
├── testing.md
├── versioning-policy.md
├── repositories-policy.md
└── migration-notes.md
```

### 4.1. Назначение директории

`docs/` содержит **человеко-читаемую документацию самого `build-logic`**.

### 4.2. Что директория должна делать

- документировать архитектуру и принципы сборки;
- документировать набор plugin’ов;
- документировать правила обновления и миграции;
- фиксировать policy-решения;
- помогать будущему пользователю template/kit быстро понять структуру.

### 4.3. Что директория не должна делать

- дублировать README слово в слово;
- быть местом хранения случайных заметок;
- содержать документацию всего `kotlin-architecture-kit` целиком;
- хранить runtime developer docs приложения.

### 4.4. Файлы директории

#### `architecture.md`
**Краткое назначение:**
Архитектурное описание `build-logic`: слои, направления зависимостей, виды plugin’ов, общие правила расширения.

#### `plugin-catalog.md`
**Краткое назначение:**
Каталог предоставляемых plugin IDs, их назначение, состав, зависимости, target use-cases.

#### `testing.md`
**Краткое назначение:**
Правила тестирования `build-logic`: unit tests, functional tests, fixture-проекты, smoke tests, регрессии.

#### `versioning-policy.md`
**Краткое назначение:**
Правила версионирования самого `build-logic` и связанных policy-решений.

#### `repositories-policy.md`
**Краткое назначение:**
Документ о допустимых репозиториях, централизованном dependency resolution и причинах запрета ad-hoc репозиториев.

#### `migration-notes.md`
**Краткое назначение:**
Накопление заметок о breaking changes, переносах, изменении plugin IDs, переименованиях и compatibility-мостах.

---

## 5. Директория `scripts/`

```text
scripts/
├── verify-build-logic.sh
├── run-functional-tests.sh
├── sync-template-snippets.sh
└── check-gradle-wrapper.sh
```

### 5.1. Назначение директории

`scripts/` — это вспомогательные shell-скрипты для локальной проверки, диагностики и обслуживания структуры.

### 5.2. Что директория должна делать

- упрощать ручной запуск типовых операций;
- служить thin-wrapper над уже существующими Gradle-задачами или validation flows;
- помогать сопровождать шаблон и документацию;
- улучшать DX, но не подменять основной build API.

### 5.3. Что директория не должна делать

- дублировать половину Gradle logic в shell;
- содержать бизнес-критичную логику, которую невозможно протестировать;
- быть единственным способом запуска проверок.

### 5.4. Файлы директории

#### `verify-build-logic.sh`
**Краткое назначение:**
Запуск полного локального verification pipeline: format/lint/tests/consistency checks.

#### `run-functional-tests.sh`
**Краткое назначение:**
Отдельный быстрый entrypoint для запуска functional tests и fixture-based проверок.

#### `sync-template-snippets.sh`
**Краткое назначение:**
Служебная синхронизация текстовых шаблонов, snippets и заготовок между источниками правды.

#### `check-gradle-wrapper.sh`
**Краткое назначение:**
Локальная проверка wrapper policy: версия wrapper, checksum, ожидаемые файлы и запрет дрейфа.

---

## 6. Директория `src/`

```text
src/
├── main/
├── test/
├── functionalTest/
└── testFixtures/
```

### 6.1. Общая роль

`src/` — главная директория исходников и тестов `build-logic`.

### 6.2. Граница ответственности

- `src/main` — production source code и production resources build logic;
- `src/test` — unit tests;
- `src/functionalTest` — functional/integration tests build logic;
- `src/testFixtures` — общий тестовый код, используемый несколькими типами тестов.

### 6.3. Что здесь нельзя делать

- смешивать production и fixture-данные без необходимости;
- хранить runtime sample application code вместо test fixtures;
- держать generated artifacts.

---

## 7. `src/main/`

```text
src/main/
├── kotlin/
└── resources/
```

### 7.1. Назначение

`src/main/` — production source set самой build-logic сборки.

### 7.2. Что должен содержать

- precompiled script plugins;
- внутренний Kotlin-код `buildlogic/**`;
- служебные resources, которые реально требуются плагинам, тестам и policy-задачам.

### 7.3. Что не должен содержать

- тесты;
- sample apps;
- generated files;
- прикладной runtime-код продукта.

---

## 8. `src/main/kotlin/` — внешний слой plugin entrypoints

### 8.1. Роль директории

В корне `src/main/kotlin/` лежат **precompiled script plugins**.
Это публичный слой: именно эти файлы задают plugin IDs, которые будут применять consumer-проекты.

### 8.2. Что директория должна делать

- содержать только entrypoint-файлы плагинов;
- быть максимально читаемой и организованной по группам;
- оставаться тонким слоем композиции поверх внутренней реализации.

### 8.3. Что директория не должна делать

- содержать длинную низкоуровневую реализацию прямо в `*.gradle.kts`;
- превращаться в свалку helper-функций;
- скрывать продуктовые зависимости за именами "generic" plugins.

---

## 9. Базовые plugin entrypoints

```text
project.android.application.gradle.kts
project.android.library.gradle.kts
project.kotlin.library.gradle.kts
```

### `project.android.application.gradle.kts`
**Назначение:**
Базовый plugin для Android application модулей.

**Должен:**

- применять `com.android.application`;
- вызывать общую application convention;
- задавать безопасный baseline app policy.

**Не должен:**

- автоматически включать Compose;
- тянуть DI/database/navigation stack;
- зашивать product-specific ids.

### `project.android.library.gradle.kts`
**Назначение:**
Базовый plugin для Android library модулей.

**Должен:**

- применять `com.android.library`;
- вызывать library convention;
- задавать baseline для reusable library modules.

**Не должен:**

- включать UI stack сам по себе;
- включать Hilt/Room/Work;
- создавать из library "полуприложение".

### `project.kotlin.library.gradle.kts`
**Назначение:**
Базовый plugin для JVM/Kotlin library модулей.

**Должен:**

- применять `java-library` и Kotlin JVM policy;
- задавать toolchain и Kotlin compiler defaults;
- использоваться для чистых Kotlin модулей.

**Не должен:**

- автоматически включать Android;
- тянуть serialization без отдельного capability-plugin;
- жёстко предполагать publication.

---

## 10. Compose/UI capability plugins

```text
project.android.compose.gradle.kts
project.android.compose.material3.gradle.kts
project.android.compose.navigation.gradle.kts
project.android.compose.coil.gradle.kts
```

### Общая граница ответственности группы

Эта группа содержит **опциональные** UI/capability plugins для Compose-стека.

### Что группа должна делать

- включать только нужный Compose-слой;
- не раздувать базовый Android plugin;
- позволять собирать разные комбинации UI stack.

### Что группа не должна делать

- смешивать весь UI stack в один "магический" plugin;
- навязывать Material3 там, где нужен только Compose runtime;
- скрывать тяжёлые зависимости в generic базовых plugin’ах.

### Файлы

#### `project.android.compose.gradle.kts`
**Краткое назначение:**
Минимальный Compose capability-plugin: build feature, compiler/plugin wiring, базовый compose runtime/ui/tooling baseline.

#### `project.android.compose.material3.gradle.kts`
**Краткое назначение:**
Отдельный слой Material3 и сопутствующих material-зависимостей.

#### `project.android.compose.navigation.gradle.kts`
**Краткое назначение:**
Отдельный слой Navigation Compose и связанных policy-решений.

#### `project.android.compose.coil.gradle.kts`
**Краткое назначение:**
Опциональный слой image-loading для Compose на базе Coil.

---

## 11. Kotlin/codegen capability plugins

```text
project.kotlin.serialization.gradle.kts
project.kotlin.ksp.gradle.kts
project.kotlin.coroutines.gradle.kts
```

### Назначение группы

Опциональные capability plugins для Kotlin language/tooling stack.

### Файлы

#### `project.kotlin.serialization.gradle.kts`
**Краткое назначение:**
Включение и конфигурация Kotlin Serialization.

#### `project.kotlin.ksp.gradle.kts`
**Краткое назначение:**
Включение KSP и базовой KSP policy.

#### `project.kotlin.coroutines.gradle.kts`
**Краткое назначение:**
Опциональный shared слой для coroutine-related compiler/dependency conventions.

---

## 12. Android infrastructure capability plugins

```text
project.android.hilt.gradle.kts
project.android.room.gradle.kts
project.android.work.gradle.kts
project.android.baselineprofile.gradle.kts
```

### Назначение группы

Отдельные Android infrastructure plugins, которые нельзя включать в базовый app/library слой по умолчанию.

### Файлы

#### `project.android.hilt.gradle.kts`
**Краткое назначение:**
DI-layer convention plugin на основе Hilt.

#### `project.android.room.gradle.kts`
**Краткое назначение:**
Persistence-layer convention plugin для Room, схем, processor arguments и policy.

#### `project.android.work.gradle.kts`
**Краткое назначение:**
Background work convention plugin для WorkManager.

#### `project.android.baselineprofile.gradle.kts`
**Краткое назначение:**
Performance/profile-oriented plugin для baseline profile сценариев.

---

## 13. Testing plugin entrypoints

```text
project.jvm.test.gradle.kts
project.android.test.gradle.kts
project.android.compose.test.gradle.kts
project.android.screenshot.test.gradle.kts
```

### Назначение группы

Единые тестовые conventions, которые можно накладывать отдельно, а не прятать внутри базовых плагинов.

### Файлы

#### `project.jvm.test.gradle.kts`
**Краткое назначение:**
Общий тестовый слой для JVM/Kotlin library модулей.

#### `project.android.test.gradle.kts`
**Краткое назначение:**
Общий тестовый слой для Android unit/instrumentation test baseline.

#### `project.android.compose.test.gradle.kts`
**Краткое назначение:**
Compose UI test capability-plugin.

#### `project.android.screenshot.test.gradle.kts`
**Краткое назначение:**
Отдельный plugin для screenshot/regression testing flows.

---

## 14. Quality plugin entrypoints

```text
project.quality.android-lint.gradle.kts
project.quality.detekt.gradle.kts
project.quality.ktlint.gradle.kts
project.quality.binary-compatibility.gradle.kts
project.quality.dependency-analysis.gradle.kts
project.quality.dokka.gradle.kts
```

### Назначение группы

Quality tooling должно жить отдельно от базовой build-конфигурации модулей.

### Файлы

#### `project.quality.android-lint.gradle.kts`
**Краткое назначение:**
Стандартизированная Android Lint policy.

#### `project.quality.detekt.gradle.kts`
**Краткое назначение:**
Kotlin static analysis policy через Detekt.

#### `project.quality.ktlint.gradle.kts`
**Краткое назначение:**
Стиль и форматирование Kotlin source code.

#### `project.quality.binary-compatibility.gradle.kts`
**Краткое назначение:**
Проверка binary/API compatibility для library-модулей.

#### `project.quality.dependency-analysis.gradle.kts`
**Краткое назначение:**
Анализ зависимостей, unused/incorrect dependency declarations и related policy.

#### `project.quality.dokka.gradle.kts`
**Краткое назначение:**
Documentation generation policy.

---

## 15. Publish plugin entrypoints

```text
project.publish.maven.gradle.kts
project.publish.signing.gradle.kts
project.publish.metadata.gradle.kts
```

### Назначение группы

Слой публикации reusable artifacts.

### Файлы

#### `project.publish.maven.gradle.kts`
**Краткое назначение:**
Maven publication convention.

#### `project.publish.signing.gradle.kts`
**Краткое назначение:**
Артефактное подписание публикаций.

#### `project.publish.metadata.gradle.kts`
**Краткое назначение:**
Общая metadata policy для публикации: POM, координаты, SCM, лицензии и т.п.

---

## 16. Aggregate plugin entrypoints

```text
project.android.feature.gradle.kts
project.android.core-ui.gradle.kts
project.android.data.gradle.kts
project.android.domain.gradle.kts
project.android.app-compose.gradle.kts
project.kotlin.contracts.gradle.kts
project.kotlin.tooling.gradle.kts
```

### Назначение группы

Aggregate plugins — это композиционные плагины более высокого уровня, которые собирают набор capability plugins для типовых сценариев.

### Что группа должна делать

- обеспечивать удобство применения типовой конфигурации;
- быть прозрачной композицией из нижних слоёв;
- не дублировать низкоуровневую реализацию.

### Что группа не должна делать

- становиться "чёрным ящиком";
- скрывать избыточные зависимости;
- нарушать разделение base/capability layers.

### Файлы

#### `project.android.feature.gradle.kts`
**Краткое назначение:**
Типовой plugin для Android feature-модуля.

#### `project.android.core-ui.gradle.kts`
**Краткое назначение:**
Композиция для UI-core/shared UI modules.

#### `project.android.data.gradle.kts`
**Краткое назначение:**
Композиция для data-layer Android modules.

#### `project.android.domain.gradle.kts`
**Краткое назначение:**
Композиция для domain-like Android/Kotlin modules с минимальным технологическим стеком.

#### `project.android.app-compose.gradle.kts`
**Краткое назначение:**
Композиция для основного Compose-приложения верхнего уровня.

#### `project.kotlin.contracts.gradle.kts`
**Краткое назначение:**
Композиция для чистых Kotlin contracts/API modules.

#### `project.kotlin.tooling.gradle.kts`
**Краткое назначение:**
Композиция для tooling/internal library modules.

---

## 17. Settings plugin entrypoints

```text
project.settings.repositories.settings.gradle.kts
project.settings.catalogs.settings.gradle.kts
project.settings.toolchains.settings.gradle.kts
project.settings.dependency-verification.settings.gradle.kts
```

### Назначение группы

Плагины, применяемые на уровне `Settings`, а не на уровне обычного `Project`.

### Файлы

#### `project.settings.repositories.settings.gradle.kts`
**Краткое назначение:**
Централизация repositories policy в `settings.gradle.kts`.

#### `project.settings.catalogs.settings.gradle.kts`
**Краткое назначение:**
Version catalog import/configuration policy.

#### `project.settings.toolchains.settings.gradle.kts`
**Краткое назначение:**
Settings-level policy для toolchains/resolution, если она нужна.

#### `project.settings.dependency-verification.settings.gradle.kts`
**Краткое назначение:**
Dependency verification policy на settings scope.

---

## 18. `src/main/kotlin/buildlogic/` — внутренняя реализация

### 18.1. Роль директории

`buildlogic/` — внутренний implementation layer.
Это место для Kotlin-кода, который обеспечивает работу precompiled script plugins и других build services.

### 18.2. Что директория должна делать

- инкапсулировать re-usable implementation;
- держать policy helpers и convention primitives;
- устранять дублирование между plugin entrypoints;
- обеспечивать тестируемость и читаемость.

### 18.3. Что директория не должна делать

- публиковать наружу product-specific API;
- смешивать unrelated concerns;
- заменять собой entrypoint plugins;
- содержать мусорные утилиты без архитектурной роли.

---

## 19. `buildlogic/config/`

### Назначение

Каталог конфигурационных моделей и typed build policy settings.

### Что должен делать

- давать strongly-typed конфигурацию для остальных слоёв;
- быть single source of truth для build defaults;
- изолировать дефолты от остального implementation code.

### Что не должен делать

- содержать логику применения plugins;
- содержать случайные helper methods без связи с конфигурацией.

### Файлы

#### `BuildLogicProjectConfig.kt`
Краткое назначение: верхнеуровневая модель конфигурации `build-logic`.

#### `AndroidSdkConfig.kt`
Краткое назначение: значения и policy для Android SDK уровней.

#### `JvmToolchainConfig.kt`
Краткое назначение: Java/JVM toolchain configuration model.

#### `KotlinConfig.kt`
Краткое назначение: baseline Kotlin compiler and language config.

#### `ComposeConfig.kt`
Краткое назначение: central Compose policy/config container.

#### `TestingConfig.kt`
Краткое назначение: central test defaults/policy.

#### `LintConfig.kt`
Краткое назначение: central lint/static analysis config.

#### `PublishingConfig.kt`
Краткое назначение: publication defaults.

#### `RepositoriesConfig.kt`
Краткое назначение: repository policy model.

#### `SigningConfig.kt`
Краткое назначение: signing-related configuration model.

#### `VersioningConfig.kt`
Краткое назначение: versioning policy model для build logic и/или publications.

---

## 20. `buildlogic/catalog/`

### Назначение

Работа с version catalogs и typed access к aliases.

### Что должен делать

- централизовать доступ к `libs`;
- уменьшать риск typo и broken alias usage;
- давать проверки и guardrails на alias consistency.

### Что не должен делать

- подменять собой `libs.versions.toml`;
- создавать избыточный layer поверх простых accessors без причины.

### Файлы

#### `VersionCatalogs.kt`
Краткое назначение: основной доступ к version catalogs.

#### `LibraryAliases.kt`
Краткое назначение: типизированные/централизованные library alias helpers.

#### `PluginAliases.kt`
Краткое назначение: plugin alias helpers.

#### `BundleAliases.kt`
Краткое назначение: bundle alias helpers.

#### `CatalogAssertions.kt`
Краткое назначение: проверки корректности catalog usage и alias expectations.

---

## 21. `buildlogic/android/`

### Назначение

Главный Android-specific implementation layer для всех Android convention plugins.

### Что должен делать

- задавать общие Android defaults;
- разделять app/library/compose/testing/sdks/resources/signing и прочие concerns;
- инкапсулировать Android-специфичную логику вне entrypoint scripts.

### Что не должен делать

- жёстко привязываться к одному приложению;
- содержать domain/runtime логику;
- смешивать Android и Kotlin/JVM общие concerns там, где их можно разделить.

### Файлы

#### `AndroidBaseConvention.kt`
Краткое назначение: общие Android defaults, применимые и к app, и к library.

#### `AndroidApplicationConvention.kt`
Краткое назначение: app-specific Android convention.

#### `AndroidLibraryConvention.kt`
Краткое назначение: library-specific Android convention.

#### `AndroidComposeConvention.kt`
Краткое назначение: minimal Compose Android convention.

#### `AndroidComposeMaterial3Convention.kt`
Краткое назначение: Material3-specific Compose convention.

#### `AndroidComposeNavigationConvention.kt`
Краткое назначение: Navigation Compose convention.

#### `AndroidComposeCoilConvention.kt`
Краткое назначение: image-loading Compose convention.

#### `AndroidHiltConvention.kt`
Краткое назначение: Hilt-specific Android configuration.

#### `AndroidRoomConvention.kt`
Краткое назначение: Room-specific Android configuration.

#### `AndroidWorkConvention.kt`
Краткое назначение: WorkManager-specific Android configuration.

#### `AndroidBaselineProfileConvention.kt`
Краткое назначение: baseline profile configuration.

#### `AndroidTestingConvention.kt`
Краткое назначение: shared Android testing setup.

#### `AndroidComposeTestingConvention.kt`
Краткое назначение: shared Compose UI testing setup.

#### `AndroidLintConvention.kt`
Краткое назначение: Android lint defaults.

#### `AndroidPackagingConvention.kt`
Краткое назначение: packaging resources и related policy.

#### `AndroidBuildTypes.kt`
Краткое назначение: build types policy helpers.

#### `AndroidProguard.kt`
Краткое назначение: shrinker/ProGuard/R8 related policy.

#### `AndroidManifestPlaceholders.kt`
Краткое назначение: manifest placeholder management helpers.

#### `AndroidResources.kt`
Краткое назначение: Android resources/build resources policy helpers.

#### `AndroidNamespace.kt`
Краткое назначение: namespace derivation, normalization и validation.

#### `AndroidApplicationIds.kt`
Краткое назначение: applicationId derivation/policy.

#### `AndroidSigning.kt`
Краткое назначение: signing-related Android helpers.

#### `AndroidManagedDevices.kt`
Краткое назначение: managed devices/test device policy.

#### `AndroidDesugaring.kt`
Краткое назначение: desugaring policy helpers.

#### `AndroidBuildFeatures.kt`
Краткое назначение: buildFeatures helpers и flags.

#### `AndroidComposeFlags.kt`
Краткое назначение: Compose-related build flags.

#### `AndroidSdkAccess.kt`
Краткое назначение: typed доступ к SDK settings и related validation.

---

## 22. `buildlogic/kotlin/`

### Назначение

Kotlin/JVM-specific conventions вне Android.

### Файлы

#### `KotlinJvmConvention.kt`
Краткое назначение: общий JVM/Kotlin baseline.

#### `KotlinSerializationConvention.kt`
Краткое назначение: Kotlin serialization configuration.

#### `KotlinKspConvention.kt`
Краткое назначение: KSP configuration helpers.

#### `KotlinCoroutinesConvention.kt`
Краткое назначение: coroutine-related Kotlin defaults.

#### `KotlinCompilerConfig.kt`
Краткое назначение: compiler options/policy.

#### `KotlinExplicitApi.kt`
Краткое назначение: explicit API policy.

#### `KotlinOptIns.kt`
Краткое назначение: opt-in management helpers.

#### `KotlinWarnings.kt`
Краткое назначение: warnings-as-errors и related warning policy.

#### `KotlinTargets.kt`
Краткое назначение: JVM target / target compatibility helpers.

#### `KotlinFreeCompilerArgs.kt`
Краткое назначение: additional compiler args management.

---

## 23. `buildlogic/java/`

### Назначение

Java-specific infrastructure, используемая Kotlin/JVM и Android слоями.

### Файлы

#### `JavaToolchains.kt`
Краткое назначение: Java toolchain configuration helpers.

#### `JavaTargets.kt`
Краткое назначение: target/source compatibility helpers.

#### `JavaSourcesJar.kt`
Краткое назначение: configuration helpers для sources JAR.

#### `JavaDocsJar.kt`
Краткое назначение: configuration helpers для javadocs/dokka artifact policy.

#### `JavaCompatibility.kt`
Краткое назначение: central Java compatibility policy.

---

## 24. `buildlogic/testing/`

### Назначение

Общая тестовая инфраструктура для тестирования build logic.

### Что должна делать

- давать reusable test helpers;
- уменьшать boilerplate в functional tests;
- стандартизировать работу с Gradle TestKit и fixture-проектами.

### Что не должна делать

- содержать production logic;
- превращать тесты в слой скрытой магии.

### Файлы

#### `JvmTestConvention.kt`
Краткое назначение: общие JVM test defaults.

#### `AndroidTestConvention.kt`
Краткое назначение: общие Android test defaults.

#### `ComposeTestConvention.kt`
Краткое назначение: общие Compose UI test defaults.

#### `ScreenshotTestConvention.kt`
Краткое назначение: screenshot testing defaults.

#### `TestDependencies.kt`
Краткое назначение: reusable test dependency declarations/helpers.

#### `TestFixtures.kt`
Краткое назначение: common fixture metadata/helpers.

#### `GradleRunnerUtils.kt`
Краткое назначение: wrappers/utilities для `GradleRunner`.

#### `TemporaryDirectoryUtils.kt`
Краткое назначение: helpers для временных директорий и cleanup policy.

#### `FixtureProjectWriter.kt`
Краткое назначение: генерация/запись fixture-проектов для тестов.

---

## 25. `buildlogic/quality/`

### Назначение

Implementation layer для static analysis, reports и code quality tooling.

### Файлы

#### `AndroidLintConfig.kt`
Краткое назначение: конфигурирование Android Lint.

#### `DetektConvention.kt`
Краткое назначение: Detekt configuration implementation.

#### `KtlintConvention.kt`
Краткое назначение: Ktlint configuration implementation.

#### `BinaryCompatibilityConvention.kt`
Краткое назначение: binary/API compatibility implementation.

#### `DependencyAnalysisConvention.kt`
Краткое назначение: dependency analysis implementation.

#### `DokkaConvention.kt`
Краткое назначение: Dokka/documentation build implementation.

#### `QualityReports.kt`
Краткое назначение: общая настройка location/aggregation quality reports.

#### `QualityBaselines.kt`
Краткое назначение: baseline-file handling policy.

---

## 26. `buildlogic/publish/`

### Назначение

Infrastructure для публикации артефактов.

### Файлы

#### `MavenPublishConvention.kt`
Краткое назначение: Maven publication setup.

#### `SigningConvention.kt`
Краткое назначение: signing setup для publication artifacts.

#### `PublicationCoordinates.kt`
Краткое назначение: group/artifact/version coordinate policy.

#### `PomMetadata.kt`
Краткое назначение: POM metadata assembly.

#### `PublicationVariants.kt`
Краткое назначение: variant selection/normalization для публикаций.

#### `PublishingRepositories.kt`
Краткое назначение: publication repositories configuration.

---

## 27. `buildlogic/aggregate/`

### Назначение

Внутренняя реализация aggregate conventions, используемых одноимёнными plugin entrypoints.

### Файлы

#### `AndroidFeatureConvention.kt`
Краткое назначение: implementation для feature aggregate plugin.

#### `AndroidCoreUiConvention.kt`
Краткое назначение: implementation для core-ui aggregate plugin.

#### `AndroidDataConvention.kt`
Краткое назначение: implementation для data aggregate plugin.

#### `AndroidDomainConvention.kt`
Краткое назначение: implementation для domain aggregate plugin.

#### `AndroidAppComposeConvention.kt`
Краткое назначение: implementation для app-compose aggregate plugin.

#### `KotlinContractsConvention.kt`
Краткое назначение: implementation для contracts aggregate plugin.

#### `KotlinToolingConvention.kt`
Краткое назначение: implementation для tooling aggregate plugin.

---

## 28. `buildlogic/settings/`

### Назначение

Implementation layer для settings-level conventions.

### Файлы

#### `SettingsRepositoriesConvention.kt`
Краткое назначение: repositories policy implementation для Settings.

#### `SettingsCatalogsConvention.kt`
Краткое назначение: catalog import/config implementation.

#### `SettingsToolchainsConvention.kt`
Краткое назначение: toolchains-related settings implementation.

#### `SettingsDependencyVerificationConvention.kt`
Краткое назначение: dependency verification implementation.

---

## 29. `buildlogic/repositories/`

### Назначение

Централизация знаний о dependency/plugin repositories и dependency verification.

### Файлы

#### `Repositories.kt`
Краткое назначение: основной entrypoint для repository policy helpers.

#### `GoogleAndMavenCentral.kt`
Краткое назначение: reusable standard repository policy.

#### `PluginRepositories.kt`
Краткое назначение: plugin management repositories helpers.

#### `DependencyVerification.kt`
Краткое назначение: dependency verification related helpers/policy.

---

## 30. `buildlogic/properties/`

### Назначение

Typed access к Gradle properties, environment variables и секретам.

### Что должна делать

- инкапсулировать чтение property sources;
- нормализовать взаимодействие с environment/providers;
- минимизировать случайный `findProperty("...") as String` boilerplate.

### Что не должна делать

- хранить реальные секреты;
- логировать чувствительные значения;
- смешивать security policy с обычными properties helpers.

### Файлы

#### `GradleProperties.kt`
Краткое назначение: typed access к Gradle properties.

#### `Providers.kt`
Краткое назначение: typed/provider-based helper access.

#### `Environment.kt`
Краткое назначение: environment variable access helpers.

#### `Secrets.kt`
Краткое назначение: секреты как typed abstraction без хранения значений в репозитории.

---

## 31. `buildlogic/tasks/`

### Назначение

Custom Gradle tasks, относящиеся к сопровождению самого `build-logic`.

### Файлы

#### `PrintBuildLogicDiagnosticsTask.kt`
Краткое назначение: печать диагностической информации о состоянии build logic.

#### `VerifyCatalogAliasesTask.kt`
Краткое назначение: проверка согласованности alias definitions и usage.

#### `VerifyAndroidNamespaceTask.kt`
Краткое назначение: проверка namespace derivation/normalization policy.

#### `VerifyPublishingCoordinatesTask.kt`
Краткое назначение: проверка publication coordinates policy.

#### `CheckTemplateConsistencyTask.kt`
Краткое назначение: проверка согласованности шаблонов, snippets, fixture-структур и docs.

#### `DumpResolvedVersionsTask.kt`
Краткое назначение: вывод resolved versions для диагностики.

#### `GenerateFixtureProjectTask.kt`
Краткое назначение: генерация fixture-проекта для тестов или примеров.

---

## 32. `buildlogic/util/`

### Назначение

Небольшие, общие и многократно используемые utilities.

### Что должна делать

- содержать действительно универсальные helper-функции;
- не размывать архитектуру;
- служить низкоуровневым support layer.

### Что не должна делать

- становиться "прочим мусором";
- хранить unrelated or premature abstraction.

### Файлы

#### `ProjectAccessors.kt`
Краткое назначение: доступ к project-level helpers и frequently used accessors.

#### `Extensions.kt`
Краткое назначение: small extension helpers.

#### `StringNormalization.kt`
Краткое назначение: строковая нормализация, в том числе для namespace/id policy.

#### `Paths.kt`
Краткое назначение: path helpers.

#### `Files.kt`
Краткое назначение: file system helpers.

#### `Providers.kt`
Краткое назначение: shared provider utilities.

#### `BuildTypes.kt`
Краткое назначение: общие enum/constants/helpers для build types.

#### `PluginIds.kt`
Краткое назначение: central plugin ID constants, если это оправдано.

#### `ModuleKinds.kt`
Краткое назначение: классификация типов модулей.

#### `GradleAttributes.kt`
Краткое назначение: shared attribute keys/helpers.

#### `Errors.kt`
Краткое назначение: standardized error/reporting helpers.

#### `Logging.kt`
Краткое назначение: centralized lightweight logging helpers.

#### `Checks.kt`
Краткое назначение: assert/guard/helper checks.

#### `Deprecations.kt`
Краткое назначение: deprecation helpers, migration messages и compatibility shims.

---

## 33. `buildlogic/binary/`

### Назначение

Слой обычных binary plugins и связанной с ними инфраструктуры.

### Когда нужен

Этот слой нужен не всегда. Он оправдан, если часть логики перерастает возможности precompiled script plugins или требует более строгого lifecycle/API.

### Файлы

#### `plugin/BuildLogicRootPlugin.kt`
Краткое назначение: binary plugin верхнего уровня для интеграционных сценариев самого build logic.

#### `plugin/BuildLogicDiagnosticsPlugin.kt`
Краткое назначение: binary plugin для диагностики и verification tooling.

#### `plugin/BuildLogicTemplatePlugin.kt`
Краткое назначение: binary plugin для template/scaffolding support.

#### `extension/BuildLogicExtension.kt`
Краткое назначение: extension для настройки самого build logic.

#### `extension/AndroidConventionExtension.kt`
Краткое назначение: extension для Android convention policy.

#### `extension/PublishingConventionExtension.kt`
Краткое назначение: extension для publication policy.

#### `registration/PluginRegistration.kt`
Краткое назначение: central registration/wiring helpers для binary plugins.

### Что эта директория не должна делать

- дублировать уже понятную precompiled script logic без причины;
- использоваться "просто потому что так сложнее и красивее";
- ломать простоту шаблона там, где достаточно script plugin.

---

## 34. `buildlogic/templates/`

### Назначение

Текстовые шаблоны, заготовки и snippets, используемые build logic или tooling-задачами.

### Файлы

#### `comments/optional-plugin-marker-snippets.txt`
Краткое назначение: шаблонные комментарии для закомментированных optional plugin markers.

#### `comments/build-logic-scaffold-snippets.txt`
Краткое назначение: заготовки scaffold-фрагментов для расширения build logic.

#### `comments/repositories-policy-snippets.txt`
Краткое назначение: шаблонные текстовые блоки по repositories policy.

#### `fixtures/minimal-android-app.gradle.kts.txt`
Краткое назначение: текстовая заготовка минимального Android app fixture.

#### `fixtures/minimal-android-library.gradle.kts.txt`
Краткое назначение: текстовая заготовка минимального Android library fixture.

#### `fixtures/minimal-kotlin-library.gradle.kts.txt`
Краткое назначение: текстовая заготовка минимального Kotlin library fixture.

#### `fixtures/minimal-settings.gradle.kts.txt`
Краткое назначение: текстовая заготовка минимального settings script fixture.

#### `docs/plugin-template.md.txt`
Краткое назначение: шаблон документации для нового plugin entrypoint.

#### `docs/module-onboarding.md.txt`
Краткое назначение: шаблон onboarding-документа для нового модуля/пакета.

---

## 35. `src/main/resources/`

### Назначение

Production resources build logic.

### Что должна делать

- хранить статические конфиги и ресурсы, реально используемые в plugin logic;
- хранить metadata для binary plugins;
- централизовать quality/publish/diagnostic resources.

### Что не должна делать

- превращаться в архив случайных файлов;
- хранить то, что должно быть типизировано в Kotlin;
- дублировать файлы без проверяемой причины.

---

## 36. `resources/META-INF/gradle-plugins/`

### Назначение

Метаданные обычных binary plugins.

### Файлы

#### `buildlogic.root.properties`
Краткое назначение: metadata descriptor для `BuildLogicRootPlugin`.

#### `buildlogic.diagnostics.properties`
Краткое назначение: metadata descriptor для `BuildLogicDiagnosticsPlugin`.

#### `buildlogic.template.properties`
Краткое назначение: metadata descriptor для `BuildLogicTemplatePlugin`.

---

## 37. Прочие production resources

### `lint/lint.xml`
Краткое назначение: базовый lint config.

### `lint/baseline.xml`
Краткое назначение: baseline для lint, если политика допускает baseline.

### `detekt/detekt.yml`
Краткое назначение: Detekt configuration.

### `detekt/baseline.xml`
Краткое назначение: baseline для Detekt.

### `publish/pom-template.xml`
Краткое назначение: POM template or fragment for publication metadata.

### `publish/signing-policy.properties`
Краткое назначение: properties-шаблон/описание signing policy.

### `room/room-schema-policy.properties`
Краткое назначение: policy metadata для Room schemas.

### `quality/dependency-analysis-settings.json`
Краткое назначение: configuration resource для dependency analysis tooling.

### `templates/default-module-readme.md`
Краткое назначение: шаблон README для генерируемых/создаваемых модулей.

### `diagnostics/build-logic-banner.txt`
Краткое назначение: диагностический banner/text output resource.

---

## 38. `src/test/`

### Назначение

Unit tests для внутренней логики `build-logic`.

### Что должна делать

- тестировать pure/helper logic;
- проверять нормализацию, policy functions, config models, task helpers;
- быть быстрой и детерминированной.

### Что не должна делать

- эмулировать целый реальный Gradle build, если нужен TestKit;
- заменять functional tests.

---

## 39. `src/test/kotlin/buildlogic/` — структура unit tests

### `android/`
Unit tests Android-specific helper логики.

- `AndroidNamespaceTest.kt` — тесты namespace derivation/normalization.
- `AndroidApplicationIdsTest.kt` — тесты applicationId policy.
- `AndroidBuildTypesTest.kt` — тесты build types policy.
- `AndroidResourcesTest.kt` — тесты resources/build resources logic.
- `AndroidPackagingConventionTest.kt` — тесты packaging-related policy.
- `AndroidSdkAccessTest.kt` — тесты SDK config access helpers.

### `catalog/`
Unit tests version catalog helpers.

- `VersionCatalogsTest.kt` — тесты доступа к catalogs.
- `PluginAliasesTest.kt` — тесты plugin aliases.
- `LibraryAliasesTest.kt` — тесты library aliases.
- `CatalogAssertionsTest.kt` — тесты catalog validation logic.

### `kotlin/`
Unit tests Kotlin/JVM helper логики.

- `KotlinCompilerConfigTest.kt` — тесты compiler config.
- `KotlinOptInsTest.kt` — тесты opt-in policy.
- `KotlinWarningsTest.kt` — тесты warning policy.
- `KotlinTargetsTest.kt` — тесты JVM/Kotlin targets policy.

### `quality/`
Unit tests quality tool configuration.

- `AndroidLintConfigTest.kt` — тесты lint config logic.
- `DetektConventionTest.kt` — тесты Detekt convention helper logic.
- `QualityBaselinesTest.kt` — тесты baseline policy.

### `publish/`
Unit tests publication logic.

- `PublicationCoordinatesTest.kt` — тесты координат публикации.
- `PomMetadataTest.kt` — тесты сборки POM metadata.

### `util/`
Unit tests generic utility layer.

- `StringNormalizationTest.kt` — тесты string normalization.
- `PathsTest.kt` — тесты path helpers.
- `ProvidersTest.kt` — тесты provider helpers.
- `ChecksTest.kt` — тесты checks/assertions layer.

### `tasks/`
Unit tests custom task logic.

- `VerifyCatalogAliasesTaskTest.kt` — тесты alias verification task.
- `VerifyAndroidNamespaceTaskTest.kt` — тесты namespace verification task.
- `CheckTemplateConsistencyTaskTest.kt` — тесты template consistency task.

---

## 40. `src/functionalTest/`

### Назначение

Functional/integration tests для проверки реального применения plugin’ов и сборки fixture-проектов.

### Что должна делать

- проверять, что plugin реально применяется;
- проверять, что generated model/Gradle behavior соответствует ожиданию;
- защищать от регрессий при изменении convention plugins.

### Что не должна делать

- содержать слишком крупные "sample apps", если достаточно минимальных fixtures;
- подменять собой unit tests.

---

## 41. `functionalTest/kotlin/buildlogic/`

### Файлы

- `AndroidApplicationPluginFunctionalTest.kt` — проверка application plugin.
- `AndroidLibraryPluginFunctionalTest.kt` — проверка library plugin.
- `KotlinLibraryPluginFunctionalTest.kt` — проверка JVM/Kotlin library plugin.
- `ComposePluginFunctionalTest.kt` — проверка minimal Compose plugin.
- `ComposeMaterial3PluginFunctionalTest.kt` — проверка Material3 plugin.
- `ComposeNavigationPluginFunctionalTest.kt` — проверка navigation plugin.
- `SerializationPluginFunctionalTest.kt` — проверка serialization plugin.
- `KspPluginFunctionalTest.kt` — проверка KSP plugin.
- `HiltPluginFunctionalTest.kt` — проверка Hilt plugin.
- `RoomPluginFunctionalTest.kt` — проверка Room plugin.
- `WorkPluginFunctionalTest.kt` — проверка Work plugin.
- `AndroidTestPluginFunctionalTest.kt` — проверка Android test plugin.
- `ComposeTestPluginFunctionalTest.kt` — проверка Compose test plugin.
- `QualityPluginsFunctionalTest.kt` — комплексная проверка quality plugin’ов.
- `PublishPluginsFunctionalTest.kt` — проверка publication-related plugins.
- `AggregatePluginsFunctionalTest.kt` — проверка aggregate plugins.
- `SettingsPluginsFunctionalTest.kt` — проверка settings-level plugins.
- `BinaryPluginsFunctionalTest.kt` — проверка обычных binary plugins.

---

## 42. `functionalTest/resources/fixtures/`

### Назначение

Файловые минимальные test projects, используемые functional tests.

### Что должна делать

- давать минимально достаточные fixture-проекты;
- быть прозрачной и поддерживаемой;
- позволять проверять конкретные plugin-комбинации.

### Что не должна делать

- превращаться в коллекцию реальных production sample apps;
- содержать неиспользуемые fixtures без тестов.

### Директории

#### `android-application/`
Минимальный Android app fixture.

- `settings.gradle.kts` — fixture settings.
- `build.gradle.kts` — root fixture build.
- `app/build.gradle.kts` — модуль приложения, на который накладывается plugin.

#### `android-library/`
Минимальный Android library fixture.

- `settings.gradle.kts`
- `build.gradle.kts`
- `core/build.gradle.kts`

#### `android-compose-library/`
Compose-based Android library fixture.

- `settings.gradle.kts`
- `build.gradle.kts`
- `feature/build.gradle.kts`

#### `kotlin-library/`
Минимальный JVM/Kotlin library fixture.

- `settings.gradle.kts`
- `build.gradle.kts`
- `contracts/build.gradle.kts`

#### `android-hilt/`
Краткое назначение: fixture для Hilt integration tests.

#### `android-room/`
Краткое назначение: fixture для Room integration tests.

#### `android-work/`
Краткое назначение: fixture для WorkManager integration tests.

#### `android-publish/`
Краткое назначение: fixture для publication tests.

#### `settings-plugins/`
Краткое назначение: fixture для settings plugin tests.

#### `binary-plugins/`
Краткое назначение: fixture для binary plugin tests.

---

## 43. `src/testFixtures/`

### Назначение

Общие тестовые helpers и assertions, используемые несколькими типами тестов.

### Что должна делать

- содержать re-usable test infrastructure;
- устранять дублирование в `test` и `functionalTest`;
- быть test-only слоем.

### Что не должна делать

- содержать production code;
- подмешивать stateful/fragile test helpers без необходимости.

### Файлы

#### `FixtureProjectBuilder.kt`
Краткое назначение: builder для сборки fixture-проектов в тестах.

#### `GradleTestKitProject.kt`
Краткое назначение: abstraction над test project для Gradle TestKit.

#### `TemporaryDirectoryExtension.kt`
Краткое назначение: JUnit extension/helper для временных директорий.

#### `FileTreeAssertions.kt`
Краткое назначение: assertions для проверки ожидаемой структуры файлов.

#### `BuildResultAssertions.kt`
Краткое назначение: assertions над `BuildResult`.

#### `PluginApplicationAssertions.kt`
Краткое назначение: assertions, подтверждающие корректное применение plugin’ов.

---

## 44. `wrapper/verification/`

```text
wrapper/
└── verification/
    ├── gradle-wrapper-policy.md
    └── gradle-wrapper-checksums.txt
```

### Назначение директории

Документация и policy для контроля Gradle Wrapper.

### Что должна делать

- фиксировать ожидания по wrapper version/checksum;
- помогать сопровождать wrapper updates;
- давать audit trail для изменений wrapper.

### Что не должна делать

- заменять реальный `gradle/wrapper` потребляющих проектов;
- хранить лишние артефакты wrapper runtime.

### Файлы

#### `gradle-wrapper-policy.md`
Краткое назначение: правила обновления и валидации wrapper.

#### `gradle-wrapper-checksums.txt`
Краткое назначение: reference checksum list или policy data для wrapper verification.

---

## 45. Сводные границы ответственности по слоям

### 45.1. Внешний слой
**Пути:**
- `src/main/kotlin/*.gradle.kts`

**Роль:**
Публичные plugin entrypoints.

**Правило:**
Только тонкая композиция и wiring.

### 45.2. Внутренний implementation слой
**Пути:**
- `src/main/kotlin/buildlogic/**`

**Роль:**
Основная реализация conventions, helpers, policies, tasks.

**Правило:**
Повторно используемая, тестируемая, не product-specific логика.

### 45.3. Документационный слой
**Пути:**
- `docs/**`
- `README.md`

**Роль:**
Объяснение и сопровождение build logic.

**Правило:**
Не дублировать исходный код, а объяснять его.

### 45.4. Test layer
**Пути:**
- `src/test/**`
- `src/functionalTest/**`
- `src/testFixtures/**`

**Роль:**
Проверяемость build logic.

**Правило:**
Unit tests — для pure logic.
Functional tests — для реального Gradle behavior.

### 45.5. Resource/policy layer
**Пути:**
- `src/main/resources/**`
- `wrapper/verification/**`

**Роль:**
Статические policy/configuration resources.

**Правило:**
Только то, что реально используется build logic или сопровождает его.

---

## 46. Обязательные правила размещения

1. Новый reusable plugin entrypoint MUST добавляться в `src/main/kotlin/` как отдельный `*.gradle.kts` файл.
2. Низкоуровневая логика MUST выноситься в `src/main/kotlin/buildlogic/**`, а не оставаться внутри entrypoint script.
3. Новый helper MUST размещаться в тематическом пакете, а не в общем `util/`, если есть более точная область.
4. Новый custom task MUST сопровождаться тестами.
5. Новый aggregate plugin MUST собираться из уже существующих base/capability layers, а не дублировать их логику.
6. Любой product-specific default SHOULD быть вынесен в конфигурацию потребляющего проекта, а не в reusable template.
7. Любой optional technology plugin SHOULD быть отдельным capability-layer plugin.
8. Все файлы в `resources/` MUST иметь обоснованную архитектурную роль.
9. Любая логика namespace/applicationId/versioning MUST быть тестируема.
10. Любой новый fixture MUST использоваться хотя бы одним functional test.

---

## 47. Что считается архитектурной ошибкой в этой структуре

Ниже перечислены типичные нарушения.

### Ошибка 1. Толстые `*.gradle.kts`
Если весь plugin написан прямо внутри precompiled script file и его невозможно нормально тестировать, это нарушение архитектуры.

### Ошибка 2. Смешение обязательных и опциональных зависимостей
Если базовый Android plugin внезапно тянет Compose, Hilt, Room и screenshot testing, это плохая граница ответственности.

### Ошибка 3. Product-specific defaults в reusable kit
Если в `buildlogic/android/AndroidApplicationIds.kt` зашит конкретный брендовый `applicationId`, это разрушает шаблонность.

### Ошибка 4. Неразличение unit и functional tests
Если проверки реального применения plugin’ов делаются только unit-тестами, защита от регрессий будет слабой.

### Ошибка 5. Размытый `util/`
Если всё подряд складывается в `util`, структура быстро деградирует.

### Ошибка 6. Неиспользуемые fixtures и ресурсы
Любой fixture или resource должен иметь подтверждаемую роль.

---

## 48. Рекомендуемый порядок внедрения структуры

Если структура создаётся с нуля, её лучше наполнять в следующем порядке:

1. Корневые файлы `build-logic`.
2. `docs/`.
3. `src/main/kotlin` с тремя базовыми plugins:
   - `project.android.application`
   - `project.android.library`
   - `project.kotlin.library`
4. `buildlogic/config`, `buildlogic/android`, `buildlogic/kotlin`, `buildlogic/util`.
5. `src/test`.
6. `src/functionalTest` и fixtures.
7. Compose capability layer.
8. Testing plugins.
9. Quality plugins.
10. Publish layer.
11. Aggregate plugins.
12. Binary plugins и template tooling только если они действительно нужны.

---

## 49. Итог

Эта структура задаёт `build-logic` как полноценную reusable build platform, а не как набор случайных convention scripts.

Её ключевые свойства:

- чёткое разделение слоёв;
- минимизация скрытых зависимостей;
- переносимость между проектами;
- тестируемость;
- расширяемость;
- пригодность как шаблон для будущих Android/Kotlin репозиториев.

Документ следует считать базовым регламентом для дальнейшего наполнения каталога `build-logic`.

## 50. Графическое представление структуры

```text
build-logic/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
│
├── docs/
│   ├── architecture.md
│   ├── plugin-catalog.md
│   ├── testing.md
│   ├── versioning-policy.md
│   ├── repositories-policy.md
│   └── migration-notes.md
│
├── scripts/
│   ├── verify-build-logic.sh
│   ├── run-functional-tests.sh
│   ├── sync-template-snippets.sh
│   └── check-gradle-wrapper.sh
│
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   ├── project.android.application.gradle.kts
│   │   │   ├── project.android.library.gradle.kts
│   │   │   ├── project.kotlin.library.gradle.kts
│   │   │   │
│   │   │   ├── project.android.compose.gradle.kts
│   │   │   ├── project.android.compose.material3.gradle.kts
│   │   │   ├── project.android.compose.navigation.gradle.kts
│   │   │   ├── project.android.compose.coil.gradle.kts
│   │   │   │
│   │   │   ├── project.kotlin.serialization.gradle.kts
│   │   │   ├── project.kotlin.ksp.gradle.kts
│   │   │   ├── project.kotlin.coroutines.gradle.kts
│   │   │   │
│   │   │   ├── project.android.hilt.gradle.kts
│   │   │   ├── project.android.room.gradle.kts
│   │   │   ├── project.android.work.gradle.kts
│   │   │   ├── project.android.baselineprofile.gradle.kts
│   │   │   │
│   │   │   ├── project.jvm.test.gradle.kts
│   │   │   ├── project.android.test.gradle.kts
│   │   │   ├── project.android.compose.test.gradle.kts
│   │   │   ├── project.android.screenshot.test.gradle.kts
│   │   │   │
│   │   │   ├── project.quality.android-lint.gradle.kts
│   │   │   ├── project.quality.detekt.gradle.kts
│   │   │   ├── project.quality.ktlint.gradle.kts
│   │   │   ├── project.quality.binary-compatibility.gradle.kts
│   │   │   ├── project.quality.dependency-analysis.gradle.kts
│   │   │   ├── project.quality.dokka.gradle.kts
│   │   │   │
│   │   │   ├── project.publish.maven.gradle.kts
│   │   │   ├── project.publish.signing.gradle.kts
│   │   │   ├── project.publish.metadata.gradle.kts
│   │   │   │
│   │   │   ├── project.android.feature.gradle.kts
│   │   │   ├── project.android.core-ui.gradle.kts
│   │   │   ├── project.android.data.gradle.kts
│   │   │   ├── project.android.domain.gradle.kts
│   │   │   ├── project.android.app-compose.gradle.kts
│   │   │   ├── project.kotlin.contracts.gradle.kts
│   │   │   ├── project.kotlin.tooling.gradle.kts
│   │   │   │
│   │   │   ├── project.settings.repositories.settings.gradle.kts
│   │   │   ├── project.settings.catalogs.settings.gradle.kts
│   │   │   ├── project.settings.toolchains.settings.gradle.kts
│   │   │   ├── project.settings.dependency-verification.settings.gradle.kts
│   │   │   │
│   │   │   └── buildlogic/
│   │   │       ├── config/
│   │   │       │   ├── BuildLogicProjectConfig.kt
│   │   │       │   ├── AndroidSdkConfig.kt
│   │   │       │   ├── JvmToolchainConfig.kt
│   │   │       │   ├── KotlinConfig.kt
│   │   │       │   ├── ComposeConfig.kt
│   │   │       │   ├── TestingConfig.kt
│   │   │       │   ├── LintConfig.kt
│   │   │       │   ├── PublishingConfig.kt
│   │   │       │   ├── RepositoriesConfig.kt
│   │   │       │   ├── SigningConfig.kt
│   │   │       │   └── VersioningConfig.kt
│   │   │       │
│   │   │       ├── catalog/
│   │   │       │   ├── VersionCatalogs.kt
│   │   │       │   ├── LibraryAliases.kt
│   │   │       │   ├── PluginAliases.kt
│   │   │       │   ├── BundleAliases.kt
│   │   │       │   └── CatalogAssertions.kt
│   │   │       │
│   │   │       ├── android/
│   │   │       │   ├── AndroidBaseConvention.kt
│   │   │       │   ├── AndroidApplicationConvention.kt
│   │   │       │   ├── AndroidLibraryConvention.kt
│   │   │       │   ├── AndroidComposeConvention.kt
│   │   │       │   ├── AndroidComposeMaterial3Convention.kt
│   │   │       │   ├── AndroidComposeNavigationConvention.kt
│   │   │       │   ├── AndroidComposeCoilConvention.kt
│   │   │       │   ├── AndroidHiltConvention.kt
│   │   │       │   ├── AndroidRoomConvention.kt
│   │   │       │   ├── AndroidWorkConvention.kt
│   │   │       │   ├── AndroidBaselineProfileConvention.kt
│   │   │       │   ├── AndroidTestingConvention.kt
│   │   │       │   ├── AndroidComposeTestingConvention.kt
│   │   │       │   ├── AndroidLintConvention.kt
│   │   │       │   ├── AndroidPackagingConvention.kt
│   │   │       │   ├── AndroidBuildTypes.kt
│   │   │       │   ├── AndroidProguard.kt
│   │   │       │   ├── AndroidManifestPlaceholders.kt
│   │   │       │   ├── AndroidResources.kt
│   │   │       │   ├── AndroidNamespace.kt
│   │   │       │   ├── AndroidApplicationIds.kt
│   │   │       │   ├── AndroidSigning.kt
│   │   │       │   ├── AndroidManagedDevices.kt
│   │   │       │   ├── AndroidDesugaring.kt
│   │   │       │   ├── AndroidBuildFeatures.kt
│   │   │       │   ├── AndroidComposeFlags.kt
│   │   │       │   └── AndroidSdkAccess.kt
│   │   │       │
│   │   │       ├── kotlin/
│   │   │       │   ├── KotlinJvmConvention.kt
│   │   │       │   ├── KotlinSerializationConvention.kt
│   │   │       │   ├── KotlinKspConvention.kt
│   │   │       │   ├── KotlinCoroutinesConvention.kt
│   │   │       │   ├── KotlinCompilerConfig.kt
│   │   │       │   ├── KotlinExplicitApi.kt
│   │   │       │   ├── KotlinOptIns.kt
│   │   │       │   ├── KotlinWarnings.kt
│   │   │       │   ├── KotlinTargets.kt
│   │   │       │   └── KotlinFreeCompilerArgs.kt
│   │   │       │
│   │   │       ├── java/
│   │   │       │   ├── JavaToolchains.kt
│   │   │       │   ├── JavaTargets.kt
│   │   │       │   ├── JavaSourcesJar.kt
│   │   │       │   ├── JavaDocsJar.kt
│   │   │       │   └── JavaCompatibility.kt
│   │   │       │
│   │   │       ├── testing/
│   │   │       │   ├── JvmTestConvention.kt
│   │   │       │   ├── AndroidTestConvention.kt
│   │   │       │   ├── ComposeTestConvention.kt
│   │   │       │   ├── ScreenshotTestConvention.kt
│   │   │       │   ├── TestDependencies.kt
│   │   │       │   ├── TestFixtures.kt
│   │   │       │   ├── GradleRunnerUtils.kt
│   │   │       │   ├── TemporaryDirectoryUtils.kt
│   │   │       │   └── FixtureProjectWriter.kt
│   │   │       │
│   │   │       ├── quality/
│   │   │       │   ├── AndroidLintConfig.kt
│   │   │       │   ├── DetektConvention.kt
│   │   │       │   ├── KtlintConvention.kt
│   │   │       │   ├── BinaryCompatibilityConvention.kt
│   │   │       │   ├── DependencyAnalysisConvention.kt
│   │   │       │   ├── DokkaConvention.kt
│   │   │       │   ├── QualityReports.kt
│   │   │       │   └── QualityBaselines.kt
│   │   │       │
│   │   │       ├── publish/
│   │   │       │   ├── MavenPublishConvention.kt
│   │   │       │   ├── SigningConvention.kt
│   │   │       │   ├── PublicationCoordinates.kt
│   │   │       │   ├── PomMetadata.kt
│   │   │       │   ├── PublicationVariants.kt
│   │   │       │   └── PublishingRepositories.kt
│   │   │       │
│   │   │       ├── aggregate/
│   │   │       │   ├── AndroidFeatureConvention.kt
│   │   │       │   ├── AndroidCoreUiConvention.kt
│   │   │       │   ├── AndroidDataConvention.kt
│   │   │       │   ├── AndroidDomainConvention.kt
│   │   │       │   ├── AndroidAppComposeConvention.kt
│   │   │       │   ├── KotlinContractsConvention.kt
│   │   │       │   └── KotlinToolingConvention.kt
│   │   │       │
│   │   │       ├── settings/
│   │   │       │   ├── SettingsRepositoriesConvention.kt
│   │   │       │   ├── SettingsCatalogsConvention.kt
│   │   │       │   ├── SettingsToolchainsConvention.kt
│   │   │       │   └── SettingsDependencyVerificationConvention.kt
│   │   │       │
│   │   │       ├── repositories/
│   │   │       │   ├── Repositories.kt
│   │   │       │   ├── GoogleAndMavenCentral.kt
│   │   │       │   ├── PluginRepositories.kt
│   │   │       │   └── DependencyVerification.kt
│   │   │       │
│   │   │       ├── properties/
│   │   │       │   ├── GradleProperties.kt
│   │   │       │   ├── Providers.kt
│   │   │       │   ├── Environment.kt
│   │   │       │   └── Secrets.kt
│   │   │       │
│   │   │       ├── tasks/
│   │   │       │   ├── PrintBuildLogicDiagnosticsTask.kt
│   │   │       │   ├── VerifyCatalogAliasesTask.kt
│   │   │       │   ├── VerifyAndroidNamespaceTask.kt
│   │   │       │   ├── VerifyPublishingCoordinatesTask.kt
│   │   │       │   ├── CheckTemplateConsistencyTask.kt
│   │   │       │   ├── DumpResolvedVersionsTask.kt
│   │   │       │   └── GenerateFixtureProjectTask.kt
│   │   │       │
│   │   │       ├── util/
│   │   │       │   ├── ProjectAccessors.kt
│   │   │       │   ├── Extensions.kt
│   │   │       │   ├── StringNormalization.kt
│   │   │       │   ├── Paths.kt
│   │   │       │   ├── Files.kt
│   │   │       │   ├── Providers.kt
│   │   │       │   ├── BuildTypes.kt
│   │   │       │   ├── PluginIds.kt
│   │   │       │   ├── ModuleKinds.kt
│   │   │       │   ├── GradleAttributes.kt
│   │   │       │   ├── Errors.kt
│   │   │       │   ├── Logging.kt
│   │   │       │   ├── Checks.kt
│   │   │       │   └── Deprecations.kt
│   │   │       │
│   │   │       ├── binary/
│   │   │       │   ├── plugin/
│   │   │       │   │   ├── BuildLogicRootPlugin.kt
│   │   │       │   │   ├── BuildLogicDiagnosticsPlugin.kt
│   │   │       │   │   └── BuildLogicTemplatePlugin.kt
│   │   │       │   ├── extension/
│   │   │       │   │   ├── BuildLogicExtension.kt
│   │   │       │   │   ├── AndroidConventionExtension.kt
│   │   │       │   │   └── PublishingConventionExtension.kt
│   │   │       │   └── registration/
│   │   │       │       └── PluginRegistration.kt
│   │   │       │
│   │   │       └── templates/
│   │   │           ├── comments/
│   │   │           │   ├── optional-plugin-marker-snippets.txt
│   │   │           │   ├── build-logic-scaffold-snippets.txt
│   │   │           │   └── repositories-policy-snippets.txt
│   │   │           ├── fixtures/
│   │   │           │   ├── minimal-android-app.gradle.kts.txt
│   │   │           │   ├── minimal-android-library.gradle.kts.txt
│   │   │           │   ├── minimal-kotlin-library.gradle.kts.txt
│   │   │           │   └── minimal-settings.gradle.kts.txt
│   │   │           └── docs/
│   │   │               ├── plugin-template.md.txt
│   │   │               └── module-onboarding.md.txt
│   │   │
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── gradle-plugins/
│   │       │       ├── buildlogic.root.properties
│   │       │       ├── buildlogic.diagnostics.properties
│   │       │       └── buildlogic.template.properties
│   │       ├── lint/
│   │       │   ├── lint.xml
│   │       │   └── baseline.xml
│   │       ├── detekt/
│   │       │   ├── detekt.yml
│   │       │   └── baseline.xml
│   │       ├── publish/
│   │       │   ├── pom-template.xml
│   │       │   └── signing-policy.properties
│   │       ├── room/
│   │       │   └── room-schema-policy.properties
│   │       ├── quality/
│   │       │   └── dependency-analysis-settings.json
│   │       ├── templates/
│   │       │   └── default-module-readme.md
│   │       └── diagnostics/
│   │           └── build-logic-banner.txt
│   │
│   ├── test/
│   │   └── kotlin/
│   │       └── buildlogic/
│   │           ├── android/
│   │           │   ├── AndroidNamespaceTest.kt
│   │           │   ├── AndroidApplicationIdsTest.kt
│   │           │   ├── AndroidBuildTypesTest.kt
│   │           │   ├── AndroidResourcesTest.kt
│   │           │   ├── AndroidPackagingConventionTest.kt
│   │           │   └── AndroidSdkAccessTest.kt
│   │           ├── catalog/
│   │           │   ├── VersionCatalogsTest.kt
│   │           │   ├── PluginAliasesTest.kt
│   │           │   ├── LibraryAliasesTest.kt
│   │           │   └── CatalogAssertionsTest.kt
│   │           ├── kotlin/
│   │           │   ├── KotlinCompilerConfigTest.kt
│   │           │   ├── KotlinOptInsTest.kt
│   │           │   ├── KotlinWarningsTest.kt
│   │           │   └── KotlinTargetsTest.kt
│   │           ├── quality/
│   │           │   ├── AndroidLintConfigTest.kt
│   │           │   ├── DetektConventionTest.kt
│   │           │   └── QualityBaselinesTest.kt
│   │           ├── publish/
│   │           │   ├── PublicationCoordinatesTest.kt
│   │           │   └── PomMetadataTest.kt
│   │           ├── util/
│   │           │   ├── StringNormalizationTest.kt
│   │           │   ├── PathsTest.kt
│   │           │   ├── ProvidersTest.kt
│   │           │   └── ChecksTest.kt
│   │           └── tasks/
│   │               ├── VerifyCatalogAliasesTaskTest.kt
│   │               ├── VerifyAndroidNamespaceTaskTest.kt
│   │               └── CheckTemplateConsistencyTaskTest.kt
│   │
│   ├── functionalTest/
│   │   ├── kotlin/
│   │   │   └── buildlogic/
│   │   │       ├── AndroidApplicationPluginFunctionalTest.kt
│   │   │       ├── AndroidLibraryPluginFunctionalTest.kt
│   │   │       ├── KotlinLibraryPluginFunctionalTest.kt
│   │   │       ├── ComposePluginFunctionalTest.kt
│   │   │       ├── ComposeMaterial3PluginFunctionalTest.kt
│   │   │       ├── ComposeNavigationPluginFunctionalTest.kt
│   │   │       ├── SerializationPluginFunctionalTest.kt
│   │   │       ├── KspPluginFunctionalTest.kt
│   │   │       ├── HiltPluginFunctionalTest.kt
│   │   │       ├── RoomPluginFunctionalTest.kt
│   │   │       ├── WorkPluginFunctionalTest.kt
│   │   │       ├── AndroidTestPluginFunctionalTest.kt
│   │   │       ├── ComposeTestPluginFunctionalTest.kt
│   │   │       ├── QualityPluginsFunctionalTest.kt
│   │   │       ├── PublishPluginsFunctionalTest.kt
│   │   │       ├── AggregatePluginsFunctionalTest.kt
│   │   │       ├── SettingsPluginsFunctionalTest.kt
│   │   │       └── BinaryPluginsFunctionalTest.kt
│   │   └── resources/
│   │       └── fixtures/
│   │           ├── android-application/
│   │           │   ├── settings.gradle.kts
│   │           │   ├── build.gradle.kts
│   │           │   └── app/build.gradle.kts
│   │           ├── android-library/
│   │           │   ├── settings.gradle.kts
│   │           │   ├── build.gradle.kts
│   │           │   └── core/build.gradle.kts
│   │           ├── android-compose-library/
│   │           │   ├── settings.gradle.kts
│   │           │   ├── build.gradle.kts
│   │           │   └── feature/build.gradle.kts
│   │           ├── kotlin-library/
│   │           │   ├── settings.gradle.kts
│   │           │   ├── build.gradle.kts
│   │           │   └── contracts/build.gradle.kts
│   │           ├── android-hilt/
│   │           ├── android-room/
│   │           ├── android-work/
│   │           ├── android-publish/
│   │           ├── settings-plugins/
│   │           └── binary-plugins/
│   │
│   └── testFixtures/
│       └── kotlin/
│           └── buildlogic/
│               ├── FixtureProjectBuilder.kt
│               ├── GradleTestKitProject.kt
│               ├── TemporaryDirectoryExtension.kt
│               ├── FileTreeAssertions.kt
│               ├── BuildResultAssertions.kt
│               └── PluginApplicationAssertions.kt
│
└── wrapper/
    └── verification/
        ├── gradle-wrapper-policy.md
        └── gradle-wrapper-checksums.txt
```