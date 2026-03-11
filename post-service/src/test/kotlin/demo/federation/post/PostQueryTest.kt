package demo.federation.post

import demo.federation.post.get_post_by_id.GetPostByIdQuery
import demo.federation.post.list_posts.ListPostsQuery
import demo.federation.post.shared.findAll
import demo.federation.post.shared.findById
import demo.federation.post.shared.postDb
import demo.federation.post.support.executeData
import demo.federation.post.support.testGraphQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PostQueryTest {
    private val db = postDb()
    private val graphQL = testGraphQL(
        supportedPackage = "demo.federation.post",
        ListPostsQuery(db::findAll),
        GetPostByIdQuery(db::findById),
    )

    @Test
    fun `posts query returns seeded posts`() {
        val response = graphQL.executeData<PostsData>(postsQuery())

        assertEquals(3, response.posts.size)
        assertEquals("Apollo Federation in practice", response.posts.first().title)
        assertEquals("u1", response.posts.first().author.id)
    }

    @Test
    fun `post query returns requested post`() {
        val response = graphQL.executeData<PostDataResponse>(postByIdQuery("p2"))
        val post = response.post

        assertEquals("p2", post?.id)
        assertEquals("Ktor + graphql-kotlin", post?.title)
        assertEquals("u2", post?.author?.id)
    }

    @Test
    fun `post query returns null for unknown id`() {
        val response = graphQL.executeData<PostDataResponse>(postByIdQuery("missing"))

        assertNull(response.post)
    }

    @Test
    fun `post author maps to federated user reference`() {
        val post = db.findById("p2")!!

        assertEquals("u2", post.author().id)
    }
}

private data class PostsData(
    val posts: List<PostView>,
)

private data class PostDataResponse(
    val post: PostView?,
)

private data class PostView(
    val id: String,
    val title: String,
    val body: String,
    val author: AuthorView,
)

private data class AuthorView(
    val id: String,
)

private fun postsQuery(): String =
    """
    query {
      posts {
        id
        title
        body
        author {
          id
        }
      }
    }
    """.trimIndent()

private fun postByIdQuery(id: String): String =
    """
    query {
      post(id: "$id") {
        id
        title
        body
        author {
          id
        }
      }
    }
    """.trimIndent()
