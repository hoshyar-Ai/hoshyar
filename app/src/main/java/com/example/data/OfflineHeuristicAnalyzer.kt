package com.example.data

import com.example.model.AnalysisResult
import com.example.model.AnalysisSource
import com.example.model.RiskStatus
import java.net.URI

private data class DimensionEvaluation(
    val scoreDelta: Int,
    val tags: List<String> = emptyList(),
    val reasons: List<String> = emptyList()
)

object OfflineHeuristicAnalyzer {

    private val suspiciousTlds = listOf(
        ".xyz", ".top", ".tk", ".cc", ".pw", ".click", ".ml", ".ga", ".cf",
        ".vip", ".loan", ".work", ".club", ".icu", ".buzz"
    )

    private val urlShorteners = listOf(
        "bit.ly", "tinyurl.com", "yun.ir", "b2n.ir", "cutt.ly", "t.co", "goo.gl", "is.gd", "rb.gy"
    )

    private val officialIranDomains = listOf(
        "adliran.ir", "gov.ir", "ac.ir", "irna.ir", "iribnews.ir", "isna.ir",
        "tasnimnews.com", "mehrnews.com", "farsnews.ir", "ict.gov.ir", "cbi.ir",
        "bmi.ir", "post.ir", "shaparak.ir", "medu.ir", "irimo.ir"
    )

    private val impersonatedBrands = listOf(
        "adliran", "sana", "shaparak", "eblagh", "yarane", "mellat",
        "melli", "saderat", "irancell", "mci", "post"
    )

    private val sourceMarkers = listOf(
        "منبع", "خبرگزاری", "سخنگو", "رسمی", "بیانیه", "اطلاعیه",
        "ایرنا", "ایسنا", "فارس", "تسنیم", "صداوسیما", "مهر",
        "روابط عمومی", "بر اساس گزارش", "اعلام کرد"
    )

    private val highStakesCrisisKeywords = listOf(
        "حمله میکند", "حمله می کند", "حمله میکنه", "حمله میشه", "حمله میشود", "حمله نظامی",
        "جنگ میشه", "جنگ میشود", "شروع جنگ", "بمباران", "موشک", "شلیک",
        "کودتا", "قطع سراسری", "سقوط", "انفجار", "حالت فوق العاده",
        "محرمانه", "لو رفت", "فاش شد", "ورشکست", "تعطیلی سراسری"
    )

    private val timeUrgencyMarkers = listOf("امشب", "فردا", "ساعات آینده", "تا ساعاتی دیگر", "همین امشب")
    private val crisisEntityMarkers = listOf("آمریکا", "امریکا", "اسرائیل", "اسراییل", "ایران", "تهران", "بانک مرکزی", "اینترنت کل کشور", "پمپ بنزین")

