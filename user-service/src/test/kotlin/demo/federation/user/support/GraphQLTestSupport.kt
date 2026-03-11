package demo.federation.user.support

import com.expediagroup.graphql.generator.SchemaGeneratorConfig
import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.generator.federation.execution.FederatedTypeSuspendResolver
import com.expediagroup.graphql.generator.toSchema
import com.expediagroup.graphql.server.operations.Query
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import graphql.GraphQL
import kotlin.test.assertEquals

fun testGraphQL(
    supportedPackage: String,
    vararg queries: Query,
    federatedTypeResolvers: List<FederatedTypeSuspendResolver<*>> = emptyList(),
): GraphQL =
    GraphQL.newGraphQL(
        toSchema(
            config = SchemaGeneratorConfig(
                supportedPackages = listOf(supportedPackage),
                hooks = FederatedSchemaGeneratorHooks(federatedTypeResolvers),
            ),
            queries = queries.map(::TopLevelObject),
        ),
    ).build()

inline fun <reified T> GraphQL.executeData(query: String): T {
    val result = execute(query)
    assertEquals(emptyList(), result.errors)
    return jacksonObjectMapper().convertValue(result.getData(), object : TypeReference<T>() {})
}
