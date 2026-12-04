plugins {
    java
    application
    checkstyle
    jacoco
}

group = "org.mitre"

repositories {
    mavenCentral()
    maven {
        url = uri("https://oss.sonatype.org/content/repositories/snapshots/")
    }
}

dependencies {
    implementation("ca.uhn.hapi.fhir", "org.hl7.fhir.r4", "${property("fhirCoreVersion")}")
    implementation("ca.uhn.hapi.fhir", "org.hl7.fhir.utilities", "${property("fhirCoreVersion")}")

    // ucum is a dependency of the FHIRPathEngine
    implementation("org.fhir", "ucum", "1.0.12")

    // GSON for our JSON needs
    implementation("com.google.code.gson", "gson", "2.15.0")

    // Basic logging. Reload4J is a security-focused fork of Log4J 1.x
    implementation("org.slf4j", "slf4j-reload4j", "2.0.20")

    // Web Server
    implementation("com.sparkjava", "spark-core", "2.9.4")

    // Package Loading
    implementation("org.apache.commons", "commons-compress", "1.28.0")

    // Pin libraries that other dependencies bring in, to pick up security fixes.
    // Jackson and Guava come in through org.hl7.fhir; Jetty comes in through Spark.
    // Jetty 9.4.58 is the last 9.4 release on Maven Central. These advisories have no
    // fix available for 9.4 and stay open until Spark is replaced:
    // CVE-2026-2332, CVE-2026-10050, CVE-2026-6790, CVE-2025-11143, CVE-2024-6763.
    implementation(platform("com.fasterxml.jackson:jackson-bom:2.23.0"))
    implementation(platform("org.eclipse.jetty:jetty-bom:9.4.58.v20250814"))
    constraints {
        implementation("com.google.guava:guava:33.8.0-jre")
    }

    // Testing stuff
    testImplementation("org.junit.jupiter", "junit-jupiter", "6.1.3")
    testRuntimeOnly("org.junit.platform", "junit-platform-launcher", "6.1.3")
}

java {
    targetCompatibility = JavaVersion.VERSION_17
    sourceCompatibility = JavaVersion.VERSION_17
}

application {
    mainClass.set("org.mitre.inferno.App")
}

checkstyle {
    toolVersion = "8.25"
}

jacoco {
    toolVersion = "0.8.8"
}

tasks {
  withType<JavaCompile> {
    options.compilerArgs.add("-Xlint:deprecation")
  }
}

tasks.test {
    maxHeapSize = "6144m"
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
    configure<JacocoTaskExtension> {
        excludes = mutableListOf("org/hl7/fhir/r4/formats/JsonParser",
                "org/hl7/fhir/r5/formats/JsonParser",
                "org/hl7/fhir/r4/formats/XmlParser",
                "org/hl7/fhir/r5/formats/XmlParser")
    }
}

val testCoverage by tasks.registering {
    group = "verification"
    description = "Runs the unit tests with coverage."

    dependsOn(":test", ":jacocoTestReport")
    val jacocoTestReport = tasks.findByName("jacocoTestReport")
    jacocoTestReport?.mustRunAfter(tasks.findByName("test"))
}


tasks.register<Jar>("uberJar") {
    archiveClassifier.set("uber")
    duplicatesStrategy = org.gradle.api.file.DuplicatesStrategy.INCLUDE

    manifest {
        attributes("Implementation-Title" to "FHIRPath Wrapper",
            "Implementation-Version" to project.version,
            "Main-Class" to "org.mitre.inferno.App")
    }

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}

val setVersion = tasks.processResources {
    expand("version" to project.version)
    inputs.property("appVersion", project.version)
}
