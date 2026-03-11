package demo.federation.post.support

import com.expediagroup.graphql.generator.SchemaGeneratorConfig
import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.generator.toSchema
import com.expediagroup.graphql.server.operations.Query
import graphql.GraphQL
import kotlin.test.assertEquals

fun testGraphQL(
    supportedPackage: String,
    vararg queries: Query,
): GraphQL =
    GraphQL.newGraphQL(
        toSchema(
            config = SchemaGeneratorConfig(
                supportedPackages = listOf(supportedPackage),
                hooks = FederatedSchemaGeneratorHooks(emptyList()),
            ),
            queries = queries.map(::TopLevelObject),
        ),
    ).build()

fun GraphQL.executeAndGetData(query: String): Map<String, Any?> {
    val result = execute(query)
    assertEquals(emptyList(), result.errors)
    return result.getData()
}

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.objectField(name: String): Map<String, Any?> =
    this[name] as Map<String, Any?>

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.objectListField(name: String): List<Map<String, Any?>> =
    this[name] as List<Map<String, Any?>>

fun Map<String, Any?>.stringField(name: String): String = this[name] as String
