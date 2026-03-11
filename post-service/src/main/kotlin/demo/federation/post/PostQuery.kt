package demo.federation.post

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query

fun postsQuery(
    findPosts: suspend () -> List<Post>,
): Query =
    object : Query {
        @GraphQLName("posts")
        suspend fun invoke(): List<Post> = findPosts()
    }

fun postQuery(
    findPostById: suspend (String) -> Post?,
): Query =
    object : Query {
        @GraphQLName("post")
        suspend fun invoke(id: String): Post? = findPostById(id)
    }
