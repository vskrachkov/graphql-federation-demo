package demo.federation.user.shared

import com.expediagroup.graphql.generator.federation.directives.FieldSet
import com.expediagroup.graphql.generator.federation.directives.KeyDirective

@KeyDirective(FieldSet("id"))
data class User(
    val id: String,
    val name: String,
    val username: String,
)
