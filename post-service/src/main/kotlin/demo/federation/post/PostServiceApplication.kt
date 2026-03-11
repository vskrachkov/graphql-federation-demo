package demo.federation.post

import com.expediagroup.graphql.generator.federation.FederatedSchemaGeneratorHooks
import com.expediagroup.graphql.server.ktor.GraphQL
import com.expediagroup.graphql.server.ktor.graphQLGetRoute
import com.expediagroup.graphql.server.ktor.graphQLPostRoute
import com.expediagroup.graphql.server.ktor.graphQLSDLRoute
import com.expediagroup.graphql.server.ktor.graphiQLRoute
import demo.federation.post.get_post_by_id.GetPostByIdQuery
import demo.federation.post.list_posts.ListPostsQuery
import demo.federation.post.shared.findAll
import demo.federation.post.shared.findById
import demo.federation.post.shared.postDb
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.routing.routing

private const val DEFAULT_PORT = 8082

fun main() {
    embeddedServer(Netty, port = DEFAULT_PORT, module = Application::postServiceModule)
        .start(wait = true)
}

fun Application.postServiceModule() {
    val db = postDb()

    install(CallLogging)
    install(GraphQL) {
        schema {
            packages = listOf("demo.federation.post")
            queries = listOf(
                ListPostsQuery(db::findAll),
                GetPostByIdQuery(db::findById),
            )
            hooks = FederatedSchemaGeneratorHooks(emptyList())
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
