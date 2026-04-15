package buildlogic.android

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.TestOptions
import com.android.build.api.dsl.TestedExtension
import org.gradle.api.Project

/**
 * Применяет общий Android testing baseline к tested Android-модулю.
 *
 * Этот слой отвечает только за shared testing-конфигурацию, которая одинаково
 * применима к Android application и Android library модулям:
 * - test namespace;
 * - test build type;
 * - instrumentation runner и его аргументы;
 * - общие testOptions;
 * - базовые unit test defaults.
 *
 * Функция НЕ должна:
 * - подменять собой base Android convention;
 * - конфигурировать app-specific или library-specific production DSL;
 * - настраивать managed devices;
 * - настраивать Compose UI testing;
 * - добавлять test dependencies или androidTestUtil зависимости.
 */
internal fun Project.configureAndroidTesting(
    extension: ApplicationExtension,
    parameters: AndroidTestingConventionParameters,
) {
    parameters.validate(modulePath = path)

    extension.applySharedAndroidTesting(
        modulePath = path,
        mainNamespace = extension.namespace,
        parameters = parameters,
    )
}

/**
 * Применяет общий Android testing baseline к tested Android library-модулю.
 *
 * Реализация намеренно повторяет только wiring на верхнем уровне, чтобы
 * сохранить явную типовую границу и не смешивать tested DSL с base DSL.
 */
internal fun Project.configureAndroidTesting(
    extension: LibraryExtension,
    parameters: AndroidTestingConventionParameters,
) {
    parameters.validate(modulePath = path)

    extension.applySharedAndroidTesting(
        modulePath = path,
        mainNamespace = extension.namespace,
        parameters = parameters,
    )
}

/**
 * Явная модель входных параметров для shared Android testing setup.
 *
 * Здесь должны находиться только те настройки, которые относятся именно
 * к test DSL tested Android-модулей. Production-конфигурация и dependency
 * wiring должны оставаться в других слоях build-logic.
 */
internal data class AndroidTestingConventionParameters(
    /**
     * Namespace для androidTest и unit test компонентов.
     *
     * Если значение не задано, testing layer не переопределяет текущее состояние DSL.
     */
    val testNamespace: String? = null,

    /**
     * Build type, который должен использоваться для instrumented tests.
     *
     * Если значение не задано, сохраняется стандартное поведение Android plugin.
     */
    val testBuildType: String? = null,

    /**
     * Полное имя instrumentation runner.
     *
     * Значение по умолчанию задаёт безопасный baseline для AndroidX-based test setup.
     * Пользователь MAY переопределить его или передать `null`, если runner должен
     * назначаться в другом слое.
     */
    val instrumentationRunner: String? = DEFAULT_TEST_INSTRUMENTATION_RUNNER,

    /**
     * Дополнительные аргументы instrumentation runner.
     *
     * Ключи MUST быть непустыми. Значения остаются как есть, поскольку часть runner-ов
     * допускает пустые строки как осознанное значение аргумента.
     */
    val instrumentationRunnerArguments: Map<String, String> = emptyMap(),

    /**
     * Флаг отключения анимаций при instrumented test запуске из командной строки.
     *
     * `null` означает, что testing layer не переопределяет текущее значение DSL.
     */
    val disableAnimations: Boolean? = null,

    /**
     * Политика запуска instrumented tests.
     *
     * `null` означает, что testing layer не переопределяет execution mode DSL.
     */
    val execution: AndroidTestExecutionMode? = null,

    /**
     * Shared policy для local unit tests.
     */
    val unitTests: AndroidUnitTestParameters = AndroidUnitTestParameters(),
)

/**
 * Базовые параметры unit test execution.
 *
 * Эти флаги относятся только к поведению unit tests и не должны использоваться
 * для конфигурации androidTest, managed devices или Compose test stack.
 */
internal data class AndroidUnitTestParameters(
    /**
     * Разрешает unit tests использовать merged Android resources, assets и manifest.
     *
     * `null` означает, что testing layer не вмешивается в текущее состояние DSL.
     */
    val includeAndroidResources: Boolean? = null,

    /**
     * Определяет, должны ли немокнутые вызовы из android.jar возвращать
     * значения по умолчанию вместо исключений.
     *
     * `null` означает, что testing layer не вмешивается в текущее состояние DSL.
     */
    val returnDefaultValues: Boolean? = null,
)

/**
 * Поддерживаемые execution modes для instrumented tests.
 *
 * Значения намеренно ограничены теми режимами, которые имеют явный и понятный
 * смысл на уровне shared testing policy.
 */
internal enum class AndroidTestExecutionMode(
    internal val dslValue: String,
) {
    /**
     * Стандартный запуск тестов без on-device orchestration.
     */
    HOST("HOST"),

    /**
     * Запуск instrumented tests через Android Test Orchestrator.
     *
     * Этот режим влияет только на DSL execution mode и НЕ добавляет нужные
     * зависимости автоматически.
     */
    ANDROID_TEST_ORCHESTRATOR("ANDROID_TEST_ORCHESTRATOR"),
}

