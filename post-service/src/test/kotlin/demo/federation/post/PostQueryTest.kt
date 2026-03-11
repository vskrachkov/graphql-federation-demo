package demo.federation.post

import com.expediagroup.graphql.generator.SchemaGeneratorConfig
import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.generator.toSchema
import demo.federation.post.get_post_by_id.GetPostByIdQuery
import demo.federation.post.list_posts.ListPostsQuery
import demo.federation.post.shared.findAll
import demo.federation.post.shared.findById
import demo.federation.post.shared.postDb
import graphql.GraphQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PostQueryTest {
    private val db = postDb()
    private val graphQL = GraphQL.newGraphQL(
        toSchema(
            config = SchemaGeneratorConfig(
                supportedPackages = listOf("demo.federation.post"),
                hooks = FederatedSchemaGeneratorHooks(emptyList()),
            ),
            queries = listOf(
                TopLevelObject(ListPostsQuery(db::findAll)),
                TopLevelObject(GetPostByIdQuery(db::findById)),
            ),
        ),
    ).build()

    @Test
    fun `posts query returns seeded posts`() {
        val data = executeQuery(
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
            """.trimIndent(),
        )

        val posts = data["posts"] as List<Map<String, Any?>>
        assertEquals(3, posts.size)
        assertEquals("Apollo Federation in practice", posts.first()["title"])
        assertEquals("u1", (posts.first()["author"] as Map<String, Any?>)["id"])
    }

    @Test
    fun `post query returns requested post`() {
        val data = executeQuery(
            """
            query {
              post(id: "p2") {
                id
                title
                body
                author {
                  id
                }
              }
            }
            """.trimIndent(),
        )

        val post = data["post"] as Map<String, Any?>
        assertEquals("p2", post["id"])
        assertEquals("Ktor + graphql-kotlin", post["title"])
        assertEquals("u2", (post["author"] as Map<String, Any?>)["id"])
    }

    @Test
    fun `post query returns null for unknown id`() {
        val data = executeQuery(
            """
            query {
              post(id: "missing") {
                id
              }
            }
            """.trimIndent(),
        )

        assertNull(data["post"])
    }

    @Test
    fun `post author maps to federated user reference`() {
        val post = db.findById("p2")!!

        assertEquals("u2", post.author().id)
    }

    private fun executeQuery(query: String): Map<String, Any?> {
        val result = graphQL.execute(query)
        assertEquals(emptyList(), result.errors)
        return result.getData()
    }
}
