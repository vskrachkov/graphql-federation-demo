package demo.federation.user.get_user_by_id

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query
import demo.federation.user.shared.User

class GetUserByIdQuery(
    private val findUserById: suspend (String) -> User?,
) : Query {
    @GraphQLName("user")
    suspend fun invoke(id: String): User? = findUserById(id)
}
