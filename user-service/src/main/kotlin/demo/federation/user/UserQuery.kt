package demo.federation.user

import com.expediagroup.graphql.server.operations.Query

class UserQuery(
    private val userRepository: UserRepository,
) : Query {
    fun users(): List<User> = userRepository.findAll()

    fun user(id: String): User? = userRepository.findById(id)
}
