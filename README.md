# Install LivFramework

Use Java 25 or later. Add your GitHub username and a [personal access token (classic)](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry) with `read:packages` access to `~/.gradle/gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_TOKEN
```

Add the repository and dependency to your app's `build.gradle.kts`, then sync Gradle.

```kotlin
repositories {
    mavenCentral()
    maven {
        url = uri("https://maven.pkg.github.com/livstudio-kr/LivFramework")
        content { includeGroup("kr.livstudio") }
        credentials {
            username = providers.gradleProperty("gpr.user").orNull
            password = providers.gradleProperty("gpr.key").orNull
        }
    }
}

dependencies {
    implementation("kr.livstudio:liv-framework:1.0.0")
}
```
