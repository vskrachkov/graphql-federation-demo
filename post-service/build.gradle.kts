plugins {
    application
}

val ktorVersion: String by project
val graphqlKotlinVersion: String by project
val junitVersion: String by project

application {
    mainClass.set("demo.federation.post.PostServiceApplicationKt")
}

dependencies {
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging-jvm:$ktorVersion")

    implementation("com.expediagroup:graphql-kotlin-ktor-server:$graphqlKotlinVersion")
    implementation("com.expediagroup:graphql-kotlin-federation:$graphqlKotlinVersion")

    runtimeOnly("ch.qos.logback:logback-classic:1.5.18")

    testImplementation(project(":graphql-test-support"))
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:$junitVersion")
}
