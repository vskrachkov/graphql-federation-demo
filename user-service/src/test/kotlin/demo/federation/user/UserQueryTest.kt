package demo.federation.user

import com.expediagroup.graphql.server.operations.Query
import kotlinx.coroutines.runBlocking
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.memberFunctions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UserQueryTest {
    private val repository = UserRepository()
    private val usersQuery = usersQuery(repository::findAll)
    private val userQuery = userQuery(repository::findById)
    private val entityResolver = UserEntityResolver(repository)

    @Test
    fun `users query returns seeded users`() = runBlocking {
        val users = usersQuery.invoke<List<User>>()

        assertEquals(3, users.size)
        assertEquals("Ada Lovelace", users.first().name)
    }

    @Test
    fun `user query returns requested user`() = runBlocking {
        val user = userQuery.invoke<User?>("u2")

        assertNotNull(user)
        assertEquals("grace", user.username)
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

private suspend inline fun <reified T> Query.invoke(vararg args: Any?): T {
    val invokeFunction = this::class.memberFunctions.single { it.name == "invoke" }
    return invokeFunction.callSuspend(this, *args) as T
}
