import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    application
    java

    alias(libs.plugins.spotless)
    alias(libs.plugins.errorprone)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainModule = "moe.liminal.partlib"
    mainClass = "moe.liminal.partlib.Main"

    applicationDefaultJvmArgs =
        listOf(
            "--enable-native-access=ALL-UNNAMED",
            "--add-modules=ALL-MODULE-PATH",
        )
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    errorprone(libs.errorprone.core)
    errorprone(libs.nullaway)
    compileOnly(libs.jspecify)

    testImplementation(libs.assertj.core)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    implementation(libs.jaybird)
    runtimeOnly(libs.jaybird.native)

    implementation(libs.jackson.databind)
    implementation(libs.kdl4j)

    implementation(libs.classgraph)
    implementation(libs.picocli)

    runtimeOnly(libs.jakarta.annotation.api)

    mockitoAgent(libs.mockito.core) {
        isTransitive = false
    }
}

spotless {
    java {
        target("src/**/*.java")
        licenseHeader("// SPDX-License-Identifier: MPL-2.0")
        palantirJavaFormat()
        trimTrailingWhitespace()
        endWithNewline()
    }

    kotlinGradle {
        ktlint()
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25

    options.errorprone {
        disableAllChecks = true

        check("NullAway", net.ltgt.gradle.errorprone.CheckSeverity.ERROR)
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")

        // picocli assigns these by reflection after construction, so they are never "uninitialized".
        option(
            "NullAway:ExcludedFieldAnnotations",
            listOf(
                "picocli.CommandLine.Option",
                "picocli.CommandLine.Parameters",
                "picocli.CommandLine.Mixin",
                "picocli.CommandLine.Spec",
                "picocli.CommandLine.ParentCommand",
            ).joinToString(","),
        )
    }
}

tasks.named<JavaCompile>("compileTestJava") {
    modularity.inferModulePath = false
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    modularity.inferModulePath = false

    jvmArgs(
        "--enable-native-access=ALL-UNNAMED",
        "-Xshare:off",
        "-javaagent:${mockitoAgent.asPath}",
    )

    testLogging {
        events("started", "passed", "skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
        showStandardStreams = true
    }
}
