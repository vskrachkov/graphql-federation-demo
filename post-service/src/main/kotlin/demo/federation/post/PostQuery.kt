package demo.federation.post

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query

class PostsQuery(
    private val findPosts: suspend () -> List<Post>,
) : Query {
    @GraphQLName("posts")
    suspend fun invoke(): List<Post> = findPosts()
}

class PostQuery(
    private val findPostById: suspend (String) -> Post?,
) : Query {
    @GraphQLName("post")
    suspend fun invoke(id: String): Post? = findPostById(id)
}
