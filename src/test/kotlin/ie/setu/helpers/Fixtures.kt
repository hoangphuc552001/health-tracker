package ie.setu.helpers

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import ie.setu.config.EnvironmentConfig
import ie.setu.domain.*
import ie.setu.domain.RunnerBodyMetric
import ie.setu.domain.repository.ActivityDAO
import ie.setu.model.*
import ie.setu.model.repository.UserDAO
import ie.setu.repository.CampaignDAO
import ie.setu.repository.PlanDAO
import ie.setu.repository.RunnerBodyMetricDAO
import org.jetbrains.exposed.sql.SchemaUtils
import org.joda.time.DateTime
import java.math.BigDecimal
import ie.setu.model.RunnerBodyMetric as RunnerBodyMetricTable


val nonExistingEmail = "112233445566778testUser@xxxxx.xx"
val validName = "Test User 1"
val validEmail = "testuser1@test.com"

val adminUserId = 1
val adminEmail = "alice@wonderland.com"

private var _adminJwtToken: String? = null

val adminJwtToken: String
    get() {
        if (_adminJwtToken == null) {
            val algorithm = Algorithm.HMAC256(EnvironmentConfig.JWT_SECRET)
            _adminJwtToken = JWT.create()
                .withSubject(adminUserId.toString())
                .withClaim("email", adminEmail)
                .withIssuedAt(java.util.Date())
                .sign(algorithm)
        }
        return _adminJwtToken!!
    }

val users = arrayListOf(
    User(id = 1, name = "Alice Wonderland", email = "alice@wonderland.com", lastLoginAt = null, status = "ACTIVE", role = "ADMIN"),
    User(id = 2, name = "Bob Cat", email = "bob@cat.ie", lastLoginAt = null, status = "ACTIVE", role = "USER"),
    User(id = 3, name = "Mary Contrary", email = "mary@contrary.com", lastLoginAt = null, status = "INACTIVE", role = "USER"),
)

val activities = arrayListOf(
    Activity(id = 1, userId = 1, description = "Running", duration = 30, calories = 300, started = DateTime.parse("2026-01-01T10:00:00")),
    Activity(id = 2, userId = 1, description = "Cycling", duration = 45, calories = 400, started = DateTime.parse("2026-01-02T14:00:00")),
    Activity(id = 3, userId = 2, description = "Swimming", duration = 20, calories = 200, started = DateTime.parse("2026-01-03T09:00:00")),
    Activity(id = 4, userId = 2, description = "Walking", duration = 60, calories = 250, started = DateTime.parse("2026-01-04T16:00:00"))
)

val campaigns = arrayListOf(
    Campaign(id = 1, campaignName = "Summer Run Challenge", description = "Summer running challenge", startDate = DateTime.parse("2026-06-01"), endDate = DateTime.parse("2026-08-31"), status = "ACTIVE", createdBy = 1),
    Campaign(id = 2, campaignName = "Winter Walk Challenge", description = "Winter walking event", startDate = DateTime.parse("2026-12-01"), endDate = DateTime.parse("2026-12-31"), status = "ACTIVE", createdBy = 2)
)

val plans = arrayListOf(
    Plan(id = 1, userId = 1, name = "Marathon Training", description = "16-week marathon prep", startDate = DateTime.parse("2026-01-01"), endDate = DateTime.parse("2026-04-30"), minDistanceKm = BigDecimal.valueOf(42.195), minDurationMin = BigDecimal.valueOf(240), minCalories = BigDecimal.valueOf(3000), minActivityCount = 3, status = "ACTIVE", completedAt = null, createdBy = 1, createdAt = DateTime.now(), updatedAt = DateTime.now(), assignTo = null),
    Plan(id = 2, userId = 2, name = "5K Training", description = "8-week 5K prep", startDate = DateTime.parse("2026-02-01"), endDate = DateTime.parse("2026-03-31"), minDistanceKm = BigDecimal.valueOf(5), minDurationMin = BigDecimal.valueOf(30), minCalories = BigDecimal.valueOf(300), minActivityCount = 2, status = "ACTIVE", completedAt = null, createdBy = 2, createdAt = DateTime.now(), updatedAt = DateTime.now(), assignTo = null)
)

val runnerMetrics = arrayListOf<RunnerBodyMetric>(
    RunnerBodyMetric(userId = 1, heightCm = 175.5, weightKg = 70.0, bodyFatPct = 15.5, gender = "Male", dateOfBirth = DateTime.parse("1990-01-01"), profileBio = "Passionate runner", primaryClub = "City Runners", heartRate = 72, location = "Dublin", createdAt = DateTime.now(), updatedAt = DateTime.now()),
    RunnerBodyMetric(userId = 2, heightCm = 168.0, weightKg = 60.0, bodyFatPct = 18.0, gender = "Female", dateOfBirth = DateTime.parse("1985-05-15"), profileBio = "Fitness enthusiast", primaryClub = "Urban Walkers", heartRate = 75, location = "Waterford", createdAt = DateTime.now(), updatedAt = DateTime.now())
)
fun populateUserTable(): UserDAO {
    SchemaUtils.create(Users)
    val userDAO = UserDAO()
    userDAO.save(users[0])
    userDAO.save(users[1])
    userDAO.save(users[2])
    return userDAO
}

fun populateActivityTable(): ActivityDAO {
    SchemaUtils.create(Activities)
    val activityDAO = ActivityDAO()
    activityDAO.save(activities[0])
    activityDAO.save(activities[1])
    activityDAO.save(activities[2])
    activityDAO.save(activities[3])
    return activityDAO
}

fun populateCampaignTable(): CampaignDAO {
    SchemaUtils.create(Campaigns)
    val campaignDAO = CampaignDAO()
    campaignDAO.save(campaigns[0])
    campaignDAO.save(campaigns[1])
    return campaignDAO
}

fun populatePlanTable(): PlanDAO {
    SchemaUtils.create(Plans)
    val planDAO = PlanDAO()
    planDAO.save(plans[0])
    planDAO.save(plans[1])
    return planDAO
}

fun populateRunnerMetricTable(): RunnerBodyMetricDAO {
    SchemaUtils.create(RunnerBodyMetricTable)
    val runnerDAO = RunnerBodyMetricDAO()
    runnerDAO.create(1)
    runnerDAO.create(2)
    return runnerDAO
}

fun populateCampaignsUsersTable(): Unit {
    SchemaUtils.create(CampaignsUsers)
}

fun generateUserToken(userId: Int, email: String): String {
    val algorithm = Algorithm.HMAC256(EnvironmentConfig.JWT_SECRET)
    return JWT.create()
        .withSubject(userId.toString())
        .withClaim("email", email)
        .withIssuedAt(java.util.Date())
        .sign(algorithm)
}
