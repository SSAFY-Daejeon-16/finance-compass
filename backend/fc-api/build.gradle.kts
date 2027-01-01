plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":fc-common"))
    implementation(project(":fc-sim"))
    implementation(project(":fc-recommend"))
    implementation(project(":fc-narrative"))
    implementation(project(":fc-catalog"))
    implementation(project(":fc-member"))
    implementation(project(":fc-notify"))
    implementation(project(":fc-ops"))

    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")
}

// 실행 jar 하나만 만든다 (Dockerfile이 fc-api-*.jar를 복사한다)
tasks.jar {
    enabled = false
}
