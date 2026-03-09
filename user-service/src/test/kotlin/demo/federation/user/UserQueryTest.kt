package demo.federation.user

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UserQueryTest {
    private val repository = UserRepository()
    private val query = UserQuery(repository)
    private val entityResolver = UserEntityResolver(repository)

    @Test
    fun `users query returns seeded users`() {
        val users = query.users()

        assertEquals(3, users.size)
        assertEquals("Ada Lovelace", users.first().name)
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
