package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FitnessLog
import com.example.data.FitnessRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data structures for workouts and diets
data class Exercise(
    val name: String,
    val description: String,
    val targetMuscle: String,
    val durationOrReps: String,
    val scientificTip: String
)

data class WorkoutCategory(
    val name: String,
    val iconName: String, // mapped to built-in Vector Icons in UI
    val description: String,
    val exercises: List<Exercise>
)

data class DietCategory(
    val type: String,
    val description: String,
    val recommendedFoods: List<String>,
    val foodsToAvoid: List<String>,
    val dailySchedule: String
)

class FitnessViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FitnessRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FitnessRepository(database.fitnessDao())
    }

    // Direct access to logged histories
    val allLogs: StateFlow<List<FitnessLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val todayDateStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Simulated/logged tracking variables for today
    var todaySteps by mutableStateOf(0)
        private set
    var todayCaloriesBurned by mutableStateOf(0)
        private set
    var todayWeightInput by mutableStateOf("70.0")
    var todayWaterMl by mutableStateOf(0)
        private set
    var todayActiveMinutes by mutableStateOf(0)
        private set

    // BMR State Values
    var bmrWeight by mutableStateOf("75")
    var bmrHeight by mutableStateOf("175")
    var bmrAge by mutableStateOf("28")
    var bmrGenderIsMale by mutableStateOf(true)
    var bmrActivityLevel by mutableStateOf("Moderate (3-5 workouts/week)")
    var bmrGoal by mutableStateOf("Fitness (Maintenance)")

    // Outputs
    var calculatedBmr by mutableStateOf(0.0)
        private set
    var calculatedTdee by mutableStateOf(0.0)
        private set
    var calculatedTargetCalories by mutableStateOf(0.0)
        private set
    var proteinGrams by mutableStateOf(0)
        private set
    var carbGrams by mutableStateOf(0)
        private set
    var fatGrams by mutableStateOf(0)
        private set

    // Privacy Switch state
    var clientPrivacyAgreed by mutableStateOf(true)

    init {
        // Load initial values for today if already saved in db
        loadTodayLog()
        // Do an initial BMR macro calculation with defaults
        calculateBmrAndMacros()
    }

    private fun loadTodayLog() {
        viewModelScope.launch {
            val existing = repository.getLogByDate(todayDateStr)
            if (existing != null) {
                todaySteps = existing.steps
                todayCaloriesBurned = existing.caloriesBurned
                todayWeightInput = existing.weight.toString()
                todayWaterMl = existing.waterIntakeMl
                todayActiveMinutes = existing.activeMinutes
            } else {
                // Pre-populate with a base record if empty
                val currentWeight = todayWeightInput.toDoubleOrNull() ?: 70.0
                val fresh = FitnessLog(
                    date = todayDateStr,
                    steps = 0,
                    caloriesBurned = 0,
                    weight = currentWeight,
                    waterIntakeMl = 0,
                    activeMinutes = 0
                )
                repository.insertLog(fresh)
            }
        }
    }

    private fun saveTodayState() {
        viewModelScope.launch {
            val weightVal = todayWeightInput.toDoubleOrNull() ?: 70.0
            val existing = repository.getLogByDate(todayDateStr)
            val log = FitnessLog(
                id = existing?.id ?: 0,
                date = todayDateStr,
                steps = todaySteps,
                caloriesBurned = todayCaloriesBurned,
                weight = weightVal,
                waterIntakeMl = todayWaterMl,
                activeMinutes = todayActiveMinutes
            )
            repository.insertLog(log)
        }
    }

    fun addSteps(amount: Int) {
        todaySteps += amount
        // 1000 steps roughly burns 40 calories depending on pace
        todayCaloriesBurned += (amount * 0.04).toInt()
        todayActiveMinutes += (amount * 0.01).toInt() // roughly 1 minute per 100 steps brisk walk
        saveTodayState()
    }

    fun addWater(ml: Int) {
        todayWaterMl += ml
        saveTodayState()
    }

    fun resetWater() {
        todayWaterMl = 0
        saveTodayState()
    }

    fun updateWeight(weightStr: String) {
        todayWeightInput = weightStr
        saveTodayState()
    }

    fun addManualCalories(valCal: Int) {
        todayCaloriesBurned += valCal
        saveTodayState()
    }

    // Calculate BMR & Macros
    fun calculateBmrAndMacros() {
        val w = bmrWeight.toDoubleOrNull() ?: return
        val h = bmrHeight.toDoubleOrNull() ?: return
        val a = bmrAge.toDoubleOrNull() ?: return

        // Harris-Benedict revised formula
        val bmr = if (bmrGenderIsMale) {
            (10.0 * w) + (6.25 * h) - (5.0 * a) + 5.0
        } else {
            (10.0 * w) + (6.25 * h) - (5.0 * a) - 161.0
        }
        calculatedBmr = bmr

        val multiplier = when {
            bmrActivityLevel.contains("Sedentary") -> 1.2
            bmrActivityLevel.contains("Light") -> 1.375
            bmrActivityLevel.contains("Moderate") -> 1.55
            bmrActivityLevel.contains("Very") -> 1.725
            else -> 1.9
        }
        val tdee = bmr * multiplier
        calculatedTdee = tdee

        // Ratios based on Fitness Goal
        var targetCalories = tdee
        var pRatio = 0.20 // Fitness balanced
        var cRatio = 0.50
        var fRatio = 0.30

        when {
            bmrGoal.contains("Bodybuilding") -> {
                targetCalories = tdee + 350 // Bulking surplus
                pRatio = 0.30  // High protein
                cRatio = 0.45  // Medium-high carbs
                fRatio = 0.25  // Controlled fats
            }
            bmrGoal.contains("Fat Loss") -> {
                targetCalories = tdee - 500 // Cutting deficit
                pRatio = 0.40  // High thermic retention protein
                cRatio = 0.30  // Restricted complex carbs
                fRatio = 0.30  // Healthy fats
            }
        }

        calculatedTargetCalories = targetCalories

        // 1g Protein = 4 kcal, 1g Carb = 4 kcal, 1g Fat = 9 kcal
        proteinGrams = ((targetCalories * pRatio) / 4.0).toInt()
        carbGrams = ((targetCalories * cRatio) / 4.0).toInt()
        fatGrams = ((targetCalories * fRatio) / 9.0).toInt()
    }

    // Seeded exercise profiles by layout requirement
    val workoutSuites = listOf(
        WorkoutCategory(
            name = "Equipment Master",
            iconName = "Equipment",
            description = "High efficiency training using Gym, TRX, Medicine Ball, Braces & Jumping ropes",
            exercises = listOf(
                Exercise("TRX Suspended Row", "Keep your core tight, pull chest up toward the anchors.", "Upper Back, Lats", "3 sets x 12 reps", "TRX works deep core stabilizers through suspension angle adjustment."),
                Exercise("Medicine Ball Slam", "Raise dynamic ball overhead, extend fully, slam violently onto floor.", "Full Body, Power", "4 sets x 10 reps", "Use your core muscles to drive down, not just your arms."),
                Exercise("Rubber Band Clamshells", "Wrap bands around knees. Open knees keeping heels in contact.", "Glutes medius, Hip stabilization", "3 sets x 15 reps", "Increases patellar tracking safety by activating deep external rotators."),
                Exercise("Gym Barbell Back Squat", "Load bar across traps, push absolute hips back, descend to parallel.", "Quads, Glutes", "4 sets x 8 reps", "Keep chest proud, spinal neutrality, knees tracking over outer midfoot."),
                Exercise("Jump Rope High-Speed Skips", "Jump on balls of feet. Turn rope using small wrist circles.", "Cardio, Calves, Agility", "5 rounds x 2 mins", "Maintains bone density and enhances ankles joint dynamic elasticity.")
            )
        ),
        WorkoutCategory(
            name = "Plyometrics, Tabata & Kickboxing",
            iconName = "Intense",
            description = "Explosive cardiorespiratory calorie burn and agility endurance drills",
            exercises = listOf(
                Exercise("Tabata Jump Squat", "Explode vertically up, absorb land landing quietly in squat.", "Quads, Calves, Cardiovascular", "8 intervals (20s On / 10s Rest)", "Maximizes cellular EPOC calorie-burning up to 24 hours post-workout."),
                Exercise("Kickboxing 1-2-Jab-Cross-Hook", "Assume athletic fighter stance, extend sharp hooks and jabs.", "Shoulders, Rotator cuff, Obliques", "3 rounds x 3 mins", "Pivot from the hips to generate power from the ground safely."),
                Exercise("Tabata Burpees", "Drop to high plank, touch chest to floor, explosive vertical jump.", "Full Body, Cardiorespiratory", "8 intervals (20s On / 10s Rest)", "The ultimate functional anaerobic threshold conditioning drill.")
            )
        ),
        WorkoutCategory(
            name = "Neuromuscular Speed, Agility & Strength",
            iconName = "Science",
            description = "Scientific performance parameters for pure speed, dynamic cut angles, and neural power",
            exercises = listOf(
                Exercise("Science 'Angle' T-Drill Run", "Symmetric cone layout. Shuttle sprint forward, lateral shuffle side, backpedal.", "Agility, Dynamic Balance", "4 sprints x 20 seconds", "Maintain a low center of gravity to enhance visual ground orientation."),
                Exercise("Agility Ladder Footwork", "High frequency 2-in-1-out lateral foot taps throughout the grid.", "Ankle reactivity, Rapid synapses", "5 runs x 30 seconds", "Focus on ball-of-foot speed; keep arms actively punching short angles."),
                Exercise("Neural Absolute Strength Deadlift", "Pure hip hinge pull pulling heavy load with solid neutral spine.", "Posterior Chain, CNS load", "5 sets x 3 reps", "Train at 85%+ 1-Rep Max with pristine biomechanical angle for power.")
            )
        ),
        WorkoutCategory(
            name = "Disease-Specific Therapeutic Exercises",
            iconName = "Specialty",
            description = "Clinical evidence-based programming targeted at healing specific conditions",
            exercises = listOf(
                Exercise("Diabetes (Sugar) LISS Cardio", "Brisk continuous walking keeping heart rate zone between 50-65% MHR.", "Glucose disposal receptors", "30 mins daily", "Directly activates cellular GLUT-4 transporters for insulin-free sugar clearance."),
                Exercise("Hypertension Soft Aero Walk", "Gentle continuous tempo stride focusing on paced diaphragm breathing.", "Pulmonary compliance, Systolic load", "20-40 mins LISS", "Reduces peripheral artery stiffness through continuous nitric oxide synthesis."),
                Exercise("Hypotension Bodyweight Tempo Squats", "Controlled isometric squat holding the bottom target for 3 full seconds.", "Venous return, Orthostatic control", "3 sets x 8 reps", "Promotes peripheral calf muscle action to force accumulated blood back to the heart."),
                Exercise("Arthritis Joint Range Circles", "Deloaded warm water mobility tracking outer circular angles of major joint pain.", "Synovial fluids circulation", "15 mins fluid motion", "Increases nutrient-rich synovial fluid lubrication of osteoarthritic cartilage."),
                Exercise("Cancer Restorative Stretching", "Seated active decompression stretches holding zero tension bounds.", "Lymphatic drainage, Fascial path", "15 mins easy static", "Supports cortisol mitigation and increases oxygenated capillary blood flow to tissues."),
                Exercise("Severe Burn Rehabilitation Stretch", "Slow passive muscular static elongations targeted specifically at scar areas.", "Elastic tissue extensibility", "3 sets x 30 sec hold", "Prevents joint lock and skin contractures by keeping healing burn surfaces pliable.")
            )
        ),
        WorkoutCategory(
            name = "Muscle Recovery & Physiotherapy",
            iconName = "Physio",
            description = "Fascial decongestion and biomechanical joint decompression to restore active mobility",
            exercises = listOf(
                Exercise("Physio Foam Roller Release", "Roll thoracic spine and IT bands slowly, halting on tight triggers.", "Myofascial Sheaths, Lats", "5 mins continuous", "Releases connective tissue knots and speeds up oxygenated blood supply."),
                Exercise("Dynamic Hip Flexor Opener", "Kneeling lunge. Pivot pelvis inward, raising arm high to side.", "Psoas Major, Hip Alignment", "10 slow reps per side", "Combats long sitting strains, restoring pelvic tilt neutrality."),
                Exercise("Chest Opener Wall Decompression", "Place hand on vertical frame. Rotate torso opposite to open fibers.", "Pectoralis Major & Minor", "30 secs per side", "Decompresses tight shoulder cuffs to fix modern desk-adapted postures.")
            )
        )
    )

    // Scientific Bio-diets based on pathology and blood parameters
    val dietSuites = listOf(
        DietCategory(
            type = "Blood-Type Science Diets",
            description = "Pathology mapping of antigen profile immune systems relative to dietary lectin binding",
            recommendedFoods = listOf(
                "Type A (Vegetarian Agri-profile): Green vegetables, whole soy grains, flax oil, organic berries.",
                "Type B (Nomad balanced): Cultured yogurt, goat cheese, wild ocean fish, leafy green vegetables.",
                "Type AB (Modern fusion): Fresh tofu, kelp, organic marine proteins, dynamic alkaline greens.",
                "Type O (Hunter high meat): Lean red meats, dynamic spinach, broccoli, wild-caught salmon."
            ),
            foodsToAvoid = listOf(
                "Type A: Excess red dairy, high wheat gluten, processed chemicals.",
                "Type B: Hard corn kernels, heavy peanuts, factory chicken, dark sesame.",
                "Type AB: Solid red beef, corn flour, cured ham, direct sugar syrups.",
                "Type O: Heavy grains, white starches, high corn processed starches."
            ),
            dailySchedule = "Consume high mineral meals in 8-hour windows, with hydration prior to solid meal loads."
        ),
        DietCategory(
            type = "Anti-Aging & Cellular Resveratrol Diet",
            description = "Telomere-extension focused dietary structure prioritizing extreme antioxidants",
            recommendedFoods = listOf(
                "Anti-Aging Essentials: High-polyphenol green matcha tea, premium dark raw cocoa, blueberries, avocados, virgin olive oil, wild nuts."
            ),
            foodsToAvoid = listOf(
                "Cellular Aging: Advanced Glycation End-products (AGEs), refined white table sugars, trans fats, factory-fried food, excessive alcohol."
            ),
            dailySchedule = "16:8 Intermittent Fasting schedule to prompt rich cellular autophagy and SIRT1 longevity gene activation."
        ),
        DietCategory(
            type = "Clinical Pathology Disease Diets",
            description = "Specific medical diets formulated to combat severe chronic conditions and tissue reconstruction",
            recommendedFoods = listOf(
                "Diabetes (Glycemic Control): Organic leafy spinach, wild avocados, whole high-fiber grains, almonds, organic eggs.",
                "Hypertension (DASH Protocol): Organic low-fat dairy, potassium-heavy bananas, sweet potatoes, magnesium seeds.",
                "Hypotension (Hydration & Mineral): Sea-salted broth, coconut water, dark leafy minerals, high-fluid structures.",
                "Arthritis (Anti-Inflammatory): Fresh ginger, organic raw turmeric, wild salmon, chia seed Omega-3, extra olive oil.",
                "Cancer Immunity (Antioxidant Load): Cruciferous broccoli sprouts, garlic, raw berries, green tea, dark minerals.",
                "Burn Wound Healing (Hyper-Caloric): Mega high-protein whey, dynamic bovine collagen, vitamin C, zinc minerals, clean fats."
            ),
            foodsToAvoid = listOf(
                "Diabetes: Refined white flour, corn fructose syrup, sweet sweet dynamic juices.",
                "Hypertension: Heavy processed salt packets, saturated factory fat, excessive alcohol.",
                "Hypotension: Extreme dehydration phases, heavy carbohydrates which pool blood to the digestive gut.",
                "Arthritis: Refined nightshades, white sugar, hydrogenated corn seed oils.",
                "Cancer Immunity: Industrial chemical preservatives, hot smoked meats, ultra-processed empty starches.",
                "Burn Wound Healing: Empty diet salads with no caloric density, inflammatory sugar items."
            ),
            dailySchedule = "DASH and low glucose meals spread across 4 small, high-density nourishing portionings to minimize cardiovascular strain."
        )
    )
}
