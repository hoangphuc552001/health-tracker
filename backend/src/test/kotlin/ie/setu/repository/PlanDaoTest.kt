package ie.setu.repository

import ie.setu.domain.Plan
import ie.setu.helpers.plans
import ie.setu.helpers.populatePlanTable
import ie.setu.helpers.populateUserTable
import ie.setu.model.Plans
import ie.setu.repository.PlanDAO
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PlanDaoTest {

    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    @Nested
    inner class ReadPlans {
        @Test
        fun `find by user id returns plans for existing user`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val userPlans = planDAO.findByUserId(1)
                assertEquals(1, userPlans.size)
                assertEquals("Marathon Training", userPlans[0].name)
            }
        }

        @Test
        fun `find by plan id returns plan when it exists`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val plan = planDAO.findByPlanId(1)
                assertEquals("Marathon Training", plan?.name)
            }
        }

        @Test
        fun `find by plan id returns null when plan does not exist`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val plan = planDAO.findByPlanId(3)
                assertEquals(null, plan)
            }
        }
    }

    @Nested
    inner class CreatePlans {
        @Test
        fun `save plan returns plan id when successful`() {
            transaction {
                populateUserTable()
                populatePlanTable()
                val planDAO = PlanDAO()
                val newPlan = Plan(id = 0, userId = 1, name = "New Plan Test", description = null,
                    startDate = null, endDate = null, minDistanceKm = null, minDurationMin = null, minCalories = null,
                    minActivityCount = null, status = "ACTIVE", completedAt = null, createdBy = 1,
                    createdAt = null, updatedAt = null, assignTo = null)
                val planId = planDAO.save(newPlan)
                assertEquals(true, planId != null)
            }
        }
    }

    @Nested
    inner class UpdatePlans {
        @Test
        fun `update plan status returns number of rows updated`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val rowsUpdated = planDAO.updatePlanStatus(1, "COMPLETED")
                assertEquals(1, rowsUpdated)
            }
        }

        @Test
        fun `get plans by user id and status returns matching plans`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val activePlans = planDAO.getPlansByUserIdAndStatus(1, "ACTIVE")
                assertEquals(1, activePlans.size)
            }
        }

        @Test
        fun `update plan returns number of rows updated`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val updatedPlan = Plan(id = 1, userId = 1, name = "Updated Plan",
                    description = null, startDate = null, endDate = null, minDistanceKm = null,
                    minDurationMin = null, minCalories = null, minActivityCount = null, status = "ACTIVE",
                    completedAt = null, createdBy = 1, createdAt = null, updatedAt = null, assignTo = null)
                val rowsUpdated = planDAO.update(1, updatedPlan)
                assertEquals(1, rowsUpdated)
            }
        }
    }

    @Nested
    inner class DeletePlans {
        @Test
        fun `delete plan returns number of rows deleted`() {
            transaction {
                populateUserTable()
                val planDAO = populatePlanTable()
                val rowsDeleted = planDAO.delete(1)
                assertEquals(1, rowsDeleted)
            }
        }
    }
}
