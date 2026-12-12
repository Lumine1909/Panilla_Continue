plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    compileOnly(project(":panilla-api"))
    paperweight.paperDevBundle("26.3.build.273-stable")
    implementation(libs.item.nbt.api)
}

java {
    // Paper 26.x ships Java 25 class files, so a JDK 25 compiler is needed to read them,
    // but we emit Java 21 bytecode so the shared bukkit module (Java 21) can link against it
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

// ...while the dev bundle itself must still be resolved as Java 25 libraries
configurations.named("compileClasspath") {
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
    }
}
