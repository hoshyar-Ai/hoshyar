package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ContentAnalyzerEngine
import com.example.data.EducationalContent
import com.example.data.NetworkMonitor
import com.example.data.ProgressRepository
import com.example.data.SettingsRepository
import com.example.data.UserProgressSnapshot
import com.example.model.AnalysisResult
import com.example.model.AppTab
import com.example.model.QuizQuestion
import com.example.model.SampleTestCase
import com.example.model.VisualChecklistItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SmartShieldUiState(
    val showSplash: Boolean = true,
    val selectedTab: AppTab = AppTab.ANALYZER,
    val showSettingsDialog: Boolean = false,
    val inputText: String = "",
    val inputUrl: String = "",
    val selectedImageUri: Uri? = null,
    val isAnalyzing: Boolean = false,
    val analysisResult: AnalysisResult? = null,
    val visualChecklist: List<VisualChecklistItem> = defaultChecklist(),
    val activeSampleId: String? = null,
    val settingsFeedback: String? = null,
    // Tab 2: Learning state
    val showBookmarkedLessonsOnly: Boolean = false,
    val expandedLessonIds: Set<String> = setOf("lesson_phishing_sana"),
    // Tab 3: Dynamic Non-Repeating Challenge state
    val activeChallengeRound: List<QuizQuestion> = emptyList(),
    val quizCurrentIndex: Int = 0,
    val quizCurrentScore: Int = 0,
    val quizCorrectCount: Int = 0,
    val quizSelectedOptionId: String? = null,
    val quizIsFinished: Boolean = false,
    val roundNumber: Int = 0,
    // Tab 4: Family Guide state
    val expandedParentTopicIds: Set<String> = setOf("pg_teammate")
)

private fun defaultChecklist(): List<VisualChecklistItem> = listOf(
    VisualChecklistItem(
        id = "lighting",
        title = "بررسی نور و سایه",
        description = "آیا جهت سایه‌ها، بازتاب نور روی صورت و لبه‌های سوژه با پس‌زمینه هماهنگ است؟"
    ),
    VisualChecklistItem(
        id = "details",
        title = "بررسی جزئیات دست و صورت",
        description = "تعداد انگشتان، بافت پوست، دندان‌ها و نوشته‌های پس‌زمینه را برای تشخیص تصویر هوش مصنوعی چک کنید."
    ),
    VisualChecklistItem(
        id = "reverse_search",
        title = "جستجوی معکوس تصویر",
        description = "عکس را با ابزارهایی مثل Google Lens جستجو کنید تا ببینید متعلق به یک رویداد قدیمی یا کشور دیگر نباشد."
    )
)

class SmartShieldViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SettingsRepository(application)
    private val progressRepository = ProgressRepository(application)
    private val networkMonitor = NetworkMonitor(application)
    private val analyzerEngine = ContentAnalyzerEngine(application, networkMonitor)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isCurrentlyOnline())

    val savedApiKey: StateFlow<String> = settingsRepository.openAiApiKeyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userProgress: StateFlow<UserProgressSnapshot> = progressRepository.progressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgressSnapshot())

    private val _uiState = MutableStateFlow(SmartShieldUiState())
    val uiState: StateFlow<SmartShieldUiState> = _uiState.asStateFlow()

    val sampleCases: List<SampleTestCase> = listOf(
        SampleTestCase(
            id = "sana_phishing",
            title = "پیامک جعلی ثنا",
            badge = "خطر فیشینگ",
            text = "ابلاغیه فوری قوه قضائیه: پرونده شکایت جدیدی در سامانه ثنا برای شما ثبت شده است. جهت جلوگیری از مسدودی حساب بانکی همین الان برای مشاهده ابلاغیه کلیک کنید و احراز هویت نمایید.",
            url = "http://adliran-sana-verify.xyz/eblagh?id=8841"
        ),
        SampleTestCase(
            id = "sensational_rumor",
            title = "خبر شایعه هیجانی",
            badge = "شایعه فوری",
            text = "هشدار جدی و فوری!!! تا حذف نشده همین الان برای همه گروه‌های فامیلی نشر دهید! بر اساس یک فایل فاش شده قطعاً از امشب کل شبکه بانکی متوقف می‌شود و باید ۱۰۰ درصد پول خود را خارج کنید!!!",
            url = "https://bit.ly/urgent-news-forward"
        ),
        SampleTestCase(
            id = "official_news",
            title = "خبر معتبر رسمی",
            badge = "معتبر و امن",
            text = "اطلاعیه رسمی روابط عمومی وزارت ارتباطات: بر اساس گزارش منتشرشده، سامانه خدمات دولت هوشمند برای تسهیل دسترسی شهروندان به استعلام‌های اداری بدون نیاز به مراجعه حضوری به‌روزرسانی شد.",
            url = "https://ict.gov.ir/fa/news"
        )
    )

    fun enterAppFromSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: AppTab) {
        val previousTab = _uiState.value.selectedTab
        _uiState.update { it.copy(selectedTab = tab) }
        // Draw a fresh non-repeating 5-question round every time user enters the Quiz tab
        if (tab == AppTab.QUIZ && previousTab != AppTab.QUIZ) {
            startNewChallengeRound()
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsDialog = true, settingsFeedback = null) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsDialog = false, settingsFeedback = null) }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            settingsRepository.saveOpenAiApiKey(key)
            _uiState.update {
                it.copy(
                    settingsFeedback = if (key.isBlank()) {
                        "کلید پاک شد؛ تحلیل آفلاین فعال است."
                    } else {
                        "کلید API با موفقیت ذخیره شد."
                    }
                )
            }
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            settingsRepository.clearOpenAiApiKey()
            _uiState.update {
                it.copy(settingsFeedback = "کلید پاک شد؛ تحلیل آفلاین فعال است.")
            }
        }
    }

    // Tab 1: Analyzer
    fun updateInputText(value: String) {
        _uiState.update { it.copy(inputText = value, activeSampleId = null) }
    }

    fun updateInputUrl(value: String) {
        _uiState.update { it.copy(inputUrl = value, activeSampleId = null) }
    }

    fun selectImage(uri: Uri?) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                visualChecklist = defaultChecklist()
            )
        }
    }

    fun clearInputs() {
        _uiState.update {
            it.copy(
                inputText = "",
                inputUrl = "",
                selectedImageUri = null,
                analysisResult = null,
                activeSampleId = null,
                visualChecklist = defaultChecklist()
            )
        }
    }

    fun applySampleCase(sample: SampleTestCase) {
        _uiState.update {
            it.copy(
                inputText = sample.text,
                inputUrl = sample.url,
                activeSampleId = sample.id,
                analysisResult = null
            )
        }
        analyzeCurrentContent()
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            state.copy(
                visualChecklist = state.visualChecklist.map { item ->
                    if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
                }
            )
        }
    }

    fun analyzeCurrentContent() {
        val current = _uiState.value
        if (current.inputText.isBlank() && current.inputUrl.isBlank() && current.selectedImageUri == null) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            delay(280)
            val currentKey = settingsRepository.openAiApiKeyFlow.first()
            val result = analyzerEngine.analyze(
                text = current.inputText,
                url = current.inputUrl,
                imageUri = current.selectedImageUri,
                apiKey = currentKey
            )
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    analysisResult = result
                )
            }
        }
    }

    // Tab 2: Simple Learning
    fun toggleBookmarkedLessonsFilter(bookmarkedOnly: Boolean) {
        _uiState.update { it.copy(showBookmarkedLessonsOnly = bookmarkedOnly) }
    }

    fun toggleLessonExpanded(lessonId: String) {
        _uiState.update { state ->
            val updated = state.expandedLessonIds.toMutableSet()
            if (!updated.add(lessonId)) updated.remove(lessonId)
            state.copy(expandedLessonIds = updated)
        }
    }

    fun toggleLessonRead(lessonId: String) {
        viewModelScope.launch {
            progressRepository.toggleLessonRead(lessonId)
        }
    }

    fun toggleLessonBookmark(lessonId: String) {
        viewModelScope.launch {
            progressRepository.toggleLessonBookmark(lessonId)
        }
    }

    // Tab 3: Dynamic Non-Repeating Challenge
    fun startNewChallengeRound() {
        viewModelScope.launch {
            val freshRound = progressRepository.drawNextNonRepeatingRound(
                bank = EducationalContent.quizQuestionBank,
                roundSize = 5
            )
            _uiState.update {
                it.copy(
                    activeChallengeRound = freshRound,
                    quizCurrentIndex = 0,
                    quizCurrentScore = 0,
                    quizCorrectCount = 0,
                    quizSelectedOptionId = null,
                    quizIsFinished = false,
                    roundNumber = it.roundNumber + 1
                )
            }
        }
    }

    fun submitQuizOption(optionId: String) {
        val state = _uiState.value
        if (state.quizSelectedOptionId != null || state.quizIsFinished) return

        val round = state.activeChallengeRound
        val currentQuestion = round.getOrNull(state.quizCurrentIndex) ?: return
        val isCorrect = currentQuestion.correctOptionId == optionId
        val pointsEarned = if (isCorrect) 20 else 0
        val updatedScore = state.quizCurrentScore + pointsEarned
        val updatedCorrectCount = state.quizCorrectCount + if (isCorrect) 1 else 0
        val isLastQuestion = state.quizCurrentIndex == round.lastIndex

        _uiState.update {
            it.copy(
                quizSelectedOptionId = optionId,
                quizCurrentScore = updatedScore,
                quizCorrectCount = updatedCorrectCount
            )
        }

        viewModelScope.launch {
            progressRepository.recordQuizAnswer(
                pointsEarned = pointsEarned,
                roundScore = updatedScore,
                completed = isLastQuestion
            )
        }
    }

    fun advanceQuizQuestion() {
        val state = _uiState.value
        val round = state.activeChallengeRound
        if (state.quizCurrentIndex < round.lastIndex) {
            _uiState.update {
                it.copy(
                    quizCurrentIndex = it.quizCurrentIndex + 1,
                    quizSelectedOptionId = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    quizIsFinished = true,
                    quizSelectedOptionId = null
                )
            }
        }
    }

    // Tab 4: Family Guide
    fun toggleFamilyChecklistQuestion(questionId: String) {
        viewModelScope.launch {
            progressRepository.toggleFamilyChecklistItem(questionId)
        }
    }

    fun clearFamilyChecklist() {
        viewModelScope.launch {
            progressRepository.clearFamilyChecklist()
        }
    }

    fun toggleParentTopicExpanded(topicId: String) {
        _uiState.update { state ->
            val updated = state.expandedParentTopicIds.toMutableSet()
            if (!updated.add(topicId)) updated.remove(topicId)
            state.copy(expandedParentTopicIds = updated)
        }
    }
}
