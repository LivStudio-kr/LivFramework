plugins {
    `java-library`
    kotlin("jvm") version "2.5.0"
}

group = "kr.livstudio.framework"
version = "0.1.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
}

dependencies {
    api("org.springframework.boot:spring-boot-autoconfigure:4.2.1")
    api("org.springframework:spring-webmvc:7.1.1")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.23")
    testImplementation("tools.jackson.core:jackson-databind:3.3.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

tasks.test {
    useJUnitPlatform()
}
