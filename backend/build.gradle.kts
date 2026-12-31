plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
}

allprojects {
    group = "com.moneymy"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    pluginManager.withPlugin("java") {
        configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get()))
            }
        }

        dependencies {
            "compileOnly"(libs.lombok)
            "annotationProcessor"(libs.lombok)
            "testCompileOnly"(libs.lombok)
            "testAnnotationProcessor"(libs.lombok)
        }

        tasks.withType<Test> {
            useJUnitPlatform()
        }
    }
}
