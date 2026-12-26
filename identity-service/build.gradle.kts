plugins {
	java
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.quantatechnologies"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	
	// Flyway starter (Spring Boot 4 needs this for auto-configuration; it also brings in flyway-core)
	implementation("org.springframework.boot:spring-boot-starter-flyway")

  // Flyway PostgreSQL Support
  runtimeOnly("org.flywaydb:flyway-database-postgresql")

	// jakarta validation
	implementation("org.springframework.boot:spring-boot-starter-validation")

	// RabbitMQ messaging
	implementation("org.springframework.boot:spring-boot-starter-rabbitmq")
	implementation("org.springframework.boot:spring-boot-starter-jackson")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
