plugins {
    `java-library`
}

group = "demo"
version = "1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