    fun analyze(
        text: String,
        url: String,
        hasImage: Boolean
    ): AnalysisResult {
        val combinedText = "$text\n$url".trim()
        val normalizedAll = normalizePersian(combinedText)
        val normalizedTextOnly = normalizePersian(text)

        val extractedUrls = extractUrls(combinedText)
        val allUrls = buildSet {
            if (url.isNotBlank()) add(url.trim())
            addAll(extractedUrls)
        }

        // Dimension 1: URL & Phishing / Social Engineering
        val phishingEval = evaluatePhishingAndUrls(normalizedAll, allUrls)

        // Dimension 2: Source & Verifiability (including high-stakes crisis check)
        val sourceEval = evaluateSourceAndVerifiability(
            normalizedAll = normalizedAll,
            normalizedTextOnly = normalizedTextOnly,
            hasVerifiedDomain = phishingEval.hasVerifiedOfficialDomain,
            hasSuspiciousUrl = phishingEval.hasSuspiciousUrl,
            hasPhishingHits = phishingEval.phishingHitCount > 0
        )

        // Dimension 3: Emotional Manipulation & False Urgency
        val urgencyEval = evaluateEmotionalUrgency(normalizedAll, combinedText)

        // Dimension 4: Cognitive Warfare, Polarization, Distrust & Economic/Social Anxiety
        val cognitiveEval = evaluateCognitiveWarfare(normalizedAll)

        // Dimension 5: Credible / Neutral Tone Check
        val credibilityEval = evaluateCredibleNeutralTone(
            normalizedAll = normalizedAll,
            hasSourceAttribution = sourceEval.hasSourceAttribution,
            hasVerifiedDomain = phishingEval.hasVerifiedOfficialDomain,
            isHighStakesClaim = sourceEval.isHighStakesClaim,
            hasRiskySignals = phishingEval.phishingHitCount > 0 ||
                phishingEval.hasSuspiciousUrl ||
                urgencyEval.scoreDelta > 0 ||
                cognitiveEval.scoreDelta > 0
        )

        // Combine multi-factor scores
        var totalScore = 14 +
            phishingEval.evaluation.scoreDelta +
            sourceEval.evaluation.scoreDelta +
            urgencyEval.scoreDelta +
            cognitiveEval.scoreDelta +
            credibilityEval.scoreDelta

        if (sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution) {
            totalScore = maxOf(totalScore, 84)
        } else if (sourceEval.isBareUnverifiedAssertion) {
            totalScore = maxOf(totalScore, 48)
        }

        val combinedTags = linkedSetOf<String>().apply {
            addAll(phishingEval.evaluation.tags)
            addAll(sourceEval.evaluation.tags)
            addAll(cognitiveEval.tags)
            addAll(urgencyEval.tags)
            addAll(credibilityEval.tags)
        }

        val combinedReasons = linkedSetOf<String>().apply {
            addAll(phishingEval.evaluation.reasons)
            addAll(sourceEval.evaluation.reasons)
            addAll(urgencyEval.reasons)
            addAll(cognitiveEval.reasons)
            addAll(credibilityEval.reasons)
        }

        if (hasImage) {
            if (combinedText.isBlank()) {
                totalScore = maxOf(totalScore, 46)
                combinedTags.add("نیازمند راستی‌آزمایی بصری")
                combinedReasons.add("تصویر پیوست‌شده بدون متن توضیحی یا ذکر منبع است؛ باید با چک‌لیست ۴ مرحله‌ای بررسی شود تا عکس قدیمی یا دستکاری‌شده با هوش مصنوعی نباشد.")
            } else {
                combinedReasons.add("در کنار بررسی متنی، تصویر پیوست‌شده نیز باید از نظر نور، جزئیات ریز، بافت مصنوعی و منبع اصلی ارزیابی شود.")
            }
        }

        val finalScore = totalScore.coerceIn(5, 96)
        val status = when {
            finalScore >= 65 -> RiskStatus.DANGER
            finalScore >= 32 -> RiskStatus.SUSPICIOUS
            else -> RiskStatus.SAFE
        }

        // Ensure 3 to 5 analytical reasons
        val finalReasons = ensureAnalyticalReasons(combinedReasons, status, sourceEval.hasSourceAttribution)

        val verdictLabel = when {
            phishingEval.phishingHitCount > 0 || phishingEval.hasSuspiciousUrl ->
                "الگوی پرریسک فیشینگ/فریب"
            sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution ->
                "تاییدنشده و فاقد منبع معتبر"
            status == RiskStatus.DANGER ->
                "احتمال بالای شایعه یا عملیات روانی"
            status == RiskStatus.SUSPICIOUS ->
                "فاقد منبع و نیازمند راستی‌آزمایی"
            else ->
                "دارای شاخص‌های معتبر و قابل‌بررسی"
        }

        val recommendation = buildTailoredRecommendation(
            status = status,
            isPhishing = phishingEval.phishingHitCount > 0 || phishingEval.hasSuspiciousUrl,
            isHighStakesUnverified = sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution,
            hasCognitiveOps = cognitiveEval.scoreDelta > 0,
            hasImage = hasImage
        )

        return AnalysisResult(
            riskScore = finalScore,
            status = status,
            verdictLabel = verdictLabel,
            detectedTechniques = combinedTags.take(6),
            reasons = finalReasons,
            recommendation = recommendation,
            source = AnalysisSource.OFFLINE_HEURISTIC,
            hasImageChecklist = hasImage
        )
    }

