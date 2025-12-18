plugins {
    java
    antlr
    idea
    kotlin("jvm") version "2.1.10"
}

repositories {
    mavenCentral()
}


dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("io.kotest:kotest-runner-junit5-jvm:5.9.1")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    testImplementation("io.kotest:kotest-property:5.9.1")
    antlr("org.antlr:antlr4:4.13.2")
}

tasks.compileKotlin {
    dependsOn("generateGrammarSource")
}

tasks.compileTestKotlin {
    dependsOn("generateTestGrammarSource")
}

tasks.test {
    useJUnitPlatform()
}

tasks.generateGrammarSource {
    arguments = arguments + listOf("-visitor", "-long-messages", "-package", "at.tugraz.ist.cc")
}

task("testRig", JavaExec::class) {
    mainClass.set("org.antlr.v4.gui.TestRig")

    val param = if (project.hasProperty("fileName")) project.property("fileName").toString() else ""
    println(param)

    args = listOf("at.tugraz.ist.cc.Jova", "program", param, "-gui")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register("jasmin") {
    val jout = "out/jasmin"
    doFirst {
        mkdir(jout)
    }
    doLast {
        project.layout.projectDirectory.dir("libs/jasmin.jar") // Ensure the file exists

        val param = if (project.hasProperty("fileName")) project.property("fileName").toString() else ""

        // Using the recommended ExecOperations API
        project.extensions.getByType(org.gradle.process.ExecOperations::class.java).javaexec {
            mainClass.set("-jar")
            args = listOf("libs/jasmin.jar", "-d", jout, param)
        }
    }
}

tasks.clean {
    doFirst {
        delete("out/jasmin", "out")
    }
}

tasks.register("jasminAll") {
    val jout = "out/jasmin"
    doFirst {
        mkdir(jout)
    }
    doLast {
        val param = if (project.hasProperty("dir")) project.property("dir").toString() else ""

        val execOps = project.extensions.getByType(ExecOperations::class.java)

        fileTree(param).forEach { file: File ->
            execOps.javaexec {
                mainClass.set("-jar")
                args = listOf("libs/jasmin.jar", "-d", jout, file.absolutePath)
            }
        }
    }
}

idea.module {
    generatedSourceDirs.add(file("build/generated-src/antlr/main"))
}


java {
    sourceCompatibility = JavaVersion.VERSION_23
    targetCompatibility = JavaVersion.VERSION_23
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "at.tugraz.ist.cc.Main"
    }
}

tasks.register<Jar>("fatJar") {
    manifest {
        attributes["Main-Class"] = "at.tugraz.ist.cc.Main"
    }
    archiveBaseName.set("jovac")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    with(tasks.jar.get() as CopySpec)
}