package com.example.data.local

object StarterPlants {
    val rooms = listOf("Living Room", "Bedroom", "Balcony", "Office", "Kitchen")

    fun createStarterPlants(): List<PlantEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PlantEntity(
                name = "Monstera Deliciosa",
                species = "Swiss Cheese Plant",
                room = "Living Room",
                sunlightLevel = SunlightLevel.BRIGHT_INDIRECT.name,
                waterIntervalDays = 7,
                fertilizeIntervalDays = 28,
                humidityLevel = HumidityLevel.HIGH.name,
                potSize = "10 in cream ceramic",
                notes = "Wipe leaves weekly with a damp cloth to keep fenestrations glossy and dust-free.",
                presetImageKey = "monstera",
                healthStatus = HealthStatus.HEALTHY.name,
                lastWateredAt = DateUtils.daysAgo(7), // Due today
                lastFertilizedAt = DateUtils.daysAgo(20),
                createdAt = now - 86_400_000L * 45
            ),
            PlantEntity(
                name = "Golden Pothos",
                species = "Epipremnum aureum",
                room = "Office",
                sunlightLevel = SunlightLevel.MEDIUM_INDIRECT.name,
                waterIntervalDays = 6,
                fertilizeIntervalDays = 30,
                humidityLevel = HumidityLevel.MEDIUM.name,
                potSize = "6 in matte white",
                notes = "Trailing vines love occasional pinching to encourage fuller growth on the shelf.",
                presetImageKey = "pothos",
                healthStatus = HealthStatus.HEALTHY.name,
                lastWateredAt = DateUtils.daysAgo(7), // 1 day overdue
                lastFertilizedAt = DateUtils.daysAgo(28),
                createdAt = now - 86_400_000L * 60
            ),
            PlantEntity(
                name = "Fiddle Leaf Fig",
                species = "Ficus lyrata",
                room = "Living Room",
                sunlightLevel = SunlightLevel.BRIGHT_INDIRECT.name,
                waterIntervalDays = 8,
                fertilizeIntervalDays = 21,
                humidityLevel = HumidityLevel.MEDIUM.name,
                potSize = "12 in seagrass basket",
                notes = "Rotate pot a quarter turn every watering day so growth stays upright and even.",
                presetImageKey = "fiddle",
                healthStatus = HealthStatus.RECOVERING.name,
                lastWateredAt = DateUtils.daysAgo(5), // Due in 3 days
                lastFertilizedAt = DateUtils.daysAgo(14),
                createdAt = now - 86_400_000L * 30
            ),
            PlantEntity(
                name = "Snake Plant",
                species = "Dracaena trifasciata",
                room = "Bedroom",
                sunlightLevel = SunlightLevel.LOW.name,
                waterIntervalDays = 14,
                fertilizeIntervalDays = 45,
                humidityLevel = HumidityLevel.LOW.name,
                potSize = "7 in terracotta",
                notes = "Allow soil to dry completely between waterings. Terracotta helps wick extra moisture.",
                presetImageKey = "snake",
                healthStatus = HealthStatus.HEALTHY.name,
                lastWateredAt = DateUtils.daysAgo(4), // Due in 10 days
                lastFertilizedAt = DateUtils.daysAgo(10),
                createdAt = now - 86_400_000L * 90
            )
        )
    }

    fun createStarterLogs(plantIds: List<Long>): List<CareLogEntity> {
        if (plantIds.size < 4) return emptyList()
        return listOf(
            CareLogEntity(
                plantId = plantIds[0],
                actionType = CareActionType.WATER.name,
                note = "Soaked thoroughly until water drained from bottom",
                timestamp = DateUtils.daysAgo(7)
            ),
            CareLogEntity(
                plantId = plantIds[0],
                actionType = CareActionType.MIST.name,
                note = "Morning misting and leaf dusting",
                timestamp = DateUtils.daysAgo(3)
            ),
            CareLogEntity(
                plantId = plantIds[1],
                actionType = CareActionType.WATER.name,
                note = "Top inch was dry",
                timestamp = DateUtils.daysAgo(7)
            ),
            CareLogEntity(
                plantId = plantIds[2],
                actionType = CareActionType.FERTILIZE.name,
                note = "Half-strength balanced liquid fertilizer",
                timestamp = DateUtils.daysAgo(14)
            ),
            CareLogEntity(
                plantId = plantIds[3],
                actionType = CareActionType.WATER.name,
                note = "Light deep soak, drained saucer after 10 minutes",
                timestamp = DateUtils.daysAgo(4)
            )
        )
    }
}
