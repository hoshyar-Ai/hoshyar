package com.example

import com.example.data.EducationalContent
import com.example.data.OfflineHeuristicAnalyzer
import com.example.data.selectNonRepeatingQuestions
import com.example.model.QuizQuestionType
import com.example.model.RiskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `offline heuristic flags unverified military crisis claim as high risk and never safe`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "آمریکا امشب به ایران حمله میکند",
            url = "",
            hasImage = false
        )
        assertNotEquals(RiskStatus.SAFE, result.status)
        assertEquals(RiskStatus.DANGER, result.status)
        assertTrue(result.riskScore >= 75)
        assertTrue(result.verdictLabel.contains("فاقد منبع"))
        assertTrue(result.expertSummary.isNotBlank())
        assertTrue(result.detectedTechniques.contains("عدم ذکر منبع قابل‌راستی‌آزمایی"))
        assertTrue(result.reasons.size in 3..4)
        assertTrue(result.reasons.any { it.contains("امشب") || it.contains("حمله") })
    }

    @Test
    fun `offline heuristic never marks bare unverified assertion as safe`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "قیمت دلار فردا سه برابر می‌شود و مدارس کل کشور تا آخر ماه تعطیل است",
            url = "",
            hasImage = false
        )
        assertNotEquals(RiskStatus.SAFE, result.status)
        assertTrue(result.riskScore >= 40)
        assertTrue(result.expertSummary.isNotBlank())
        assertTrue(result.detectedTechniques.contains("موج‌سواری نگرانی اقتصادی/معیشتی"))
        assertTrue(result.detectedTechniques.contains("عدم ذکر منبع قابل‌راستی‌آزمایی"))
        assertTrue(result.reasons.size in 3..4)
        assertTrue(result.reasons.any { it.contains("دلار") || it.contains("سه برابر") })
    }

    @Test
    fun `offline heuristic flags fake sana phishing sms as danger`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "ابلاغیه فوری قوه قضائیه در سامانه ثنا برای جلوگیری از مسدودی حساب کلیک کنید",
            url = "http://adliran-sana-verify.xyz/view",
            hasImage = false
        )
        assertEquals(RiskStatus.DANGER, result.status)
        assertTrue(result.riskScore >= 65)
        assertTrue(result.expertSummary.isNotBlank())
        assertTrue(result.detectedTechniques.contains("مهندسی اجتماعی و فریب/فیشینگ"))
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `offline heuristic flags sensational rumor as suspicious or danger`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "هشدار جدی!!! تا حذف نشده همین الان نشر دهید!!!",
            url = "https://bit.ly/rumor",
            hasImage = false
        )
        assertTrue(result.status == RiskStatus.SUSPICIOUS || result.status == RiskStatus.DANGER)
        assertTrue(result.riskScore >= 32)
        assertTrue(result.detectedTechniques.contains("فوریت کاذب و فشار برای بازنشر"))
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `offline heuristic evaluates official sourced calm statement as safe`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "اطلاعیه رسمی روابط عمومی وزارت ارتباطات درباره به‌روزرسانی خدمات دولت هوشمند.",
            url = "https://ict.gov.ir/fa/news",
            hasImage = false
        )
        assertEquals(RiskStatus.SAFE, result.status)
        assertTrue(result.riskScore < 32)
        assertTrue(result.expertSummary.isNotBlank())
        assertTrue(result.detectedTechniques.contains("ارجاع شفاف و لحن متعادل"))
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `offline heuristic enables image checklist when image attached`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "",
            url = "",
            hasImage = true
        )
        assertTrue(result.hasImageChecklist)
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `micro learning has 12 three-part cards and 16 mixed challenge questions`() {
        assertEquals(12, EducationalContent.lessons.size)
        EducationalContent.lessons.forEach { lesson ->
            assertTrue(lesson.realExample.isNotBlank())
            assertTrue(lesson.shortExplanation.isNotBlank())
            assertTrue(lesson.howToAvoid.isNotBlank())
        }

        val bank = EducationalContent.quizQuestionBank
        assertTrue(bank.size >= 16)
        assertTrue(bank.any { it.type == QuizQuestionType.REAL_OR_FAKE })
        assertTrue(bank.any { it.type == QuizQuestionType.IDENTIFY_TECHNIQUE })
        assertEquals(3, EducationalContent.allBadges.size)
        assertEquals(5, EducationalContent.familyChecklistQuestions.size)
        assertEquals(4, EducationalContent.parentGuideTopics.size)
        assertEquals(4, EducationalContent.emergencySteps.size)
        assertTrue(EducationalContent.emergencySteps.any { it.detail.contains("۰۹۶۳۸۰") })
    }

    @Test
    fun `non repeating round selector serves 15 unique questions across 3 consecutive rounds`() {
        val bank = EducationalContent.quizQuestionBank
        val round1 = selectNonRepeatingQuestions(bank, seenIds = emptySet(), roundSize = 5)
        assertEquals(5, round1.questions.size)
        assertEquals(5, round1.updatedSeenIds.size)

        val round2 = selectNonRepeatingQuestions(bank, seenIds = round1.updatedSeenIds, roundSize = 5)
        assertEquals(5, round2.questions.size)
        assertEquals(10, round2.updatedSeenIds.size)

        val round3 = selectNonRepeatingQuestions(bank, seenIds = round2.updatedSeenIds, roundSize = 5)
        assertEquals(5, round3.questions.size)
        assertEquals(15, round3.updatedSeenIds.size)

        val first15Ids = (round1.questions + round2.questions + round3.questions).map { it.id }.toSet()
        assertEquals(15, first15Ids.size)

        val round4 = selectNonRepeatingQuestions(bank, seenIds = round3.updatedSeenIds, roundSize = 5)
        assertEquals(5, round4.questions.size)
        assertEquals(5, round4.questions.map { it.id }.toSet().size)
        assertTrue(round4.questions.any { it.id !in first15Ids })
    }

    @Test
    fun `offline heuristic flags polarization, distrust, and panic triggers clearly`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "توطئه دشمنان برای قحطی و جیره‌بندی و سقوط بورس! همه دروغ می‌گویند، همین الان بفرستید!",
            url = "",
            hasImage = false
        )
        assertEquals(RiskStatus.DANGER, result.status)
        assertTrue(result.riskScore >= 65)
        assertTrue(result.detectedTechniques.contains("دوقطبی‌سازی و روایت سیاه‌وسفید"))
        assertTrue(result.detectedTechniques.contains("تضعیف مرجعیت و بی‌اعتمادسازی مطلق"))
        assertTrue(result.detectedTechniques.contains("موج‌سواری نگرانی اقتصادی/معیشتی"))
        assertTrue(result.detectedTechniques.contains("فوریت کاذب و فشار برای بازنشر"))
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `offline heuristic detects binary framing in black and white text`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "یا با ما یا علیه ما هستید؛ هیچ حد وسطی وجود ندارد و راه سومی نیست!",
            url = "",
            hasImage = false
        )
        assertNotEquals(RiskStatus.SAFE, result.status)
        assertTrue(result.detectedTechniques.contains("دوقطبی‌سازی و روایت سیاه‌وسفید"))
        assertTrue(result.reasons.size in 3..4)
    }

    @Test
    fun `credibility dampener reduces false positive on calm dated official economic report`() {
        val result = OfflineHeuristicAnalyzer.analyze(
            text = "گزارش رسمی بانک مرکزی مورخ ۱۵ آبان ۱۴۰۴ درباره ثبات شاخص‌های ارزی و عملکرد نظام بانکی منتشر شد.",
            url = "https://cbi.ir/news/1404",
            hasImage = false
        )
        assertEquals(RiskStatus.SAFE, result.status)
        assertTrue(result.riskScore < 32)
        assertTrue(result.detectedTechniques.contains("ارجاع شفاف و لحن متعادل"))
    }

    @Test
    fun `strict verification guard prevents marking unverified crisis claim as safe`() {
        val localBaseline = OfflineHeuristicAnalyzer.analyze(
            text = "آمریکا امشب به ایران حمله میکند",
            url = "",
            hasImage = false
        )
        val mistakenSafeAiResult = localBaseline.copy(
            riskScore = 10,
            status = RiskStatus.SAFE,
            verdictLabel = "تایید شده",
            expertSummary = "مشکلی ندارد",
            reasons = listOf("به نظر مشکلی ندارد")
        )
        val guarded = OfflineHeuristicAnalyzer.applyStrictVerificationGuard(
            aiResult = mistakenSafeAiResult,
            localBaseline = localBaseline
        )
        assertNotEquals(RiskStatus.SAFE, guarded.status)
        assertEquals(RiskStatus.DANGER, guarded.status)
        assertTrue(guarded.riskScore >= 75)
        assertTrue(guarded.reasons.size in 3..4)
    }
}
