package demo.federation.user

import demo.federation.user.get_user_by_id.GetUserByIdQuery
import demo.federation.user.list_users.ListUsersQuery
import demo.federation.user.shared.UserEntityResolver
import demo.federation.user.shared.findAll
import demo.federation.user.shared.findById
import demo.federation.user.shared.userDb
import demo.federation.user.support.executeAndGetData
import demo.federation.user.support.objectField
import demo.federation.user.support.objectListField
import demo.federation.user.support.stringField
import demo.federation.user.support.testGraphQL
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UserQueryTest {
    private val db = userDb()
    private val entityResolver = UserEntityResolver(db::findById)
    private val graphQL = testGraphQL(
        supportedPackage = "demo.federation.user",
        ListUsersQuery(db::findAll),
        GetUserByIdQuery(db::findById),
        federatedTypeResolvers = listOf(entityResolver),
    )

    @Test
    fun `users query returns seeded users`() {
        val users = graphQL.executeAndGetData(usersQuery())
            .objectListField("users")

        assertEquals(3, users.size)
        assertEquals("Ada Lovelace", users.first().stringField("name"))
    }

    @Test
    fun `user query returns requested user`() {
        val user = graphQL.executeAndGetData(userByIdQuery("u2"))
            .objectField("user")

        assertEquals("u2", user.stringField("id"))
        assertEquals("Grace Hopper", user.stringField("name"))
        assertEquals("grace", user.stringField("username"))
    }

    @Test
    fun `user query returns null for unknown id`() {
        val data = graphQL.executeAndGetData(userByIdQuery("missing"))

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
}

private fun usersQuery(): String =
    """
    query {
      users {
        id
        name
        username
      }
    }
    """.trimIndent()

private fun userByIdQuery(id: String): String =
    """
    query {
      user(id: "$id") {
        id
        name
        username
      }
    }
    """.trimIndent()
