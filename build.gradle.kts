import java.net.URI

plugins {
	id("fabric-loom")
	`maven-publish`
}

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

repositories {
	maven {
		url = URI("https://cursemaven.com")
	}
	maven {
		name = "Modrinth"
		url = URI("https://api.modrinth.com/maven")
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	add("minecraft", "com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	add("mappings", loom.officialMojangMappings())
	add("modImplementation", "net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
	add("modCompileOnly", "maven.modrinth:modmenu:${providers.gradleProperty("modmenu_version").get()}")
	add("modCompileOnly", "maven.modrinth:cloth-config:${providers.gradleProperty("cloth_config_version").get()}")
	add("compileOnly", "net.fabricmc:sponge-mixin:0.17.3+mixin.0.8.7")
	add("compileOnly", "io.github.llamalad7:mixinextras-fabric:0.5.4")
	// Fabric API. This is technically optional, but you probably want it anyway.
	add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	testImplementation(platform("org.junit:junit-bom:5.13.4"))
	testImplementation("org.junit.jupiter:junit-jupiter")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
	useJUnitPlatform()
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 21
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_21
	targetCompatibility = JavaVersion.VERSION_21
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)
	archiveFileName.set("???.jar")

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
	archiveFileName.set("???.jar")
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
