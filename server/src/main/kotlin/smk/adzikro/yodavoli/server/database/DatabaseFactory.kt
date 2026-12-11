package smk.adzikro.yodavoli.server.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init() {
        val prodDbUrl = System.getenv("DB_URL")

        val database = if (!prodDbUrl.isNullOrBlank()) {
            // MODE PRODUCTION: Menggunakan PostgreSQL
            //jdbc:postgresql://aws-1-ap-northeast-1.pooler.supabase.com:5432/postgres?user=postgres.kxthqmqgtpftekxhsufy&password=[YOUR-DATABASE-PASSWORD]
            println("🚀 Connecting to Production PostgreSQL Database...")
            val config = HikariConfig().apply {
                jdbcUrl = prodDbUrl
                driverClassName = "org.postgresql.Driver"
                username = System.getenv("DB_USER") ?: ""
                password = System.getenv("DB_PASSWORD") ?: ""
                maximumPoolSize = 3 // Batasi maksimal 3 koneksi agar aman di tier gratis
                isAutoCommit = false
                transactionIsolation = "TRANSACTION_REPEATABLE_READ"
                addDataSourceProperty("prepareThreshold", "0")
                validate()
            }
            Database.connect(HikariDataSource(config))
        } else {
            // MODE LOKAL: Menggunakan H2 File Database
            //jdbcURL: String = "jdbc:h2:mem:sibatvoli;DB_CLOSE_DELAY=-1",
            //jdbcURL: String = "jdbc:h2:file:./data/sibatvoli;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE",
            //driverClassName: String = "org.h2.Driver"
            println("💻 Connecting to Local H2 Database...")
            Database.connect(
                url = "jdbc:h2:file:./data/sibatvoli;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE",
                driver = "org.h2.Driver"
            )
        }

        transaction(database) {
            SchemaUtils.create(Users, Athletes, Measurements, TalentResults)
        }
    }
}
