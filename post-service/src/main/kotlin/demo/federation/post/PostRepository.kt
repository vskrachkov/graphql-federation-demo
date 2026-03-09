package demo.federation.post

class PostRepository {
    private val posts = listOf(
        Post(id = "p1", title = "Apollo Federation in practice", body = "A tiny federated graph demo.", authorId = "u1"),
        Post(id = "p2", title = "Ktor + graphql-kotlin", body = "Serving GraphQL from Kotlin services.", authorId = "u2"),
        Post(id = "p3", title = "Router composition", body = "Apollo Router merges subgraphs into one API.", authorId = "u1"),
    )

    fun findAll(): List<Post> = posts

    fun findById(id: String): Post? = posts.firstOrNull { it.id == id }
}
