package demo.federation.post

import demo.federation.post.get_post_by_id.GetPostByIdQuery
import demo.federation.post.list_posts.ListPostsQuery
import demo.federation.post.shared.findAll
import demo.federation.post.shared.findById
import demo.federation.post.shared.postDb
import demo.federation.post.support.executeAndGetData
import demo.federation.post.support.objectField
import demo.federation.post.support.objectListField
import demo.federation.post.support.stringField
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
        val posts = graphQL.executeAndGetData(postsQuery())
            .objectListField("posts")

        assertEquals(3, posts.size)
        assertEquals("Apollo Federation in practice", posts.first().stringField("title"))
        assertEquals("u1", posts.first().objectField("author").stringField("id"))
    }

    @Test
    fun `post query returns requested post`() {
        val post = graphQL.executeAndGetData(postByIdQuery("p2"))
            .objectField("post")

        assertEquals("p2", post.stringField("id"))
        assertEquals("Ktor + graphql-kotlin", post.stringField("title"))
        assertEquals("u2", post.objectField("author").stringField("id"))
    }

    @Test
    fun `post query returns null for unknown id`() {
        val data = graphQL.executeAndGetData(postByIdQuery("missing"))

        assertNull(data["post"])
    }

    @Test
    fun `post author maps to federated user reference`() {
        val post = db.findById("p2")!!

        assertEquals("u2", post.author().id)
    }
}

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
