package demo.federation.user

import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.server.ktor.GraphQL
import com.expediagroup.graphql.server.ktor.graphQLGetRoute
import com.expediagroup.graphql.server.ktor.graphQLPostRoute
import com.expediagroup.graphql.server.ktor.graphQLSDLRoute
import com.expediagroup.graphql.server.ktor.graphiQLRoute
import demo.federation.user.get_user_by_id.GetUserByIdQuery
import demo.federation.user.list_users.ListUsersQuery
import demo.federation.user.shared.UserEntityResolver
import demo.federation.user.shared.findAll
import demo.federation.user.shared.findById
import demo.federation.user.shared.userDb
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.routing.routing

private const val DEFAULT_PORT = 8081

fun main() {
    embeddedServer(Netty, port = DEFAULT_PORT, module = Application::userServiceModule)
        .start(wait = true)
}

fun Application.userServiceModule() {
    val db = userDb()
    val entityResolver = UserEntityResolver(db::findById)

    install(CallLogging)
    install(GraphQL) {
        schema {
            packages = listOf("demo.federation.user")
            queries = listOf(
                ListUsersQuery(db::findAll),
                GetUserByIdQuery(db::findById),
            )
            hooks = FederatedSchemaGeneratorHooks(listOf(entityResolver))
            federation {
                enabled = true
            }
        }
    }

    routing {
        graphQLGetRoute()
        graphQLPostRoute()
        graphQLSDLRoute()
        graphiQLRoute()
    }
}