    fun applyStrictVerificationGuard(
        aiResult: AnalysisResult,
        localBaseline: AnalysisResult
    ): AnalysisResult {
        if (localBaseline.status == RiskStatus.SAFE) {
            return aiResult.copy(
                detectedTechniques = (aiResult.detectedTechniques + localBaseline.detectedTechniques).distinct().take(5)
            )
        }

        val safeWasMistakenlyReturned = aiResult.status == RiskStatus.SAFE || aiResult.riskScore < 35
        if (!safeWasMistakenlyReturned) {
            return aiResult.copy(
                detectedTechniques = (aiResult.detectedTechniques + localBaseline.detectedTechniques).distinct().take(5)
            )
        }

        val guardedScore = maxOf(aiResult.riskScore, localBaseline.riskScore)
        val guardedStatus = if (guardedScore >= 65) RiskStatus.DANGER else RiskStatus.SUSPICIOUS
        val mergedReasons = (localBaseline.reasons + aiResult.reasons).distinct().take(5)
        val mergedTags = (localBaseline.detectedTechniques + aiResult.detectedTechniques).distinct().take(5)

        return aiResult.copy(
            riskScore = guardedScore,
            status = guardedStatus,
            verdictLabel = localBaseline.verdictLabel,
            detectedTechniques = mergedTags,
            reasons = mergedReasons,
            recommendation = localBaseline.recommendation
        )
    }

    private data class PhishingScanResult(
        val evaluation: DimensionEvaluation,
        val phishingHitCount: Int,
        val hasSuspiciousUrl: Boolean,
        val hasVerifiedOfficialDomain: Boolean
    )

