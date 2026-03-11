package demo.federation.user

import demo.federation.user.get_user_by_id.GetUserByIdQuery
import demo.federation.user.list_users.ListUsersQuery
import demo.federation.user.shared.UserEntityResolver
import demo.federation.user.shared.findAll
import demo.federation.user.shared.findById
import demo.federation.user.shared.userDb
import demo.federation.user.support.executeData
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
        val response = graphQL.executeData<UsersData>(usersQuery())

        assertEquals(3, response.users.size)
        assertEquals("Ada Lovelace", response.users.first().name)
    }

    @Test
    fun `user query returns requested user`() {
        val response = graphQL.executeData<UserDataResponse>(userByIdQuery("u2"))
        val user = response.user

        assertEquals("u2", user?.id)
        assertEquals("Grace Hopper", user?.name)
        assertEquals("grace", user?.username)
    }

    @Test
    fun `user query returns null for unknown id`() {
        val response = graphQL.executeData<UserDataResponse>(userByIdQuery("missing"))

        assertNull(response.user)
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

private data class UsersData(
    val users: List<UserView>,
)

private data class UserDataResponse(
    val user: UserView?,
)

private data class UserView(
    val id: String,
    val name: String,
    val username: String,
)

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
