package demo.federation.user.shared

typealias UserDb = List<User>

fun userDb(): UserDb = listOf(
    User(id = "u1", name = "Ada Lovelace", username = "ada"),
    User(id = "u2", name = "Grace Hopper", username = "grace"),
    User(id = "u3", name = "Linus Torvalds", username = "linus"),
)

fun UserDb.findAll(): List<User> = this

fun UserDb.findById(id: String): User? = firstOrNull { it.id == id }
