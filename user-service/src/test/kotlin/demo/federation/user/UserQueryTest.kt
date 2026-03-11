package demo.federation.user

import com.expediagroup.graphql.generator.SchemaGeneratorConfig
import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.generator.toSchema
import graphql.GraphQL
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UserQueryTest {
    private val repository = UserRepository()
    private val entityResolver = UserEntityResolver(repository)
    private val graphQL = GraphQL.newGraphQL(
        toSchema(
            config = SchemaGeneratorConfig(
                supportedPackages = listOf("demo.federation.user"),
                hooks = FederatedSchemaGeneratorHooks(listOf(entityResolver)),
            ),
            queries = listOf(
                TopLevelObject(UsersQuery(repository::findAll)),
                TopLevelObject(UserQuery(repository::findById)),
            ),
        ),
    ).build()

    @Test
    fun `users query returns seeded users`() {
        val data = executeQuery(
            """
            query {
              users {
                id
                name
                username
              }
            }
            """.trimIndent(),
        )

        val users = data["users"] as List<Map<String, Any?>>
        assertEquals(3, users.size)
        assertEquals("Ada Lovelace", users.first()["name"])
    }

    @Test
    fun `user query returns requested user`() {
        val data = executeQuery(
            """
            query {
              user(id: "u2") {
                id
                name
                username
              }
            }
            """.trimIndent(),
        )

        val user = data["user"] as Map<String, Any?>
        assertEquals("u2", user["id"])
        assertEquals("Grace Hopper", user["name"])
        assertEquals("grace", user["username"])
    }

    @Test
    fun `user query returns null for unknown id`() {
        val data = executeQuery(
            """
            query {
              user(id: "missing") {
                id
              }
            }
            """.trimIndent(),
        )

        assertNull(data["user"])
    }

    @Test
    fun `entity resolver resolves user by id`() = runBlocking {
        val user = entityResolver.resolve(
            environment = graphql.schema.DataFetchingEnvironmentImpl.newDataFetchingEnvironment().build(),
            representation = mapOf("id" to "u2"),
        )

        assertNotNull(user)
        assertEquals("grace", user.username)
    }

    private fun executeQuery(query: String): Map<String, Any?> {
        val result = graphQL.execute(query)
        assertEquals(emptyList(), result.errors)
        return result.getData()
    }
}
