package ie.setu.repository

import ie.setu.helpers.populateRunnerMetricTable
import ie.setu.helpers.populateUserTable
import ie.setu.repository.RunnerBodyMetricDAO
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class RunnerBodyMetricDaoTest {

    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    @Nested
    inner class CreateRunnerMetrics {
        @Test
        fun `create runner metric returns user id when successful`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val runnerDAO = RunnerBodyMetricDAO()
                val userId = runnerDAO.create(1)
                assertEquals(1, userId)
            }
        }
    }

    @Nested
    inner class ReadRunnerMetrics {
        @Test
        fun `find by user id returns runner metrics when they exist`() {
            transaction {
                populateUserTable()
                val runnerDAO = populateRunnerMetricTable()

                val metrics = runnerDAO.findByUserId(1)
                assertEquals(true, metrics != null)
                assertEquals(1, metrics?.userId)
            }
        }

        @Test
        fun `find by user id returns null when metrics do not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val runnerDAO = RunnerBodyMetricDAO()

                val metrics = runnerDAO.findByUserId(3)
                assertEquals(null, metrics)
            }
        }
    }

    @Nested
    inner class UpdateRunnerMetrics {
        @Test
        fun `update runner metrics returns number of rows updated`() {
            transaction {
                populateUserTable()
                val runnerDAO = populateRunnerMetricTable()

                val rowsUpdated = runnerDAO.update(userId = 1, heightCm = 180.0, weightKg = 75.0)
                assertEquals(1, rowsUpdated)

                val updatedMetrics = runnerDAO.findByUserId(1)
                assertEquals(180.0, updatedMetrics?.heightCm)
                assertEquals(75.0, updatedMetrics?.weightKg)
            }
        }
    }
}
