package demo.federation.post.list_posts

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query
import demo.federation.post.shared.Post

class ListPostsQuery(
    private val findPosts: suspend () -> List<Post>,
) : Query {
    @GraphQLName("posts")
    suspend fun invoke(): List<Post> = findPosts()
}
