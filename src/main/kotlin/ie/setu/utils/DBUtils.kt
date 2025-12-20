package ie.setu.utils

import ie.setu.domain.Activity
import ie.setu.domain.Plan
import ie.setu.domain.User
import ie.setu.model.Activities
import ie.setu.model.Plans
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
)

fun mapToPlan(it: ResultRow) = Plan(
    id = it[Plans.id],
    userId = it[Plans.userId],
    name = it[Plans.planName],
    description = it[Plans.description],
    startDate = it[Plans.startDate],
    endDate = it[Plans.endDate],
    minDistanceKm = it[Plans.minDistanceKm],
    minDurationMin = it[Plans.minDurationMin],
    minCalories = it[Plans.minCalories],
    minActivityCount = it[Plans.minActivityCount],
    status = it[Plans.status],
    completedAt = it[Plans.completedAt],
    createdBy = it[Plans.createdBy],
    createdAt = it[Plans.createdAt],
    updatedAt = it[Plans.updatedAt]
)