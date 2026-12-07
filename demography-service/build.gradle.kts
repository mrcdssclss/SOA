plugins { java }

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-jersey")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("org.glassfish.jersey.media:jersey-media-json-processing")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.processResources {
    exclude("**/*.p12", "**/*.jks", "**/*.pem", "**/*.key")
}
