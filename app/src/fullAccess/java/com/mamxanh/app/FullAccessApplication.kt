package com.mamxanh.app

import com.mamxanh.app.data.local.NewGardenInitializer
import com.mamxanh.shared.data.sql.GameSqlConnection
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.model.FULL_ACCESS_TEST_SPECIES_ID
import com.mamxanh.shared.model.HOUR_MS
import com.mamxanh.shared.model.fullAccessTestSpeciesEnabled
import com.mamxanh.shared.model.lifecycleProfiles
import com.mamxanh.shared.time.SystemGameClock
import com.mamxanh.shared.time.treeDateAt

class FullAccessApplication :
    MamXanhApplication(),
    NewGardenInitializer {
    override fun onCreate() {
        fullAccessTestSpeciesEnabled = true
        super.onCreate()
    }

    override fun initializeNewGarden(connection: GameSqlConnection) {
        fullAccessTestSpeciesEnabled = true
        val clock = SystemGameClock()
        val now = clock.now()
        val zone = clock.zone()
        val today = treeDateAt(now, zone)

        connection.execute("UPDATE meta SET v=? WHERE k='coins'", listOf(STARTING_COINS.toString()))
        connection.execute(
            "INSERT INTO wallet(id,date,type,entity,at,nominal,amount,balance) VALUES(?,?,'MIGRATION','',?,?,?,?)",
            listOf("full-access-opening-balance", today, now, STARTING_COINS, STARTING_COINS, STARTING_COINS),
        )
        connection.execute("UPDATE meta SET v='1' WHERE k='onboarded'")
        connection.execute("UPDATE meta SET v='0' WHERE k='free_seed_available'")
        connection.execute("DELETE FROM inventory WHERE item='snake'")
        connection.execute(
            "INSERT OR REPLACE INTO inventory(item,quantity) VALUES(?,3)",
            listOf(FULL_ACCESS_TEST_SPECIES_ID),
        )

        val animatedProfiles = lifecycleProfiles.filterNot { it.id == FULL_ACCESS_TEST_SPECIES_ID }
        val occupiedSections = ((animatedProfiles.size + 1) + PLOTS_PER_SECTION - 1) / PLOTS_PER_SECTION
        connection.execute("UPDATE garden_sections SET unlocked=1 WHERE id<=?", listOf(occupiedSections))
        connection.execute(
            "UPDATE garden_plots SET unlocked=1 WHERE id<=?",
            listOf(occupiedSections * PLOTS_PER_SECTION),
        )

        animatedProfiles.forEachIndexed { index, profile ->
            val plotId = index + 1
            val plantedAt = now - profile.minimumAgeMillis
            connection.execute(
                """
                INSERT INTO trees(id,species_id,name,growth,planted,lifecycle_version,birth_at,zone,sim_at,
                    growth_units,growth_days,growth_day,water_until,life_state,matured_at)
                VALUES(?,?,?,120,?,3,?,?,?,?,?,?,?,'MATURE',?)
                """.trimIndent(),
                listOf(
                    plotId,
                    profile.id,
                    AppText.plantName(profile.id, ""),
                    treeDateAt(plantedAt, zone),
                    plantedAt,
                    zone,
                    now,
                    profile.finalUnits,
                    profile.requiredGrowthDays,
                    today,
                    now + 8 * HOUR_MS,
                    now,
                ),
            )
            connection.execute("UPDATE garden_plots SET tree_id=? WHERE id=?", listOf(plotId, plotId))
        }
    }

    private companion object {
        const val PLOTS_PER_SECTION = 6
        const val STARTING_COINS = 1_000_000
    }
}
