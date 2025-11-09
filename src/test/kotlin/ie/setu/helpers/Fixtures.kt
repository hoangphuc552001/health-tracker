package ie.setu.helpers

import ie.setu.domain.Activity
import ie.setu.domain.User
import org.joda.time.DateTime


val nonExistingEmail = "112233445566778testUser@xxxxx.xx"
val validName = "Test User 1"
val validEmail = "testuser1@test.com"

val users = arrayListOf<User>(
    User(name = "Alice Wonderland", email = "alice@wonderland.com", id = 1),
    User(name = "Bob Cat", email = "bob@cat.ie", id = 2),
    User(name = "Mary Contrary", email = "mary@contrary.com", id = 3),
    User(name = "Carol Singer", email = "carol@singer.com", id = 4)
)

val activities = arrayListOf<Activity>(
    Activity(id = 1, description = "Running", duration = 30.0, calories = 300, started = DateTime.parse("2024-01-01T10:00:00"), userId = 1),
    Activity(id = 2, description = "Cycling", duration = 45.0, calories = 400, started = DateTime.parse("2024-01-02T14:00:00"), userId = 1),
    Activity(id = 3, description = "Swimming", duration = 20.0, calories = 200, started = DateTime.parse("2024-01-03T09:00:00"), userId = 2),
    Activity(id = 4, description = "Walking", duration = 60.0, calories = 250, started = DateTime.parse("2024-01-04T16:00:00"), userId = 2)
)

