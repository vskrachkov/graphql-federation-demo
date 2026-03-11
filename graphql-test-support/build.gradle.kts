plugins {
    `java-library`
}

val graphqlKotlinVersion: String by project

dependencies {
    api(kotlin("test"))
    api("com.expediagroup:graphql-kotlin-ktor-server:$graphqlKotlinVersion")
    api("com.expediagroup:graphql-kotlin-federation:$graphqlKotlinVersion")
    api("com.fasterxml.jackson.module:jackson-module-kotlin:2.20.0")
}