    private fun evaluatePhishingAndUrls(
        normalizedAll: String,
        allUrls: Set<String>
    ): PhishingScanResult {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var hasSuspiciousUrl = false
        var hasVerifiedOfficialDomain = false

        for (rawUrl in allUrls) {
            val lowerUrl = rawUrl.lowercase()
            val candidateUri = if (lowerUrl.startsWith("http://") || lowerUrl.startsWith("https://")) {
                lowerUrl
            } else {
                "https://$lowerUrl"
            }
            val host = runCatching { URI(candidateUri).host?.lowercase().orEmpty() }
                .getOrDefault("")
                .removePrefix("www.")

            if (host.isNotBlank()) {
                if (Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(host)) {
                    hasSuspiciousUrl = true
                    delta += 40
                    tags.add("احتمال فیشینگ")
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("به‌جای دامنه معتبر از نشانی IP عددی ($host) استفاده شده که نشانه رایج درگاه‌های جعلی و بدافزار است.")
                }

                if (suspiciousTlds.any { host.endsWith(it) }) {
                    hasSuspiciousUrl = true
                    delta += 38
                    tags.add("احتمال فیشینگ")
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("دامنه «$host» دارای پسوند پرریسک و غیررسمی است و با نهادهای دولتی یا بانکی ایران هم‌خوانی ندارد.")
                }

                if (urlShorteners.any { host == it || host.endsWith(".$it") }) {
                    hasSuspiciousUrl = true
                    delta += 24
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("از کوتاه‌کننده لینک ($host) استفاده شده که آدرس واقعی مقصد را پنهان می‌کند و مانع تشخیص اولیه کاربر می‌شود.")
                }

                if (lowerUrl.startsWith("http://")) {
                    hasSuspiciousUrl = true
                    delta += 14
                    reasons.add("پیوند موجود از پروتکل ناامن HTTP بدون رمزنگاری HTTPS استفاده می‌کند.")
                }

                val isStrictlyOfficial = officialIranDomains.any { official ->
                    host == official || host.endsWith(".$official")
                }

                if (isStrictlyOfficial && !hasSuspiciousUrl) {
                    hasVerifiedOfficialDomain = true
                    reasons.add("دامنه پیوست‌شده ($host) جزو دامنه‌های رسمی و شناخته‌شده نهادی یا رسانه‌ای است.")
                } else {
                    val impersonatesBrand = impersonatedBrands.any { brand -> host.contains(brand) }
                    val fakeSubdomain = host.contains(".ir.") || host.contains(".gov.")
                    if (impersonatesBrand || fakeSubdomain) {
                        hasSuspiciousUrl = true
                        delta += 36
                        tags.add("جعل هویت و نام دامنه")
                        tags.add("احتمال فیشینگ")
                        reasons.add("نام دامنه «$host» با شبیه‌سازی نام سامانه‌های رسمی (مانند ثنا یا عدل‌ایران) قصد فریب مخاطب را دارد.")
                    }
                }
            }
        }

        val lureChecks = listOf(
            listOf("ثنا", "ابلاغیه", "قوه قضائیه") to "ادعای ارسال ابلاغیه یا پرونده «ثنا» در پیام غیررسمی یکی از متداول‌ترین سناریوهای فیشینگ قضایی است.",
            listOf("یارانه", "سبد کالا", "سهام عدالت") to "استفاده از کلیدواژه‌های معیشتی مانند «یارانه» یا «سهام عدالت» ترفند رایج برای هدایت به درگاه پرداخت جعلی است.",
            listOf("مسدودی حساب", "مسدود", "قطع سیم") to "تهدید به «مسدودی حساب» یا قطع خدمات، برای ایجاد اضطراب و وادار کردن کاربر به کلیک بدون فکر طراحی شده است.",
            listOf("رمز پویا", "شماره کارت", "کد تایید", "احراز هویت", "پرداخت کارمزد") to "درخواست اطلاعات حساس بانکی، کد تایید پیامکی یا پرداخت کارمزد از طریق لینک ناشناس نشانه قطعی سرقت اطلاعات است.",
            listOf("بسته پستی", "برنده", "جایزه") to "وعده «جایزه» یا پیامک «بسته پستی» در غیاب پیگیری رسمی، معمولاً برای نصب بدافزار یا سرقت حساب به کار می‌رود."
        )

        var lureHits = 0
        for ((terms, explanation) in lureChecks) {
            if (terms.any { normalizedAll.contains(normalizePersian(it)) }) {
                lureHits++
                reasons.add(explanation)
            }
        }
        if (lureHits > 0) {
            delta += (lureHits * 22).coerceAtMost(56)
            tags.add("احتمال فیشینگ")
            tags.add("مهندسی اجتماعی")
        }

        return PhishingScanResult(
            evaluation = DimensionEvaluation(delta, tags, reasons),
            phishingHitCount = lureHits,
            hasSuspiciousUrl = hasSuspiciousUrl,
            hasVerifiedOfficialDomain = hasVerifiedOfficialDomain
        )
    }

    private data class SourceScanResult(
        val evaluation: DimensionEvaluation,
        val hasSourceAttribution: Boolean,
        val isHighStakesClaim: Boolean,
        val isBareUnverifiedAssertion: Boolean
    )

