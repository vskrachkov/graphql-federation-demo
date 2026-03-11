package demo.federation.post.get_post_by_id

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query
import demo.federation.post.shared.Post

class GetPostByIdQuery(
    private val findPostById: suspend (String) -> Post?,
) : Query {
    @GraphQLName("post")
    suspend fun invoke(id: String): Post? = findPostById(id)
}
