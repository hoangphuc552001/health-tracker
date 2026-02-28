package ie.setu.model

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

object Campaigns : Table("campaigns") {
    val id = integer("id").autoIncrement()
    val campaignName = text("campaign_name")
    val description = text("description").nullable()
    val startDate = datetime("start_date")
    val endDate = datetime("end_date")
    val status = text("status").default("ACTIVE")
    val completedAt = datetime("completed_at").nullable()
    val createdBy = integer("created_by").references(Users.id).nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    override val primaryKey = PrimaryKey(id, name = "PK_campaigns_id")
}
