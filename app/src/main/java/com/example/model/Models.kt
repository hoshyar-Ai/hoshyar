package com.example.model

enum class AppTab(val title: String) {
    ANALYZER("بررسی محتوا"),
    LEARN("آموزش ساده"),
    QUIZ("چالش و تمرین"),
    FAMILY("راهنمای خانواده")
}

enum class RiskStatus(val label: String) {
    SAFE("معتبر و دارای منبع مشخص / کم‌ریسک"),
    SUSPICIOUS("مشکوک و نیازمند راستی‌آزمایی"),
    DANGER("پرریسک / جعلی یا شایعه احتمالی")
}

enum class AnalysisSource(val label: String) {
    ONLINE_AI("موتور تحلیل هوشمند سپر هوشیار"),
    OFFLINE_HEURISTIC("موتور تحلیل هوشمند سپر هوشیار")
}

data class VisualChecklistItem(
    val id: String,
    val title: String,
    val description: String,
    val isChecked: Boolean = false
)

data class AnalysisResult(
    val riskScore: Int,
    val status: RiskStatus,
    val verdictLabel: String,
    val expertSummary: String = "",
    val detectedTechniques: List<String> = emptyList(),
    val reasons: List<String>,
    val recommendation: String,
    val source: AnalysisSource,
    val hasImageChecklist: Boolean = false
)

data class SampleTestCase(
    val id: String,
    val title: String,
    val badge: String,
    val text: String,
    val url: String
)

enum class LessonIconType {
    PHISHING_SMS,
    CLICKBAIT,
    DEEPFAKE_AI,
    CONFIRMATION_BIAS,
    ECHO_CHAMBER,
    COGNITIVE_WARFARE,
    PSYOPS,
    POLARIZATION,
    DISTRUST,
    ECONOMIC_FEAR,
    TWO_FACTOR_SECURITY,
    SOURCE_VERIFICATION
}

data class LearningLesson(
    val id: String,
    val title: String,
    val category: String,
    val realExample: String,
    val shortExplanation: String,
    val howToAvoid: String,
    val iconType: LessonIconType
)

enum class QuizQuestionType {
    REAL_OR_FAKE,
    IDENTIFY_TECHNIQUE
}

data class QuizOption(
    val id: String,
    val label: String
)

data class QuizQuestion(
    val id: String,
    val type: QuizQuestionType,
    val scenarioType: String,
    val prompt: String,
    val sampleContent: String,
    val highlightCodeOrUrl: String? = null,
    val options: List<QuizOption>,
    val correctOptionId: String,
    val explanation: String
)

data class FamilyChecklistQuestion(
    val id: String,
    val question: String,
    val helperTip: String
)

data class ParentGuideTopic(
    val id: String,
    val title: String,
    val tag: String,
    val summary: String,
    val actionableTips: List<String>
)

data class EmergencyStep(
    val number: Int,
    val title: String,
    val detail: String
)