    private fun evaluateSourceAndVerifiability(
        normalizedAll: String,
        normalizedTextOnly: String,
        hasVerifiedDomain: Boolean,
        hasSuspiciousUrl: Boolean,
        hasPhishingHits: Boolean
    ): SourceScanResult {
        val matchedSources = sourceMarkers.filter { normalizedAll.contains(normalizePersian(it)) }
        val hasSourceAttribution = matchedSources.isNotEmpty() || hasVerifiedDomain

        val crisisHits = highStakesCrisisKeywords.count { normalizedAll.contains(normalizePersian(it)) }
        val timeHits = timeUrgencyMarkers.count { normalizedAll.contains(normalizePersian(it)) }
        val entityHits = crisisEntityMarkers.count { normalizedAll.contains(normalizePersian(it)) }
        val isHighStakesClaim = crisisHits > 0 || (timeHits > 0 && entityHits > 0)

        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()

        if (isHighStakesClaim) {
            if (!hasSourceAttribution) {
                delta += 58
                tags.add("عدم ذکر منبع معتبر")
                tags.add("ادعای بحرانی بدون سند")
                reasons.add("ادعای مهم و پربازتاب (نظامی، امنیتی یا بحران عمومی) بدون ارائه هیچ سند، لینک رسمی یا نقل‌قول از رسانه معتبر مطرح شده است.")
                if (timeHits > 0) {
                    reasons.add("ترکیب قیدهای زمانی قطعی (مانند «امشب» یا «فردا») با ادعای بحرانی بدون منبع، الگوی شناخته‌شده شایعه‌سازی و ایجاد التهاب است.")
                }
            } else if (!hasVerifiedDomain) {
                delta += 28
                tags.add("نیازمند راستی‌آزمایی مرجع")
                reasons.add("موضوع دارای حساسیت بالای خبری است؛ اگرچه نام منبعی در متن آمده، اما پیوند مستقیم و رسمی برای تطبیق وجود ندارد.")
            }
        }

        val isBareUnverifiedAssertion = normalizedTextOnly.length >= 12 &&
            !hasSourceAttribution &&
            !hasVerifiedDomain &&
            !hasSuspiciousUrl &&
            !hasPhishingHits &&
            !isHighStakesClaim

        if (isBareUnverifiedAssertion) {
            delta += 34
            tags.add("عدم ذکر منبع معتبر")
            reasons.add("متن به‌صورت یک ادعای کلی و بدون ذکر نام رسانه، تاریخ یا مرجع قابل پیگیری بیان شده و به‌تنهایی قابل تأیید نیست.")
        }

        return SourceScanResult(
            evaluation = DimensionEvaluation(delta, tags, reasons),
            hasSourceAttribution = hasSourceAttribution,
            isHighStakesClaim = isHighStakesClaim,
            isBareUnverifiedAssertion = isBareUnverifiedAssertion
        )
    }

    private fun evaluateEmotionalUrgency(
        normalizedAll: String,
        rawText: String
    ): DimensionEvaluation {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()

        val sharePressureTerms = listOf("همین الان بفرستید", "نشر دهید", "تا حذف نشده", "تا پاک نشده", "پاک میشه", "پاک میشود", "به همه بفرستید")
        val matchedShare = sharePressureTerms.filter { normalizedAll.contains(normalizePersian(it)) }
        if (matchedShare.isNotEmpty()) {
            delta += 24
            tags.add("فوریت کاذب و تحریک هیجانی")
            reasons.add("درخواست فشارآمیز برای ارسال سریع (مانند «${matchedShare.first()}») ترفند روانی برای گرفتن فرصت تفکر و راستی‌آزمایی از مخاطب است.")
        }

        val alarmTerms = listOf("فوری", "هشدار جدی", "هشدار فوری", "فاش شد", "محرمانه", "۱۰۰ درصد", "قطعا", "تضمینی")
        val matchedAlarm = alarmTerms.filter { normalizedAll.contains(normalizePersian(it)) }
        if (matchedAlarm.isNotEmpty()) {
            delta += (matchedAlarm.size * 10).coerceAtMost(24)
            tags.add("فوریت کاذب و تحریک هیجانی")
            reasons.add("واژگان هیجانی و قطعیت‌نما (مانند «${matchedAlarm.take(2).joinToString("» و «")}») برای برانگیختن ترس یا هیجان کاذب به کار رفته‌اند.")
        }

        val exclamationCount = rawText.count { it == '!' || it == '！' }
        val questionCluster = rawText.contains("؟؟") || rawText.contains("??")
        if (exclamationCount >= 3 || questionCluster) {
            delta += 14
            tags.add("لحن هیجانی و غیرحرفه‌ای")
            reasons.add("تکرار چندباره علامت تعجب یا سؤال نشانه نگارش هیجانی و فاصله گرفتن از سبک اطلاع‌رسانی حرفه‌ای است.")
        }

        return DimensionEvaluation(delta, tags, reasons)
    }

