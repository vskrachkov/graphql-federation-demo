package demo.federation.user

import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.server.operations.Query

fun usersQuery(
    findUsers: suspend () -> List<User>,
): Query =
    object : Query {
        @GraphQLName("users")
        suspend fun invoke(): List<User> = findUsers()
    }

fun userQuery(
    findUserById: suspend (String) -> User?,
): Query =
    object : Query {
        @GraphQLName("user")
        suspend fun invoke(id: String): User? = findUserById(id)
    }
