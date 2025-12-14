package ie.setu.utils

import ie.setu.domain.Activity
import ie.setu.domain.Goal
import ie.setu.domain.GoalStatus
import ie.setu.domain.User
import ie.setu.model.Activities
import ie.setu.model.Goals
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
    userId = it[Activities.userId],
    description = it[Activities.description],
    duration = it[Activities.duration],
    calories = it[Activities.calories],
    started = it[Activities.started],
    activityType = it[Activities.activityType],
    distanceKm = it[Activities.distanceKm],
    paceMinPerKm = it[Activities.paceMinPerKm],
    elevationGainM = it[Activities.elevationGainM],
    averageHeartRate = it[Activities.averageHeartRate],
    maxHeartRate = it[Activities.maxHeartRate],
    perceivedEffort = it[Activities.perceivedEffort],
    weatherCondition = it[Activities.weatherCondition],
    temperatureC = it[Activities.temperatureC],
    location = it[Activities.location],
    routeData = it[Activities.routeData],
    splits = it[Activities.splits],
    tags = it[Activities.tags],
    notes = it[Activities.notes],
    createdAt = it[Activities.createdAt],
    updatedAt = it[Activities.updatedAt]
)

fun mapToGoal(it: ResultRow) = Goal(
    id = it[Goals.id],
    userId = it[Goals.userId],
    name = it[Goals.name],
    description = it[Goals.description],
    startDate = it[Goals.startDate],
    endDate = it[Goals.endDate],
    minDistanceKm = it[Goals.minDistanceKm],
    minDurationMin = it[Goals.minDurationMin],
    minCalories = it[Goals.minCalories],
    minActivityCount = it[Goals.minActivityCount],
    status = GoalStatus.valueOf(it[Goals.status]),
    completedAt = it[Goals.completedAt],
    createdByUserId = it[Goals.createdByUserId],
    createdAt = it[Goals.createdAt],
    updatedAt = it[Goals.updatedAt]
)