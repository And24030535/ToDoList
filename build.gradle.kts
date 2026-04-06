plugins {
    java
    application
    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.0.13"
    id("org.beryx.jlink") version "2.25.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val junitVersion = "5.12.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainClass.set("org.example.todolist.Launcher")
    mainModule.set("org.example.todolist")
    mainClass.set("org.example.todolist.ToDoApplication")
}

javafx {
    version = "21.0.6"
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")

    implementation("org.openjfx:javafx-controls:17.0.2")
    implementation("org.openjfx:javafx-fxml:17.0.2")

    //Añadimos la conexión a firebase
    implementation("com.google.firebase:firebase-admin:9.2.0")
    implementation("com.google.code.gson:gson:2.10.1")

    //Excel y PDF
    implementation("com.itextpdf:itext-core:9.5.0")
    implementation("org.apache.logging.log4j:log4j-api:2.25.3")
    implementation("org.apache.logging.log4j:log4j-core:2.25.3")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("org.slf4j:slf4j-simple:2.0.17")

    implementation("org.apache.poi:poi-ooxml:5.5.1")
    implementation("org.apache.poi:poi:5.5.1")
}

configurations.all {
    // Solo mantenemos las exclusiones que no rompen el funcionamiento principal
    exclude(group = "com.google.code.findbugs", module = "jsr305")
    exclude(group = "javax.annotation", module = "javax.annotation-api")

    //Errores específicos de Storage (estos puedes dejarlos si no subes archivos a Firebase Storage)
    exclude(group = "com.google.api.grpc", module = "proto-google-cloud-storage-v2")
    exclude(group = "com.google.api.grpc", module = "gapic-google-cloud-storage-v2")
    exclude(group = "io.grpc", module = "grpc-google-cloud-storage-v2")
}

tasks.test {
    useJUnitPlatform()
}


jlink {
    imageZip.set(layout.buildDirectory.file("/distributions/app-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "app"
    }
}
