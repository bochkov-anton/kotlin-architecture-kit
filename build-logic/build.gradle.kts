@file:Suppress("UnstableApiUsage")

import org.gradle.api.JavaVersion
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.gradle.plugin.use.PluginDependency

/**
 * build-logic/build.gradle.kts
 *
 * НАЗНАЧЕНИЕ
 * ----------
 * Этот build script MUST быть корневой точкой конфигурации отдельной
 * infrastructure-сборки `build-logic`.
 *
 * Он отвечает за:
 * - включение поддержки Kotlin DSL convention plugins;
 * - подготовку classpath для external Gradle plugins,
 *   которые будут применяться внутри precompiled script plugins;
 * - фиксацию общих параметров самой build-logic сборки.
 *
 * Этот файл MUST NOT:
 * - содержать product/runtime-код приложения;
 * - дублировать конфигурацию feature/data/domain модулей;
 * - превращаться в свалку модуль-специфических исключений.
 *
 * ВАЖНО
 * -----
 * В precompiled script plugins НЕЛЬЗЯ использовать
 * `version("...")` и `apply false` для external plugins.
 * Поэтому все external plugin artifacts MUST попадать
 * на implementation classpath именно этого проекта.
 */

plugins {
    /**
     * `kotlin-dsl` MUST быть базовым плагином для build-logic,
     * потому что он:
     * - включает поддержку Kotlin-based build logic;
     * - включает поддержку precompiled script plugins;
     * - настраивает окружение для разработки Gradle logic на Kotlin.
     */
    `kotlin-dsl`
}

group = "ru.storozhx.autojournal.buildlogic"
description = "Project-specific Gradle convention plugins and shared build logic for Storozh"

/**
 * Toolchain для САМОЙ build-logic сборки.
 *
 * Здесь выбран Java 17 как безопасный baseline для современного Android/AGP 9.x.
 * Если весь проект у тебя будет стандартизован на Java 21,
 * здесь SHOULD быть выставлено то же значение.
 */
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

/**
 * Получаем version catalog вручную.
 *
 * Это надёжнее для alias-ов в стиле:
 * - android-application
 * - kgp-jvm
 * - hilt-android
 * - androidx-room
 *
 * чем опираться на generated nested accessors вроде:
 * libs.plugins.android.application
 * libs.plugins.kgp.jvm
 * libs.plugins.hilt.android
 */
val libsCatalog = extensions
    .getByType<VersionCatalogsExtension>()
    .named("libs")

/**
 * Преобразует plugin alias из version catalog
 * в plugin marker dependency:
 *
 *   <plugin-id>:<plugin-id>.gradle.plugin:<version>
 *
 * Это MUST использоваться для external plugins,
 * которые нужны precompiled convention plugins внутри build-logic.
 */
fun DependencyHandler.pluginMarker(alias: String): Provider<String> {
    val pluginProvider = libsCatalog
        .findPlugin(alias)
        .orElseThrow {
            IllegalArgumentException(
                "Plugin alias '$alias' was not found in gradle/libs.versions.toml"
            )
        }

    return pluginProvider.map { dependency: PluginDependency ->
        val version = dependency.version.requiredVersion

        require(version.isNotBlank()) {
            "Plugin alias '$alias' MUST declare an explicit version in libs.versions.toml"
        }

        "${dependency.pluginId}:${dependency.pluginId}.gradle.plugin:$version"
    }
}

dependencies {
    // Android
    implementation(pluginMarker("android-application"))
    implementation(pluginMarker("android-library"))

    // Kotlin / Compose / Serialization
    implementation(pluginMarker("kgp-jvm"))
    implementation(pluginMarker("kotlin-compose"))
    implementation(pluginMarker("kotlin-serialization"))

    // Codegen / DI / DB
    implementation(pluginMarker("ksp"))
    implementation(pluginMarker("hilt-android"))
    implementation(pluginMarker("androidx-room"))
}