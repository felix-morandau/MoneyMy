plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(project(":common"))

    // Not gateway-exposed; web starter is kept for the actuator/metrics HTTP endpoints only.
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    implementation("org.flywaydb:flyway-core")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")

    // TODO add once implemented: gRPC server for Banking Service (net.devh:grpc-server-spring-boot-starter),
    // SQS outbox publisher (io.awspring.cloud:spring-cloud-aws-starter-sqs)

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
