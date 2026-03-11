package demo.federation.user.list_users

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query
import demo.federation.user.shared.User

class ListUsersQuery(
    private val findUsers: suspend () -> List<User>,
) : Query {
    @GraphQLName("users")
    suspend fun invoke(): List<User> = findUsers()
}
