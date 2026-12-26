plugins {
    id("net.fabricmc.fabric-loom") version "1.20.2"
}

version = "${property("mod_version")}+${property("minecraft_version")}"
group = property("maven_group").toString()

base {
    archivesName = property("archives_name").toString()
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    compileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}") {
        isTransitive = false
    }

    testImplementation(platform("org.junit:junit-bom:${property("junit_version")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

loom {
    accessWidenerPath = file("src/main/resources/sawayaka.classtweaker")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
    options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:removal", "-Xlint:unchecked"))
}

tasks.processResources {
    val modVersion = project.version.toString()
    val modrinthSlug = project.property("modrinth_slug").toString()
    inputs.property("version", modVersion)
    inputs.property("modrinth_slug", modrinthSlug)
    filesMatching("fabric.mod.json") {
        expand("version" to modVersion, "modrinth_slug" to modrinthSlug)
    }
}

tasks.jar {
    from("LICENSE")
}

tasks.test {
    useJUnitPlatform()
}
