plugins {
    application
}

val ktorVersion: String by project
val graphqlKotlinVersion: String by project
val junitVersion: String by project

application {
    mainClass.set("demo.federation.user.UserServiceApplicationKt")
}

dependencies {
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging-jvm:$ktorVersion")

    implementation("com.expediagroup:graphql-kotlin-ktor-server:$graphqlKotlinVersion")
    implementation("com.expediagroup:graphql-kotlin-federation:$graphqlKotlinVersion")

    runtimeOnly("ch.qos.logback:logback-classic:1.5.18")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:$junitVersion")
    testImplementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.20.0")
}
