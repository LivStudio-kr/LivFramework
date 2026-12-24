plugins {
    `java-library`
    `maven-publish`
    kotlin("jvm") version "2.5.0"
}

group = "kr.livstudio.framework"
version = "1.0.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    api("org.springframework.boot:spring-boot-autoconfigure:4.2.1")
    api("org.springframework:spring-webmvc:7.1.1")
    compileOnly("jakarta.servlet:jakarta.servlet-api:6.1.0")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.23")
    testImplementation("tools.jackson.core:jackson-databind:3.3.1")
    testImplementation("org.springframework:spring-test:7.1.1")
    testImplementation("jakarta.servlet:jakarta.servlet-api:6.1.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/livstudio-kr/LivFramework")
            credentials(PasswordCredentials::class)
        }
    }
}