/**
 * Общая точка применения testing baseline к tested Android-модулю.
 *
 * Здесь intentionally объединяется только shared testing DSL и больше ничего.
 */
private fun ApplicationExtension.applySharedAndroidTesting(
    modulePath: String,
    mainNamespace: String?,
    parameters: AndroidTestingConventionParameters,
) {
    applySharedTestedExtension(
        modulePath = modulePath,
        mainNamespace = mainNamespace,
        parameters = parameters,
    )
    applySharedInstrumentationDefaults(parameters)
    applySharedTestOptions(parameters)
}

/**
 * Общая точка применения testing baseline к tested Android library-модулю.
 */
private fun LibraryExtension.applySharedAndroidTesting(
    modulePath: String,
    mainNamespace: String?,
    parameters: AndroidTestingConventionParameters,
) {
    applySharedTestedExtension(
        modulePath = modulePath,
        mainNamespace = mainNamespace,
        parameters = parameters,
    )
    applySharedInstrumentationDefaults(parameters)
    applySharedTestOptions(parameters)
}

/**
 * Применяет свойства, которые принадлежат tested extension и не относятся
 * к production DSL.
 */
private fun TestedExtension.applySharedTestedExtension(
    modulePath: String,
    mainNamespace: String?,
    parameters: AndroidTestingConventionParameters,
) {
    parameters.testNamespace.normalizedOrNull()?.let { configuredTestNamespace ->
        val normalizedMainNamespace = mainNamespace.normalizedOrNull()

        require(configuredTestNamespace != normalizedMainNamespace) {
            "Android testNamespace MUST NOT be identical to the main namespace. module=$modulePath, namespace=$normalizedMainNamespace, testNamespace=$configuredTestNamespace"
        }

        testNamespace = configuredTestNamespace
    }

    parameters.testBuildType.normalizedOrNull()?.let { configuredTestBuildType ->
        testBuildType = configuredTestBuildType
    }
}

/**
 * Применяет instrumentation baseline через defaultConfig tested Android-модуля.
 *
 * Здесь intentionally настраиваются только runner и runner arguments.
 */
private fun CommonExtension.applySharedInstrumentationDefaults(
    parameters: AndroidTestingConventionParameters,
) {
    defaultConfig.apply {
        parameters.instrumentationRunner.normalizedOrNull()?.let { configuredRunner ->
            testInstrumentationRunner = configuredRunner
        }

        if (parameters.instrumentationRunnerArguments.isNotEmpty()) {
            testInstrumentationRunnerArguments.putAll(parameters.instrumentationRunnerArguments)
        }
    }
}

/**
 * Применяет общие testOptions к Android application-модулю.
 */
private fun ApplicationExtension.applySharedTestOptions(
    parameters: AndroidTestingConventionParameters,
) {
    testOptions.applySharedTestOptions(parameters)
}

/**
 * Применяет общие testOptions к Android library-модулю.
 */
private fun LibraryExtension.applySharedTestOptions(
    parameters: AndroidTestingConventionParameters,
) {
    testOptions.applySharedTestOptions(parameters)
}

/**
 * Применяет общие testOptions и unit test policy.
 *
 * Этот слой НЕ трогает managed devices и НЕ конфигурирует отдельные test tasks.
 */
private fun TestOptions.applySharedTestOptions(
    parameters: AndroidTestingConventionParameters,
) {
    parameters.disableAnimations?.let { disabled ->
        animationsDisabled = disabled
    }

    parameters.execution?.let { executionMode ->
        execution = executionMode.dslValue
    }

    unitTests.apply {
        parameters.unitTests.includeAndroidResources?.let { enabled ->
            isIncludeAndroidResources = enabled
        }

        parameters.unitTests.returnDefaultValues?.let { enabled ->
            isReturnDefaultValues = enabled
        }
    }
}

/**
 * Валидирует параметры до применения к Android testing DSL.
 *
 * Проверка intentionally ограничена только теми условиями, которые относятся
 * к testing-layer и не требуют знаний о production-конфигурации модуля.
 */
private fun AndroidTestingConventionParameters.validate(modulePath: String) {
    instrumentationRunnerArguments.keys.forEach { argumentKey ->
        require(argumentKey.isNotBlank()) {
            "Android instrumentation runner argument keys MUST NOT be blank. module=$modulePath"
        }
    }
}

/**
 * Нормализует optional string-параметр для Android testing DSL.
 *
 * Пустые строки и значения, состоящие только из пробелов, интерпретируются
 * как отсутствие явной конфигурации.
 */
private fun String?.normalizedOrNull(): String? =
    this
        ?.trim()
        ?.takeIf { value -> value.isNotEmpty() }

/**
 * Безопасный runner по умолчанию для AndroidX-based instrumented tests.
 */
private const val DEFAULT_TEST_INSTRUMENTATION_RUNNER =
    "androidx.test.runner.AndroidJUnitRunner"
