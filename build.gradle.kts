plugins {
    `java-library`
    `maven-publish`
    kotlin("jvm") version "2.5.0"
}

group = "kr.livstudio"
version = "1.0.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    val springVersion = "7.1.1"
    val servletApi = "jakarta.servlet:jakarta.servlet-api:6.1.0"

    api("org.springframework.boot:spring-boot-autoconfigure:4.2.1")
    api("org.springframework:spring-webmvc:$springVersion")
    compileOnly(servletApi)
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.23")

    testImplementation("tools.jackson.core:jackson-databind:3.3.1")
    testImplementation("org.springframework:spring-test:$springVersion")
    testImplementation(servletApi)
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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
