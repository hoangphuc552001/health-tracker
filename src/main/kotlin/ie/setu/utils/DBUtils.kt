package ie.setu.utils

import ie.setu.domain.Activity
import ie.setu.domain.User
import ie.setu.model.Activities
import ie.setu.model.Users
import org.jetbrains.exposed.sql.ResultRow

fun mapToUser(it: ResultRow) = User(
    id = it[Users.id],
    name = it[Users.name],
    email = it[Users.email],
    lastLoginAt = it[Users.lastLoginAt],
    status = it[Users.status],
    role = it[Users.role]
)

fun mapToActivity(it: ResultRow) = Activity(
    id = it[Activities.id],
    description = it[Activities.description],
    duration = it[Activities.duration],
    started = it[Activities.started],
    calories = it[Activities.calories],
    userId = it[Activities.userId]
)