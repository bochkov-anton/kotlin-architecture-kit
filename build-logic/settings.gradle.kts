/**
 * build-logic/settings.gradle.kts
 *
 * Этот settings-файл описывает отдельную Gradle build-сборку `build-logic`,
 * которая подключается из корневого проекта через:
 *
 * pluginManagement {
 *     includeBuild("build-logic")
 * }
 *
 * НАЗНАЧЕНИЕ
 * ----------
 * Данная сборка MUST быть изолированным контейнером для project-specific
 * convention plugins и вспомогательной build-логики.
 *
 * Эта сборка MUST NOT содержать product/runtime-код приложения.
 * Эта сборка MUST NOT дублировать предметные модули apps / foundation /
 * platform / contracts / contexts.
 *
 * ОТВЕТСТВЕННОСТЬ
 * ---------------
 * build-logic MUST:
 * - предоставлять общие convention plugins;
 * - использовать единый набор репозиториев для plugin resolution и dependency resolution;
 * - переиспользовать version catalog корневого проекта;
 * - оставаться инфраструктурным слоем, а не слоем бизнес-логики.
 *
 * ПРИМЕЧАНИЕ
 * ----------
 * Каталог версий импортируется из корневого `gradle/libs.versions.toml`.
 * Это позволяет build-logic и основному проекту использовать одну и ту же
 * точку правды для версий плагинов и библиотек.
 */

rootProject.name = "build-logic"

/**
 * pluginManagement управляет тем,
 * откуда Gradle будет резолвить плагины,
 * применяемые внутри самой сборки build-logic.
 *
 * Здесь MUST быть перечислены только доверенные и реально используемые
 * репозитории для плагинов.
 */
pluginManagement {
    repositories {
        /**
         * Google Maven MUST присутствовать,
         * если build-logic работает с Android Gradle Plugin
         * и Android-экосистемой.
         */
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }

        /**
         * Maven Central SHOULD быть доступен для резолвинга
         * связанных plugin artifacts и вспомогательных зависимостей.
         */
        mavenCentral()

        /**
         * Gradle Plugin Portal MUST быть доступен
         * для стандартного разрешения Gradle plugins.
         */
        gradlePluginPortal()
    }
}

/**
 * dependencyResolutionManagement управляет обычными зависимостями
 * самой сборки build-logic.
 *
 * Даже если сейчас build-logic состоит из одного проекта,
 * централизованная декларация репозиториев SHOULD быть включена сразу,
 * чтобы не расползалась локальная repositories-конфигурация по build scripts.
 */
dependencyResolutionManagement {
    /**
     * FAIL_ON_PROJECT_REPOS MUST запрещать объявление repositories
     * в отдельных build.gradle.kts внутри build-logic.
     *
     * Это делает конфигурацию предсказуемой и централизованной.
     */
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        /**
         * Google Maven нужен для Android toolchain / AGP artifacts.
         */
        google()

        /**
         * Maven Central является основным репозиторием
         * для большинства библиотек JVM/Kotlin ecosystem.
         */
        mavenCentral()

        /**
         * Gradle Plugin Portal добавлен также и сюда,
         * потому что некоторые plugin-related artifacts и build dependencies
         * в инфраструктурной сборке удобнее резолвить централизованно.
         *
         * При желании в будущем этот список MAY быть ужесточён,
         * если появится цель максимально ограничить источники зависимостей.
         */
        gradlePluginPortal()
    }

    versionCatalogs {
        /**
         * Единый version catalog MUST импортироваться из корня проекта,
         * чтобы build-logic использовал те же aliases и версии,
         * что и основной build.
         *
         * ВАЖНО:
         * - путь указан относительно директории build-logic/;
         * - файл должен существовать в корне по пути:
         *   <root>/gradle/libs.versions.toml
         */
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}