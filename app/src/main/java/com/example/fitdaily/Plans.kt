package com.example.fitdaily

enum class AgeGroup(val label: String, val goal: Int, val workouts: List<String>, val meals: List<String>) {
    TEEN("13–17", 10000,
        listOf("Sport or cycling, 45 min", "Bodyweight strength, 25 min", "Running games, 40 min", "Yoga and stretching, 25 min", "Swimming or dancing, 45 min", "Team sport, 60 min", "Rest or easy walk"),
        listOf("Milk or curd, whole-grain breakfast, fruit", "Rice or roti, beans/eggs/chicken, vegetables", "Fruit with nuts, or a sandwich", "Protein, grains, vegetables, curd")),
    ADULT("18–39", 9000,
        listOf("Full-body strength, 40 min", "Brisk walk or jog, 30 min", "Upper body and core, 35 min", "Yoga, 30 min", "Lower body strength, 40 min", "Cycling or swimming, 45 min", "Rest"),
        listOf("Oats or eggs, fruit", "Half plate vegetables, quarter grains, quarter protein", "Nuts, sprouts or yogurt", "Dal, fish or tofu with vegetables and some grains")),
    MIDLIFE("40–59", 8000,
        listOf("Brisk walk, 35 min", "Light strength, 30 min", "Cycling, 30 min", "Yoga and mobility, 30 min", "Strength and balance, 30 min", "Long walk, 45 min", "Rest"),
        listOf("High-fibre porridge, seeds, fruit", "Vegetables, millet or brown rice, lean protein", "Fruit or roasted chickpeas", "Light soup, vegetables, protein; go easy on salt")),
    SENIOR("60+", 6000,
        listOf("Easy walk, 30 min", "Chair strength, 20 min", "Balance practice, 20 min", "Gentle yoga, 20 min", "Walk, 30 min", "Light strength and stretching, 20 min", "Rest"),
        listOf("Soft porridge with milk, fruit", "Soft grains, lentils or fish, cooked vegetables", "Curd or a small handful of ground nuts", "Vegetable soup with protein, early and light"))
}

fun tips(steps: Int, goal: Int): List<String> {
    val pct = steps * 100 / goal
    return when {
        pct >= 100 -> listOf("Goal reached. Well done.", "Stretch for 5 minutes and drink some water.", "Protect your sleep so you recover.")
        pct >= 70 -> listOf("Almost there: ${goal - steps} steps left.", "A 10–15 minute walk will help close the gap.")
        pct >= 30 -> listOf("Good progress.", "Take calls on your feet and use the stairs.", "Plan a short walk after your next meal.")
        else -> listOf("Start small with a 5 minute walk.", "Set an hourly reminder to stand and move.")
    }
}
