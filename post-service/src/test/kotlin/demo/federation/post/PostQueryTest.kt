package demo.federation.post

import com.expediagroup.graphql.server.operations.Query
import kotlinx.coroutines.runBlocking
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.memberFunctions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class PostQueryTest {
    private val repository = PostRepository()
    private val postsQuery = postsQuery(repository::findAll)
    private val postQuery = postQuery(repository::findById)

    @Test
    fun `posts query returns seeded posts`() = runBlocking {
        val posts = postsQuery.invoke<List<Post>>()

        assertEquals(3, posts.size)
        assertEquals("Apollo Federation in practice", posts.first().title)
    }

    @Test
    fun `post query returns requested post`() = runBlocking {
        val post = postQuery.invoke<Post?>("p2")

        assertNotNull(post)
        assertEquals("Ktor + graphql-kotlin", post.title)
    }

    @Test
    fun `post author maps to federated user reference`() {
        val post = repository.findById("p2")!!

        assertEquals("u2", post.author().id)
    }
}

private suspend inline fun <reified T> Query.invoke(vararg args: Any?): T {
    val invokeFunction = this::class.memberFunctions.single { it.name == "invoke" }
    return invokeFunction.callSuspend(this, *args) as T
}
