// A published module: explicit API, unit tests, documentation and the Repsy publication

plugins {
    id("paplin.kotlin")
    id("org.jetbrains.dokka")
    `java-library`
    `maven-publish`
}

val libs = the<VersionCatalogsExtension>().named("libs")
val ghRepoUrl = "https://github.com/JaroxCraft/paplin"

kotlin {
    explicitApi()
}

java {
    withSourcesJar()
}

dependencies {
    testImplementation(libs.findLibrary("kotest-runner-junit5").get())
    testImplementation(libs.findLibrary("kotest-assertions-core").get())
}

tasks.test {
    useJUnitPlatform()
}

val dokkaHtmlJar = tasks.register<Jar>("dokkaHtmlJar") {
    group = "documentation"
    description = "Assembles a JAR archive containing the Dokka HTML documentation."
    from(tasks.named("dokkaGeneratePublicationHtml"))
    archiveClassifier = "javadoc"
}

publishing {
    repositories {
        maven {
            name = "repsy"
            url = uri("https://repo.repsy.io/mvn/jaroxcraft/paplin")
            credentials {
                username = System.getenv("REPSY_USER")
                password = System.getenv("REPSY_PASSWORD")
            }
        }
    }

    publications {
        register<MavenPublication>("maven") {
            from(components["java"])
            artifact(dokkaHtmlJar)

            pom {
                name = project.name
                description = provider { project.description }
                url = ghRepoUrl

                developers {
                    developer {
                        id = "jaroxcraft"
                        name = "JaroxCraft"
                        email = "jarox@jarox.de"
                    }
                }
                licenses {
                    license {
                        name = "MIT License"
                        url = "$ghRepoUrl/blob/master/LICENSE"
                    }
                }
                issueManagement {
                    system = "GitHub"
                    url = "$ghRepoUrl/issues"
                }
                scm {
                    url = ghRepoUrl
                    connection = "scm:git:$ghRepoUrl.git"
                    developerConnection = "scm:git:$ghRepoUrl.git"
                }
                organization {
                    name = "Paplin"
                    url = ghRepoUrl
                }
            }
        }
    }
}
