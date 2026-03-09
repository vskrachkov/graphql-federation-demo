package demo.federation.post

import com.expediagroup.graphql.server.operations.Query

class PostQuery(
    private val postRepository: PostRepository,
) : Query {
    fun posts(): List<Post> = postRepository.findAll()

    fun post(id: String): Post? = postRepository.findById(id)
}
