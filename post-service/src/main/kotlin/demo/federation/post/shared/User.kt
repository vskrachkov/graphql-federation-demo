package demo.federation.post.shared

import com.expediagroup.graphql.generator.federation.directives.FieldSet
import com.expediagroup.graphql.generator.federation.directives.KeyDirective

@KeyDirective(fields = FieldSet("id"), resolvable = false)
data class User(
    val id: String,
)
