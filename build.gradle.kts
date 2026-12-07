plugins {
    java
    id("org.springframework.boot") version "2.3.12.RELEASE"
    id("io.spring.dependency-management") version "1.0.11.RELEASE"
}

allprojects {
    group = "org.example"
    version = "3.0-SNAPSHOT"
    repositories { mavenCentral() }
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")
    configure<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension> {
        imports { mavenBom("org.springframework.cloud:spring-cloud-dependencies:Hoxton.SR12") }
    }
    tasks.withType<JavaCompile> { options.release.set(11) }
    tasks.withType<Test> { useJUnitPlatform() }
    tasks.withType<org.springframework.boot.gradle.tasks.bundling.BootJar> {
        archiveFileName.set("${project.name}.jar")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-jersey")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    runtimeOnly("org.postgresql:postgresql")
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
