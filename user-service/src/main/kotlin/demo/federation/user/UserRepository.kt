package demo.federation.user

class UserRepository {
    private val users = listOf(
        User(id = "u1", name = "Ada Lovelace", username = "ada"),
        User(id = "u2", name = "Grace Hopper", username = "grace"),
        User(id = "u3", name = "Linus Torvalds", username = "linus"),
    )

    fun findAll(): List<User> = users

    fun findById(id: String): User? = users.firstOrNull { it.id == id }
}
