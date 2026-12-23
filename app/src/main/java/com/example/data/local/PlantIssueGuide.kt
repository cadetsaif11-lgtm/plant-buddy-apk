package com.example.data.local

data class PlantIssue(
    val id: String,
    val title: String,
    val category: String,
    val severity: DiagnosisSeverity,
    val symptoms: List<String>,
    val causes: List<String>,
    val remedies: List<String>,
    val prevention: String
)

object PlantIssueGuide {
    val issues = listOf(
        PlantIssue(
            id = "overwatering",
            title = "Overwatering & Root Stress",
            category = "Watering",
            severity = DiagnosisSeverity.MODERATE,
            symptoms = listOf(
                "Yellowing lower leaves that feel soft or limp",
                "Soil stays soggy more than 5–7 days after watering",
                "Musty odor from the potting mix"
            ),
            causes = listOf(
                "Watering on a rigid schedule without checking soil moisture",
                "Pot lacks drainage holes or saucer holds standing water",
                "Dense soil retaining too much water"
            ),
            remedies = listOf(
                "Pause watering until the top 2 inches of soil are dry",
                "Empty catch saucers 10 minutes after every soak",
                "Move to brighter indirect light to speed up evaporation",
                "Check roots for dark mushy sections and repot into fresh aerated mix if needed"
            ),
            prevention = "Always finger-test the top 1–2 inches of soil before watering and use pots with drainage holes."
        ),
        PlantIssue(
            id = "underwatering",
            title = "Underwatering & Drought Stress",
            category = "Watering",
            severity = DiagnosisSeverity.MILD,
            symptoms = listOf(
                "Dry, crispy brown leaf tips and curling edges",
                "Soil pulls away from the sides of the pot",
                "Leaves droop quickly and stems feel lightweight"
            ),
            causes = listOf(
                "Long gaps between waterings during warm or dry weather",
                "Root-bound plant whose soil cannot hold enough water",
                "Hot vents or direct afternoon sun increasing evaporation"
            ),
            remedies = listOf(
                "Bottom-water in a basin of room-temperature water for 20–30 minutes",
                "Trim only fully dried brown tips using clean scissors",
                "Slightly shorten watering intervals during summer"
            ),
            prevention = "Adjust watering frequency seasonally and keep plants away from heating vents."
        ),
        PlantIssue(
            id = "root_rot",
            title = "Root Rot",
            category = "Fungal",
            severity = DiagnosisSeverity.SEVERE,
            symptoms = listOf(
                "Black, mushy roots that detach easily when touched",
                "Widespread yellowing and sudden wilting even in wet soil",
                "Sour, decaying smell near the base of the stem"
            ),
            causes = listOf(
                "Prolonged waterlogged soil depriving roots of oxygen",
                "Opportunistic soil fungi (Pythium, Phytophthora)"
            ),
            remedies = listOf(
                "Gently remove plant and rinse old wet soil off the roots",
                "Snip away every dark or mushy root with sterilized shears",
                "Repot into a clean pot with drainage and fresh chunky potting mix",
                "Hold off on fertilizer until new healthy growth emerges"
            ),
            prevention = "Add 20–30% perlite or orchid bark to standard potting soil for fast drainage."
        ),
        PlantIssue(
            id = "spider_mites",
            title = "Spider Mites",
            category = "Pests",
            severity = DiagnosisSeverity.MODERATE,
            symptoms = listOf(
                "Fine silken webbing between stems and leaf undersides",
                "Tiny pale stippling dots across upper leaf surfaces",
                "Leaves gradually look dusty, dull, or bronzed"
            ),
            causes = listOf(
                "Warm, dry indoor air with low airflow",
                "Hitchhiking on newly introduced houseplants"
            ),
            remedies = listOf(
                "Isolate the affected plant immediately",
                "Rinse foliage thoroughly with lukewarm shower spray",
                "Wipe stems and undersides with diluted neem oil or insecticidal soap every 5 days for 3 weeks"
            ),
            prevention = "Boost ambient humidity and inspect new plants for 2 weeks before placing them near others."
        ),
        PlantIssue(
            id = "fungus_gnats",
            title = "Fungus Gnats",
            category = "Pests",
            severity = DiagnosisSeverity.MILD,
            symptoms = listOf(
                "Tiny dark mosquito-like flies hovering around soil",
                "Movement visible on damp soil surface when disturbed"
            ),
            causes = listOf(
                "Constantly moist top layer of organic potting soil",
                "Standing water inside decorative cache pots"
            ),
            remedies = listOf(
                "Let the top 2 inches of soil dry out fully between waterings",
                "Place yellow sticky traps near the soil line for adults",
                "Water once with Bacillus thuringiensis (BTI) soak to eliminate larvae"
            ),
            prevention = "Switch to bottom watering so the top layer of soil remains drier."
        ),
        PlantIssue(
            id = "powdery_mildew",
            title = "Powdery Mildew",
            category = "Fungal",
            severity = DiagnosisSeverity.MODERATE,
            symptoms = listOf(
                "White, chalky or flour-like spots spreading across leaves",
                "Distorted or curling new leaf growth"
            ),
            causes = listOf(
                "High humidity combined with poor air circulation",
                "Cool damp nights and crowded foliage"
            ),
            remedies = listOf(
                "Isolate plant and improve gentle room airflow",
                "Remove heavily coated leaves and wipe mildly affected ones",
                "Spray weekly with diluted potassium bicarbonate or neem oil solution"
            ),
            prevention = "Space plants apart and avoid wetting foliage late in the evening."
        ),
        PlantIssue(
            id = "leaf_scorch",
            title = "Sunburn / Leaf Scorch",
            category = "Light",
            severity = DiagnosisSeverity.MILD,
            symptoms = listOf(
                "Bleached white or crisp tan patches on sun-facing leaves",
                "Dry papery texture right where direct rays hit the foliage"
            ),
            causes = listOf(
                "Sudden move from shade into intense direct afternoon sun",
                "Leaves pressing directly against hot sunny window glass"
            ),
            remedies = listOf(
                "Pull the plant 2–3 feet back or filter light with a sheer curtain",
                "Keep damaged leaves if mostly green so they still support photosynthesis"
            ),
            prevention = "Acclimate plants gradually over 1–2 weeks when changing light intensity."
        ),
        PlantIssue(
            id = "chlorosis",
            title = "Nutrient Deficiency (Pale Leaves)",
            category = "Nutrition",
            severity = DiagnosisSeverity.MILD,
            symptoms = listOf(
                "Uniform pale green or yellow leaves with darker green veins",
                "Slow, stunted growth during spring and summer"
            ),
            causes = listOf(
                "Depleted potting mix after 12+ months without refreshing",
                "Skipped fertilizing during active growing season"
            ),
            remedies = listOf(
                "Feed with a half-strength balanced liquid houseplant fertilizer",
                "Refresh top 1–2 inches of soil with worm castings or fresh mix"
            ),
            prevention = "Follow a gentle monthly fertilizing routine during active spring/summer growth."
        )
    )
}
