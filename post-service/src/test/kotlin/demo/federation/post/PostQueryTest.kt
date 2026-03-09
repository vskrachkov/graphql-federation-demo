package demo.federation.post

import kotlin.test.Test
import kotlin.test.assertEquals

class PostQueryTest {
    private val repository = PostRepository()
    private val query = PostQuery(repository)

    @Test
    fun `posts query returns seeded posts`() {
        val posts = query.posts()

        assertEquals(3, posts.size)
        assertEquals("Apollo Federation in practice", posts.first().title)
    }

    @Test
    fun `post author maps to federated user reference`() {
        val post = repository.findById("p2")!!

        assertEquals("u2", post.author().id)
    }
}
