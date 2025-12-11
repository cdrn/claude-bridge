plugins {
    kotlin("jvm") version "1.9.22"
    id("java")
}

group = "com.claudebridge"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.runelite.net")
}

dependencies {
    // RuneLite dependencies
    compileOnly("net.runelite:client:latest.release")

    // Kotlin stdlib
    implementation(kotlin("stdlib"))

    // HTTP server - Javalin
    implementation("io.javalin:javalin:5.6.3")

    // Logging (SLF4J is provided by RuneLite)
    compileOnly("org.slf4j:slf4j-api:1.7.36")

    // JSON serialization
    implementation("com.google.code.gson:gson:2.10.1")

    // Annotations
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs = listOf("-Xjvm-default=all")
    }
}

tasks.register<Jar>("plugin") {
    archiveBaseName.set("claude-bridge")
    from(sourceSets.main.get().output)
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
