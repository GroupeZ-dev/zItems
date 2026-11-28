plugins {
    id("java-library")
    id("com.gradleup.shadow") version "9.0.0-beta11"
    id("re.alwyn974.groupez.repository") version "1.0.0"
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

apply("gradle/copy-build.gradle")

extra.set("targetFolder", file("target/"))
extra.set("apiFolder", file("target-api/"))
extra.set("classifier", System.getProperty("archive.classifier"))
extra.set("sha", System.getProperty("github.sha"))

allprojects {
    apply(plugin = "java-library")
    apply(plugin = "com.gradleup.shadow")
    apply(plugin = "re.alwyn974.groupez.repository")

    group = "fr.traqueur"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()

        maven {
            name = "papermc"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
        maven {
            name = "spigotmc"
            url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        }
        maven(url = "https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven(url = "https://jitpack.io")
        maven(url = "https://repo.codemc.io/repository/maven-releases/")
    }

    tasks.shadowJar {
        archiveBaseName.set("zItems")
        archiveAppendix.set(if (project.path == ":") "" else project.name)
        archiveClassifier.set("")

        relocate("fr.traqueur.structura", "fr.traqueur.items.libs.structura")
        relocate("fr.traqueur.commands", "fr.traqueur.items.libs.commands")
        relocate("fr.traqueur.recipes", "fr.traqueur.items.libs.recipes")
    }

    tasks.compileJava {
        options.encoding = "UTF-8"
        options.release = 21
    }

    dependencies {
        compileOnly("org.spigotmc:spigot-api:1.21.4-R0.1-SNAPSHOT")
        /* Depends */
        compileOnly("me.clip:placeholderapi:2.11.6")
        compileOnly("fr.maxlego08.menu:zmenu-api:1.1.1.7")
        compileOnly(files(rootProject.files("libs/zMenu-1.1.1.7.jar")))

        /* Adventure for Spigot compatibility */
        compileOnly("net.kyori:adventure-platform-bukkit:4.3.4")
        compileOnly("net.kyori:adventure-text-minimessage:4.18.0")
        compileOnly("net.kyori:adventure-text-serializer-plain:4.18.0")

        /* Libraries */
        implementation("fr.traqueur:recipesapi:3.2.0")
        implementation(platform("fr.traqueur.structura:structura-bom:2.11.1"))
        // SnakeYAML is provided by the server (Spigot and Paper); Structura 2.x declares it as a runtime
        // dependency, and an unrelocated copy in the jar would only shadow the server's classes.
        implementation("fr.traqueur.structura:structura-core") {
            exclude(group = "org.yaml", module = "snakeyaml")
        }
        implementation(platform("fr.traqueur.commands:bom:5.7.0"))
        implementation("fr.traqueur.commands:platform-spigot")
        compileOnly("org.reflections:reflections:0.10.2")

    }

    tasks.test {
        useJUnitPlatform()
    }

}

dependencies {
    api(project(":api"))
    implementation(project(":common"))

    rootProject.subprojects.filter { it.path.startsWith(":hooks:") }.forEach { subproject ->
        implementation(project(subproject.path))
    }
    rootProject.subprojects.filter { it.path.startsWith(":versions:") }.forEach { subproject ->
        implementation(project(subproject.path))
    }

    testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    testImplementation("net.kyori:adventure-api:4.18.0")
    testImplementation("net.kyori:adventure-text-minimessage:4.18.0")
    testImplementation("net.kyori:adventure-text-serializer-plain:4.18.0")
    testImplementation("net.kyori:adventure-text-serializer-legacy:4.18.0")
    testImplementation("net.kyori:adventure-text-serializer-gson:4.18.0")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v1.21:4.108.0")
}

tasks {
    shadowJar {
        rootProject.extra.properties["sha"]?.let { sha ->
            archiveClassifier.set("${rootProject.extra.properties["classifier"]}-${sha}")
        } ?: run {
            archiveClassifier.set(rootProject.extra.properties["classifier"] as String?)
        }
        destinationDirectory.set(rootProject.extra["targetFolder"] as File)
    }

    build {
        dependsOn(shadowJar)
        dependsOn(subprojects.map { it.tasks.shadowJar })
    }

    processResources {
        from("resources")
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }

    runServer {
        minecraftVersion("1.21.4")
        pluginJars(shadowJar.get().archiveFile)
    }
}