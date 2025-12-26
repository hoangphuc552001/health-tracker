package ie.setu.helpers

import ie.setu.config.JavalinConfig
import ie.setu.model.Users
import ie.setu.model.Activities
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object ServerContainer {

    val instance by lazy {
        System.setProperty("test.mode", "true")
        setupSharedTestDatabase()
        startServerContainer()
    }

    private fun setupSharedTestDatabase() {
        Database.connect(
            url = "jdbc:h2:mem:shared_test_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
            driver = "org.h2.Driver",
            user = "sa",
            password = ""
        )
        transaction {
            SchemaUtils.create(Users, Activities)
            populateUserTable()
        }
    }

    private fun startServerContainer(): io.javalin.Javalin {
        return JavalinConfig().startJavalinService()
    }
}