    private fun evaluateCognitiveWarfare(normalizedAll: String): DimensionEvaluation {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        val compactAll = normalizedAll.replace(" ", "")

        val polarizationTerms = listOf("ما در برابر آنها", "دشمنان", "خائن", "مزدور", "توطئه", "خودفروخته")
        val matchedPolarization = polarizationTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedPolarization.isNotEmpty()) {
            delta += 20
            tags.add("دوقطبی‌سازی")
            reasons.add("استفاده از کلیدواژه‌های دوقطبی‌ساز («${matchedPolarization.first()}») مخاطب را به جای بررسی شواهد، درگیر واکنش احساسی و جبهه‌گیری می‌کند.")
        }

        val distrustTerms = listOf("همه دروغ می گویند", "هیچ منبعی راست", "رسانه ها پنهان می کنند", "سانسور کامل", "پشت پرده", "همه فاسدند")
        val matchedDistrust = distrustTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedDistrust.isNotEmpty()) {
            delta += 18
            tags.add("تضعیف مرجعیت")
            reasons.add("الگوی بی‌اعتمادسازی کلی نسبت به همه منابع رسمی بدون ارائه سند متقابل، یکی از تکنیک‌های شناخته‌شده جنگ شناختی است.")
        }

        val anxietyTerms = listOf("قطع یارانه", "خالی کردن حساب", "قحطی", "جیره بندی", "کمبود بنزین", "سقوط بورس", "تعطیلی بانک", "گرانی چند برابری")
        val matchedAnxiety = anxietyTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedAnxiety.isNotEmpty()) {
            delta += 22
            tags.add("موج‌سواری نگرانی اقتصادی/اجتماعی")
            reasons.add("طرح ادعای التهاب‌آور درباره «${matchedAnxiety.first()}» با هدف تحریک نگرانی معیشتی و ایجاد رفتار هیجانی در خانواده‌ها انجام شده است.")
        }

        return DimensionEvaluation(delta, tags, reasons)
    }

    private fun evaluateCredibleNeutralTone(
        normalizedAll: String,
        hasSourceAttribution: Boolean,
        hasVerifiedDomain: Boolean,
        isHighStakesClaim: Boolean,
        hasRiskySignals: Boolean
    ): DimensionEvaluation {
        if (!hasSourceAttribution || isHighStakesClaim || hasRiskySignals) {
            return DimensionEvaluation(0)
        }
        val tags = listOf("استناد به منبع معتبر", "لحن متوازن و غیرهیجانی")
        val reasons = mutableListOf(
            "محتوا دارای لحن آرام، غیرهیجانی و اشاره به نهاد یا مرجع رسمی مشخص است."
        )
        if (hasVerifiedDomain) {
            reasons.add("نشانی پیوست‌شده با دامنه‌های معتبر و رسمی هم‌خوانی دارد.")
        } else if (normalizedAll.contains("روابط عمومی") || normalizedAll.contains("اطلاعیه رسمی")) {
            reasons.add("ساختار جمله مطابق اطلاع‌رسانی رسمی بوده و نشانه‌ای از فشار برای بازنشر عجولانه ندارد.")
        }
        val delta = if (hasVerifiedDomain) -8 else 4
        return DimensionEvaluation(delta, tags, reasons)
    }

    private fun ensureAnalyticalReasons(
        reasons: LinkedHashSet<String>,
        status: RiskStatus,
        hasSourceAttribution: Boolean
    ): List<String> {
        if (reasons.size < 3) {
            if (status == RiskStatus.SAFE) {
                reasons.add("الگوی فیشینگ، درخواست کد تایید یا پیوند کوتاه‌شده پنهان در متن یافت نشد.")
                if (reasons.size < 3) {
                    reasons.add("همواره پیش از استناد در موضوعات حساس، تاریخ انتشار و عنوان کامل خبرگزاری را تطبیق دهید.")
                }
            } else {
                if (!hasSourceAttribution && reasons.none { it.contains("منبع") }) {
                    reasons.add("در این پیام هیچ منبع قابل استناد، نام خبرنگار یا سند رسمی برای راستی‌آزمایی ارائه نشده است.")
                }
                if (reasons.size < 3) {
                    reasons.add("نبود شواهد معتبر ایجاب می‌کند پیش از باور یا ارسال در گروه‌های خانوادگی، موضوع را از دو رسانه رسمی استعلام بگیرید.")
                }
                if (reasons.size < 3) {
                    reasons.add("پیام‌های بی‌نام‌ونشان با لحن قطعی معمولاً برای جلب توجه یا جهت‌دهی روانی دست‌به‌دست می‌شوند.")
                }
            }
        }
        return reasons.take(5)
    }

    private fun buildTailoredRecommendation(
        status: RiskStatus,
        isPhishing: Boolean,
        isHighStakesUnverified: Boolean,
        hasCognitiveOps: Boolean,
        hasImage: Boolean
    ): String {
        val base = when {
            isPhishing ->
                "روی هیچ پیوندی در این پیام کلیک نکنید و رمز پویا، شماره کارت یا کد تایید را وارد نسازید. نشانی سامانه رسمی (مانند adliran.ir یا درگاه بانک) را خودتان دستی در مرورگر تایپ کنید."
            isHighStakesUnverified ->
                "این ادعا فاقد هرگونه منبع معتبر است. تا زمان تأیید خبر در خبرگزاری‌های رسمی و معتبر (مانند ایرنا، ایسنا یا صداوسیما)، آن را باور نکنید و برای دیگران نفرستید."
            hasCognitiveOps || status == RiskStatus.DANGER ->
                "نشانه عملیات روانی یا شایعه‌سازی در این محتوا دیده می‌شود. بدون تطبیق با دو مرجع رسمی آن را بازنشر ندهید و تصمیم مالی یا هیجانی نگیرید."
            status == RiskStatus.SUSPICIOUS ->
                "پیش از اشتراک‌گذاری در جمع خانواده یا دوستان، نام نهاد یا خبر را در موتور جستجو همراه با وب‌سایت رسمی آن نهاد بررسی کنید."
            else ->
                "این محتوا نشانه فریب یا خطر فوری ندارد و به مرجع مشخص استناد کرده است؛ با این حال همیشه تاریخ انتشار و آدرس دقیق دامنه را کنترل کنید."
        }
        return if (hasImage) {
            "$base همچنین چک‌لیست ۴ مرحله‌ای بررسی تصویر زیر را کامل کنید."
        } else {
            base
        }
    }

    private fun extractUrls(text: String): List<String> {
        val regex = Regex("""(?i)\b((?:https?://|www\.)[^\s<>]+|[a-z0-9.-]+\.(?:ir|com|org|net|xyz|top|tk|cc|pw|ml|ga|cf|vip|click|info|io)(?:/[^\s<>]*)?)""")
        return regex.findAll(text).map { it.value.trimEnd('.', ',', '،', ')', ']') }.toList()
    }

    private fun matchesPersianTerm(normalizedAll: String, compactAll: String, term: String): Boolean {
        val normTerm = normalizePersian(term)
        return normalizedAll.contains(normTerm) || compactAll.contains(normTerm.replace(" ", ""))
    }

    private fun normalizePersian(input: String): String {
        return input
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('آ', 'ا')
            .replace('\u200C', ' ')
            .lowercase()
    }
}
