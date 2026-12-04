plugins {
    application
}

group = "com.mediasteru"
version = "1.0.0"

allprojects {
    repositories {
        mavenCentral()
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

dependencies {
    implementation("com.formdev:flatlaf:3.7.2")
    implementation("com.google.code.gson:gson:2.10.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
}

application {
    mainClass.set("com.mediasteru.desktop.Program")
}

tasks.jar {
    archiveBaseName.set("MediaSteru")
    archiveClassifier.set("")
    manifest {
        attributes["Main-Class"] = application.mainClass.get()
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    from(configurations.runtimeClasspath.get().map { dependency ->
        if (dependency.isDirectory) dependency else zipTree(dependency)
    })
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Copy dependency requirement from 'tools/' into build/libs/tools
val copyToolsTask = tasks.register<Copy>("copyTools") {
    from("tools")
    into(layout.buildDirectory.dir("libs/tools"))
}

// Package distribution for release
val packageReleaseTask = tasks.register<Zip>("packageRelease") {
    dependsOn(tasks.named("jar"))
    
    archiveBaseName.set("MediaSteru")
    archiveVersion.set(project.version.toString())
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
    
    from(tasks.named("jar"))
    from("tools") {
        into("tools")
    }
}

tasks.named("jar") {
    finalizedBy(copyToolsTask)
}
