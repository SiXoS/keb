plugins {
    kotlin("jvm") version "2.2.20"
}

repositories {
    mavenCentral()
    mavenLocal()
}

kotlin {
    jvmToolchain(24)
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

dependencies {
    implementation(gradleApi())
    implementation("org.ow2.asm:asm:9.9")
    implementation("org.ow2.asm:asm-tree:9.9")
    implementation("org.jetbrains.kotlin:kotlin-metadata-jvm:2.2.20")
    testImplementation("org.junit.platform:junit-platform-launcher")
    testImplementation("org.junit.jupiter:junit-jupiter-engine:5.14.0")
    testImplementation("org.assertj:assertj-core:3.27.6")
    testImplementation("com.approvaltests:approvaltests:25.4.3")
}