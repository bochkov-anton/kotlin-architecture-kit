package buildlogic.android

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project

/**
 * Применяет общий Android baseline к уже выбранному Android DSL extension.
 *
 * Этот слой отвечает только за shared-конфигурацию Android-модуля.
 * Он задаёт единые базовые defaults и не должен подменять собой
 * специализированные convention-слои.
 */
internal fun Project.configureAndroidBase(
    extension: CommonExtension,
    parameters: AndroidBaseConventionParameters,
) {
    parameters.validate(modulePath = path)

    extension.apply {
        compileSdk = parameters.compileSdk
        enableKotlin = parameters.enableBuiltInKotlin

        parameters.namespace.normalizedOrNull()?.let { configuredNamespace ->
            namespace = configuredNamespace
        }

        parameters.ndkVersion.normalizedOrNull()?.let { configuredNdkVersion ->
            ndkVersion = configuredNdkVersion
        }

        defaultConfig.apply {
            minSdk = parameters.minSdk
        }

        compileOptions.apply {
            sourceCompatibility = parameters.javaVersion
            targetCompatibility = parameters.javaVersion
        }

        buildFeatures.apply {
            buildConfig = parameters.generateBuildConfig
        }

        packaging.apply {
            resources.excludes.addAll(parameters.packaging.resourceExcludes)
            resources.pickFirsts.addAll(parameters.packaging.resourcePickFirsts)
            resources.merges.addAll(parameters.packaging.resourceMerges)

            parameters.packaging.useLegacyJniPackaging?.let { enabled ->
                jniLibs.useLegacyPackaging = enabled
            }
        }
    }
}

/**
 * Явная модель входных параметров для общего Android baseline.
 *
 * Здесь хранятся только shared-настройки, которые допустимы как общая база
 * для Android-модулей. Всё, что относится к тестированию, отдельным типам
 * модулей или опциональным технологиям, должно конфигурироваться вне этого файла.
 */
internal data class AndroidBaseConventionParameters(
    /**
     * Android API level, против которого компилируется модуль.
     */
    val compileSdk: Int,

    /**
     * Минимальный Android API level, который модуль обязан поддерживать.
     */
    val minSdk: Int,

    /**
     * Namespace production-кода модуля.
     *
     * Параметр остаётся опциональным, чтобы namespace мог задаваться внешним
     * конфигурационным слоем.
     */
    val namespace: String? = null,

    /**
     * Java baseline для Android compile options.
     */
    val javaVersion: JavaVersion = JavaVersion.VERSION_17,

    /**
     * Явное состояние встроенной Kotlin-поддержки для модуля.
     */
    val enableBuiltInKotlin: Boolean = true,

    /**
     * Флаг генерации BuildConfig.
     */
    val generateBuildConfig: Boolean = false,

    /**
     * Зафиксированная версия NDK.
     *
     * Параметр задаётся только тогда, когда модулю действительно нужна
     * воспроизводимая NDK-конфигурация.
     */
    val ndkVersion: String? = null,

    /**
     * Базовые packaging-правила для Android baseline.
     */
    val packaging: AndroidPackagingParameters = AndroidPackagingParameters(),
)

/**
 * Packaging-настройки, применяемые как единый policy block.
 */
internal data class AndroidPackagingParameters(
    /**
     * Паттерны ресурсов, которые должны быть исключены из итогового пакета.
     */
    val resourceExcludes: Set<String> = DEFAULT_RESOURCE_EXCLUDES,

    /**
     * Паттерны ресурсов, для которых должен быть сохранён первый найденный файл.
     */
    val resourcePickFirsts: Set<String> = emptySet(),

    /**
     * Паттерны ресурсов, которые должны быть объединены при packaging.
     */
    val resourceMerges: Set<String> = emptySet(),

    /**
     * Явное переопределение режима legacy JNI packaging.
     *
     * Значение `null` означает, что базовый слой не меняет это поведение.
     */
    val useLegacyJniPackaging: Boolean? = null,
)

/**
 * Валидирует параметры до применения к Android DSL.
 *
 * Проверка выполняется заранее, чтобы ошибка конфигурации была обнаружена
 * до частичного изменения extension.
 */
private fun AndroidBaseConventionParameters.validate(modulePath: String) {
    require(compileSdk > 0) {
        "Android compileSdk MUST be greater than 0. module=$modulePath, actual=$compileSdk"
    }

    require(minSdk > 0) {
        "Android minSdk MUST be greater than 0. module=$modulePath, actual=$minSdk"
    }

    require(compileSdk >= minSdk) {
        "Android compileSdk MUST be greater than or equal to minSdk. module=$modulePath, compileSdk=$compileSdk, minSdk=$minSdk"
    }

    require(packaging.resourceExcludes.intersect(packaging.resourcePickFirsts).isEmpty()) {
        "Android packaging excludes and pickFirsts MUST NOT overlap. module=$modulePath"
    }

    require(packaging.resourceExcludes.intersect(packaging.resourceMerges).isEmpty()) {
        "Android packaging excludes and merges MUST NOT overlap. module=$modulePath"
    }

    require(packaging.resourcePickFirsts.intersect(packaging.resourceMerges).isEmpty()) {
        "Android packaging pickFirsts and merges MUST NOT overlap. module=$modulePath"
    }
}

/**
 * Нормализует optional string-параметр для Android DSL.
 */
private fun String?.normalizedOrNull(): String? =
    this
        ?.trim()
        ?.takeIf { value -> value.isNotEmpty() }

/**
 * Базовый набор META-INF исключений для общего packaging baseline.
 */
private val DEFAULT_RESOURCE_EXCLUDES: Set<String> = setOf(
    "/META-INF/{AL2.0,LGPL2.1}",
)
