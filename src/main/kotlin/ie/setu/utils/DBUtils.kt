package ie.setu.utils

import ie.setu.model.User
import ie.setu.model.Users
import org.jetbrains.exposed.sql.ResultRow

fun mapToUser(it: ResultRow): User {
    return User(
        id = it[Users.id],
        name = it[Users.name],
        email = it[Users.email],
    )
}