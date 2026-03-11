package demo.federation.post.shared

import com.expediagroup.graphql.generator.annotations.GraphQLIgnore
import com.expediagroup.graphql.generator.federation.directives.FieldSet
import com.expediagroup.graphql.generator.federation.directives.KeyDirective

@KeyDirective(FieldSet("id"))
data class Post(
    val id: String,
    val title: String,
    val body: String,
    @property:GraphQLIgnore
    val authorId: String,
) {
    fun author(): User = User(id = authorId)
}
