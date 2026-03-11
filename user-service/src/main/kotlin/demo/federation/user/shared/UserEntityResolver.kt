package demo.federation.user.shared

import com.expediagroup.graphql.generator.federation.execution.FederatedTypeSuspendResolver
import graphql.schema.DataFetchingEnvironment

class UserEntityResolver(
    private val findUserById: suspend (String) -> User?,
) : FederatedTypeSuspendResolver<User> {
    override val typeName: String = "User"

    override suspend fun resolve(environment: DataFetchingEnvironment, representation: Map<String, Any>): User? {
        val id = representation["id"]?.toString() ?: return null
        return findUserById(id)
    }
}
