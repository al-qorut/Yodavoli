package smk.adzikro.yodavoli.server.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init(
        //jdbcURL: String = "jdbc:h2:mem:sibatvoli;DB_CLOSE_DELAY=-1",
        jdbcURL: String = "jdbc:h2:file:./data/sibatvoli;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE",
        driverClassName: String = "org.h2.Driver"
    ) {
        val database = Database.connect(jdbcURL, driverClassName)

        transaction(database) {
            SchemaUtils.create(Users, Athletes, Measurements, TalentResults)
        }
    }
}
