plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "backend"

include(
    "common",
    "user-service",
    "banking-service",
    "notification-service",
    "transaction-service",
)
