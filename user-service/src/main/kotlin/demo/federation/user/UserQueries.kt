package demo.federation.user

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query

class ListUsersQuery(
    private val findUsers: suspend () -> List<User>,
) : Query {
    @GraphQLName("users")
    suspend fun invoke(): List<User> = findUsers()
}

class GetUserByIdQuery(
    private val findUserById: suspend (String) -> User?,
) : Query {
    @GraphQLName("user")
    suspend fun invoke(id: String): User? = findUserById(id)
}
