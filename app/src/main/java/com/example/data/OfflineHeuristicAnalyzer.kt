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

    private const val TECH_POLARIZATION = "دوقطبی‌سازی و روایت سیاه‌وسفید"
    private const val TECH_ECONOMIC = "موج‌سواری نگرانی اقتصادی/معیشتی"
    private const val TECH_NO_SOURCE = "عدم ذکر منبع قابل‌راستی‌آزمایی"
    private const val TECH_URGENCY = "فوریت کاذب و فشار برای بازنشر"
    private const val TECH_DISTRUST = "تضعیف مرجعیت و بی‌اعتمادسازی مطلق"
    private const val TECH_PHISHING = "مهندسی اجتماعی و فریب/فیشینگ"
    private const val TECH_CREDIBLE = "ارجاع شفاف و لحن متعادل"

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
        "خبرگزاری", "سخنگو", "بیانیه رسمی", "اطلاعیه رسمی", "روابط عمومی",
        "ایرنا", "ایسنا", "فارس", "تسنیم", "صداوسیما", "مهر",
        "وزارت", "بانک مرکزی", "گزارش رسمی", "بر اساس گزارش", "اعلام کرد", "طبق آمار رسمی"
    )

    private val dateContextMarkers = listOf(
        "مورخ", "تاریخ", "شماره اطلاعیه", "ساعت", "امروز", "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
        "۱۴۰۳", "۱۴۰۴", "۱۴۰۵", "1403", "1404", "1405"
    )

    private val hearsayMarkers = listOf(
        "می گویند", "میگن", "شنیده شده", "یک منبع آگاه", "به نقل از یک دوست",
        "شایعه شده", "تایید نشده"
    )

    private val highStakesCrisisKeywords = listOf(
        "حمله میکند", "حمله می کند", "حمله میکنه", "حمله میشه", "حمله میشود", "حمله نظامی",
        "جنگ میشه", "جنگ میشود", "شروع جنگ", "بمباران", "موشک", "شلیک",
        "کودتا", "قطع سراسری", "قطعی سراسری", "سقوط", "انفجار", "حالت فوق العاده",
        "ورشکست", "تعطیلی سراسری"
    )

    private val timeUrgencyMarkers = listOf(
        "امشب", "فردا", "ساعات آینده", "تا ساعاتی دیگر", "همین امشب",
        "تا آخر ماه", "تا آخر هفته", "به زودی", "به‌زودی"
    )

    private val crisisEntityMarkers = listOf(
        "آمریکا", "امریکا", "اسرائیل", "اسراییل", "ایران", "تهران",
        "بانک مرکزی", "اینترنت کل کشور", "پمپ بنزین"
    )

    fun analyze(
        text: String,
        url: String,
        hasImage: Boolean
    ): AnalysisResult {
        val cleanText = text.trim()
        val combinedText = "$cleanText\n${url.trim()}".trim()
        val normalizedAll = normalizePersian(combinedText)
        val compactAll = normalizedAll.replace(" ", "")
        val normalizedTextOnly = normalizePersian(cleanText)
        val subjectSnippet = extractSubjectSnippet(cleanText)

        val extractedUrls = extractUrls(combinedText)
        val allUrls = buildSet {
            if (url.isNotBlank()) add(url.trim())
            addAll(extractedUrls)
        }

        // Signal 1: Phishing & Social Engineering (URLs, impersonation, OTP/card requests, threats)
        val phishingEval = evaluatePhishingAndUrls(normalizedAll, compactAll, allUrls)

        // Signal 2: Source & High-Stakes Verifiability (crisis, disruption, attribution, dated context)
        val sourceEval = evaluateSourceAndVerifiability(
            normalizedAll = normalizedAll,
            compactAll = compactAll,
            normalizedTextOnly = normalizedTextOnly,
            subjectSnippet = subjectSnippet,
            hasVerifiedDomain = phishingEval.hasVerifiedOfficialDomain,
            verifiedDomainHost = phishingEval.verifiedDomainHost,
            hasSuspiciousUrl = phishingEval.hasSuspiciousUrl,
            hasPhishingHits = phishingEval.phishingHitCount > 0
        )

        // Signal 3 & 4 & 5: Polarization, Authority Erosion, Economic/Social Anxiety
        val cognitiveEval = evaluateCognitiveWarfare(normalizedAll, compactAll, cleanText)

        // Signal 6: Emotional Urgency & Virality Pressure
        val urgencyEval = evaluateEmotionalUrgency(normalizedAll, compactAll, combinedText)

        // Signal 7: Credibility & Attribution Dampener (conflict-resolved)
        val hasAnyRiskyManipulation = phishingEval.phishingHitCount > 0 ||
            phishingEval.hasSuspiciousUrl ||
            cognitiveEval.hasPolarization ||
            cognitiveEval.hasDistrust ||
            cognitiveEval.hasEconomicAnxiety ||
            urgencyEval.scoreDelta > 0

        val credibilityEval = evaluateCredibleDampener(
            matchedSources = sourceEval.matchedSources,
            hasDatedContext = sourceEval.hasDatedContext,
            verifiedDomainHost = phishingEval.verifiedDomainHost,
            isHighStakesClaim = sourceEval.isHighStakesClaim,
            hasAnyRiskyManipulation = hasAnyRiskyManipulation
        )

        // Weighted aggregation + conflict resolution
        var weightedScore = 14 +
            phishingEval.evaluation.scoreDelta +
            sourceEval.evaluation.scoreDelta +
            cognitiveEval.scoreDelta +
            urgencyEval.scoreDelta +
            credibilityEval.scoreDelta

        // Synergy boost: Economic anxiety paired with urgency/panic triggers
        if (cognitiveEval.hasEconomicAnxiety && urgencyEval.scoreDelta > 0) {
            weightedScore += 10
        }

        // Strict verification floors for unverified claims
        if (sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution) {
            weightedScore = maxOf(weightedScore, 84)
        } else if (sourceEval.isBareUnverifiedAssertion) {
            weightedScore = maxOf(weightedScore, 48)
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
            addAll(cognitiveEval.reasons)
            addAll(urgencyEval.reasons)
            addAll(credibilityEval.reasons)
        }

        if (hasImage) {
            if (combinedText.isBlank()) {
                weightedScore = maxOf(weightedScore, 46)
                combinedTags.add(TECH_NO_SOURCE)
                combinedTags.add("نیازمند راستی‌آزمایی بصری")
                combinedReasons.add("تصویر پیوست‌شده بدون متن توضیحی یا ذکر منبع مشخص ارسال شده و می‌تواند قدیمی، تقطیع‌شده یا ساخت هوش مصنوعی باشد.")
            } else {
                combinedReasons.add("در کنار متن «$subjectSnippet»، تصویر پیوست‌شده نیز باید از نظر نور، جزئیات ریز و هم‌خوانی زمانی و مکانی بررسی شود.")
            }
        }

        val finalScore = weightedScore.coerceIn(5, 96)
        val status = when {
            finalScore >= 65 -> RiskStatus.DANGER
            finalScore >= 32 -> RiskStatus.SUSPICIOUS
            else -> RiskStatus.SAFE
        }

        if (combinedTags.isEmpty()) {
            combinedTags.add(if (status == RiskStatus.SAFE) TECH_CREDIBLE else TECH_NO_SOURCE)
        }

        val finalReasons = ensureAnalyticalReasons(
            reasons = combinedReasons,
            status = status,
            subjectSnippet = subjectSnippet,
            hasSourceAttribution = sourceEval.hasSourceAttribution,
            allUrls = allUrls
        )

        val verdictLabel = when {
            phishingEval.phishingHitCount > 0 || phishingEval.hasSuspiciousUrl ->
                "الگوی پرریسک مهندسی اجتماعی و فیشینگ"
            sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution ->
                "ادعای بحرانی تاییدنشده و فاقد منبع"
            status == RiskStatus.DANGER ->
                "پرریسک با نشانه‌های عملیات روانی یا شایعه"
            status == RiskStatus.SUSPICIOUS ->
                "فاقد سند کافی و نیازمند راستی‌آزمایی"
            else ->
                "ارجاع شفاف و هم‌خوان با لحن خبری معتبر"
        }

        val expertSummary = buildExpertSummary(
            status = status,
            subjectSnippet = subjectSnippet,
            isPhishing = phishingEval.phishingHitCount > 0 || phishingEval.hasSuspiciousUrl,
            isHighStakesUnverified = sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution,
            hasPolarization = cognitiveEval.hasPolarization,
            hasDistrust = cognitiveEval.hasDistrust,
            hasEconomicAnxiety = cognitiveEval.hasEconomicAnxiety,
            hasUrgency = urgencyEval.scoreDelta > 0,
            matchedSources = sourceEval.matchedSources,
            verifiedDomainHost = phishingEval.verifiedDomainHost
        )

        val recommendation = buildTailoredRecommendation(
            status = status,
            isPhishing = phishingEval.phishingHitCount > 0 || phishingEval.hasSuspiciousUrl,
            isHighStakesUnverified = sourceEval.isHighStakesClaim && !sourceEval.hasSourceAttribution,
            hasEconomicAnxiety = cognitiveEval.hasEconomicAnxiety,
            hasPolarizationOrDistrust = cognitiveEval.hasPolarization || cognitiveEval.hasDistrust,
            hasImage = hasImage,
            matchedSources = sourceEval.matchedSources
        )

        return AnalysisResult(
            riskScore = finalScore,
            status = status,
            verdictLabel = verdictLabel,
            expertSummary = expertSummary,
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
        val mergedTags = (aiResult.detectedTechniques + localBaseline.detectedTechniques).distinct().take(6)
        val mergedReasons = (aiResult.reasons + localBaseline.reasons).distinct().take(4)
        val resolvedSummary = aiResult.expertSummary.ifBlank { localBaseline.expertSummary }

        if (localBaseline.status == RiskStatus.SAFE) {
            return aiResult.copy(
                expertSummary = resolvedSummary,
                detectedTechniques = mergedTags,
                reasons = mergedReasons
            )
        }

        val safeWasMistakenlyReturned = aiResult.status == RiskStatus.SAFE || aiResult.riskScore < 35
        if (!safeWasMistakenlyReturned) {
            return aiResult.copy(
                expertSummary = resolvedSummary,
                detectedTechniques = mergedTags,
                reasons = mergedReasons
            )
        }

        val guardedScore = maxOf(aiResult.riskScore, localBaseline.riskScore)
        val guardedStatus = if (guardedScore >= 65) RiskStatus.DANGER else RiskStatus.SUSPICIOUS

        return aiResult.copy(
            riskScore = guardedScore,
            status = guardedStatus,
            verdictLabel = localBaseline.verdictLabel,
            expertSummary = localBaseline.expertSummary,
            detectedTechniques = (localBaseline.detectedTechniques + aiResult.detectedTechniques).distinct().take(6),
            reasons = (localBaseline.reasons + aiResult.reasons).distinct().take(4),
            recommendation = localBaseline.recommendation
        )
    }

    private data class PhishingScanResult(
        val evaluation: DimensionEvaluation,
        val phishingHitCount: Int,
        val hasSuspiciousUrl: Boolean,
        val hasVerifiedOfficialDomain: Boolean,
        val verifiedDomainHost: String?
    )

    private fun evaluatePhishingAndUrls(
        normalizedAll: String,
        compactAll: String,
        allUrls: Set<String>
    ): PhishingScanResult {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var hasSuspiciousUrl = false
        var hasVerifiedOfficialDomain = false
        var verifiedDomainHost: String? = null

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
                    tags.add(TECH_PHISHING)
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("به‌جای دامنه معتبر از نشانی IP عددی ($host) استفاده شده که نشانه رایج درگاه‌های جعلی و بدافزار است.")
                }

                if (suspiciousTlds.any { host.endsWith(it) }) {
                    hasSuspiciousUrl = true
                    delta += 38
                    tags.add(TECH_PHISHING)
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("دامنه «$host» دارای پسوند پرریسک و غیررسمی است و با سامانه‌های دولتی یا بانکی ایران هم‌خوانی ندارد.")
                }

                if (urlShorteners.any { host == it || host.endsWith(".$it") }) {
                    hasSuspiciousUrl = true
                    delta += 24
                    tags.add("لینک مشکوک یا پنهان")
                    reasons.add("استفاده از کوتاه‌کننده لینک ($host) آدرس واقعی مقصد را پنهان می‌کند و مانع بررسی اعتبار مقصد پیش از کلیک می‌شود.")
                }

                if (lowerUrl.startsWith("http://")) {
                    hasSuspiciousUrl = true
                    delta += 14
                    reasons.add("پیوند «$host» از پروتکل ناامن HTTP بدون رمزنگاری HTTPS استفاده می‌کند.")
                }

                val isStrictlyOfficial = officialIranDomains.any { official ->
                    host == official || host.endsWith(".$official")
                }

                if (isStrictlyOfficial && !hasSuspiciousUrl) {
                    hasVerifiedOfficialDomain = true
                    verifiedDomainHost = host
                    reasons.add("نشانی پیوست‌شده ($host) متعلق به دامنه‌های رسمی و شناخته‌شده نهادی یا رسانه‌ای است.")
                } else {
                    val impersonatesBrand = impersonatedBrands.any { brand -> host.contains(brand) }
                    val fakeSubdomain = host.contains(".ir.") || host.contains(".gov.")
                    if (impersonatesBrand || fakeSubdomain) {
                        hasSuspiciousUrl = true
                        delta += 36
                        tags.add(TECH_PHISHING)
                        tags.add("جعل هویت و نام دامنه")
                        reasons.add("نام دامنه «$host» با شبیه‌سازی نام سامانه‌های رسمی (مانند ثنا یا عدل‌ایران) برای فریب مخاطب طراحی شده است.")
                    }
                }
            }
        }

        val lureChecks = listOf(
            listOf("ثنا", "ابلاغیه", "قوه قضائیه") to "طرح ادعای «ابلاغیه» یا «ثنا» در پیام غیررسمی یکی از متداول‌ترین ترفندهای مهندسی اجتماعی برای کلیک عجولانه است.",
            listOf("یارانه", "سبد کالا", "سهام عدالت") to "بهره‌گیری از کلیدواژه‌های معیشتی مانند «یارانه» یا «سهام عدالت» برای هدایت کاربر به درگاه‌های سرقت اطلاعات بانکی رایج است.",
            listOf("مسدودی حساب", "مسدود", "قطع سیم", "پرونده قضایی", "احضاریه") to "تهدید فوری به «مسدودی حساب» یا اقدام قضایی، برای ایجاد اضطراب و حذف مکث تحلیلی کاربر طراحی شده است.",
            listOf("رمز پویا", "شماره کارت", "cvv2", "کد تایید", "احراز هویت", "پرداخت کارمزد") to "درخواست «احراز هویت»، اطلاعات بانکی یا کد تایید از طریق لینک ناشناس نشانه مستقیم سرقت حساب است.",
            listOf("بسته پستی", "برنده", "جایزه") to "وعده «جایزه» یا پیامک «بسته پستی» بدون کد رهگیری رسمی معمولاً برای نصب بدافزار یا کلاهبرداری مالی استفاده می‌شود."
        )

        var lureHits = 0
        for ((terms, explanation) in lureChecks) {
            if (terms.any { matchesPersianTerm(normalizedAll, compactAll, it) }) {
                lureHits++
                reasons.add(explanation)
            }
        }
        if (lureHits > 0) {
            delta += (lureHits * 22).coerceAtMost(58)
            tags.add(TECH_PHISHING)
        }

        return PhishingScanResult(
            evaluation = DimensionEvaluation(delta, tags, reasons),
            phishingHitCount = lureHits,
            hasSuspiciousUrl = hasSuspiciousUrl,
            hasVerifiedOfficialDomain = hasVerifiedOfficialDomain,
            verifiedDomainHost = verifiedDomainHost
        )
    }

    private data class SourceScanResult(
        val evaluation: DimensionEvaluation,
        val hasSourceAttribution: Boolean,
        val hasDatedContext: Boolean,
        val matchedSources: List<String>,
        val isHighStakesClaim: Boolean,
        val isBareUnverifiedAssertion: Boolean
    )

    private fun evaluateSourceAndVerifiability(
        normalizedAll: String,
        compactAll: String,
        normalizedTextOnly: String,
        subjectSnippet: String,
        hasVerifiedDomain: Boolean,
        verifiedDomainHost: String?,
        hasSuspiciousUrl: Boolean,
        hasPhishingHits: Boolean
    ): SourceScanResult {
        val matchedSources = sourceMarkers.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val matchedHearsay = hearsayMarkers.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val hasDatedContext = dateContextMarkers.any { matchesPersianTerm(normalizedAll, compactAll, it) } || hasVerifiedDomain
        val hasSourceAttribution = (matchedSources.isNotEmpty() || hasVerifiedDomain) &&
            matchedHearsay.isEmpty() &&
            !hasPhishingHits &&
            !hasSuspiciousUrl

        val matchedCrisis = highStakesCrisisKeywords.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val matchedTime = timeUrgencyMarkers.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val matchedEntities = crisisEntityMarkers.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val isHighStakesClaim = matchedCrisis.isNotEmpty() || (matchedTime.isNotEmpty() && matchedEntities.isNotEmpty())

        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()

        if (matchedHearsay.isNotEmpty()) {
            delta += 32
            tags.add(TECH_NO_SOURCE)
            reasons.add("استناد به عبارات مبهم و غیرقابل‌پیگیری («${matchedHearsay.first()}») جایگزین ذکر نام مرجع رسمی، تاریخ یا سند معتبر شده است.")
        }

        if (isHighStakesClaim) {
            if (!hasSourceAttribution) {
                delta += 58
                tags.add(TECH_NO_SOURCE)
                tags.add("ادعای بحرانی بدون سند")
                val cueDesc = (matchedCrisis + matchedEntities).distinct().take(2).joinToString("» و «")
                reasons.add("ادعای پرمخاطره پیرامون «$cueDesc» بدون ارائه هیچ سند رسمی، لینک تاییدشده یا نقل‌قول از رسانه معتبر مطرح شده است.")
                if (matchedTime.isNotEmpty()) {
                    reasons.add("قید زمانی قطعی («${matchedTime.first()}») در کنار ادعای بحرانی بدون منبع، الگوی شناخته‌شده شایعه‌سازی و ایجاد التهاب است.")
                }
            } else if (!hasVerifiedDomain) {
                // High-stakes topic has a named source, keep as requiring verification rather than calm safe
                delta += if (hasDatedContext) 20 else 28
                tags.add(TECH_NO_SOURCE)
                reasons.add("با وجود اشاره به «${matchedSources.firstOrNull().orEmpty()}» درباره موضوع حساس «$subjectSnippet»، پیوند مستقیم رسمی برای راستی‌آزمایی در متن وجود ندارد.")
            }
        }

        val isBareUnverifiedAssertion = normalizedTextOnly.length >= 12 &&
            !hasSourceAttribution &&
            !hasVerifiedDomain &&
            !hasSuspiciousUrl &&
            !hasPhishingHits &&
            !isHighStakesClaim &&
            matchedHearsay.isEmpty()

        if (isBareUnverifiedAssertion) {
            delta += 34
            tags.add(TECH_NO_SOURCE)
            reasons.add("در متن درباره «$subjectSnippet» ادعای صریح مطرح شده، اما هیچ نام نهاد، شماره اطلاعیه، تاریخ یا لینک قابل‌استناد دیده نمی‌شود.")
        } else if (hasSourceAttribution && verifiedDomainHost != null) {
            reasons.add("ارجاع به «${matchedSources.firstOrNull() ?: verifiedDomainHost}» امکان تطبیق مستقیم محتوا با منبع رسمی را فراهم می‌کند.")
        }

        return SourceScanResult(
            evaluation = DimensionEvaluation(delta, tags, reasons),
            hasSourceAttribution = hasSourceAttribution,
            hasDatedContext = hasDatedContext,
            matchedSources = matchedSources,
            isHighStakesClaim = isHighStakesClaim,
            isBareUnverifiedAssertion = isBareUnverifiedAssertion
        )
    }

    private data class CognitiveEvalResult(
        val scoreDelta: Int,
        val tags: List<String>,
        val reasons: List<String>,
        val hasPolarization: Boolean,
        val hasDistrust: Boolean,
        val hasEconomicAnxiety: Boolean
    )

    private fun evaluateCognitiveWarfare(
        normalizedAll: String,
        compactAll: String,
        rawText: String
    ): CognitiveEvalResult {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var hasPolarization = false
        var hasDistrust = false
        var hasEconomicAnxiety = false

        val polarizationTerms = listOf(
            "ما در برابر آنها", "یا با ما یا علیه ما", "هیچ حد وسطی وجود ندارد", "حد وسطی وجود ندارد",
            "راه سومی نیست", "راه سومی وجود ندارد", "فقط دو راه", "هیچ راه دیگری", "تنها راه",
            "خودی و غیرخودی", "دشمنان", "خائن", "مزدور", "توطئه", "خودفروخته", "همه شان خائن", "همه شون خائن"
        )
        val binaryRegex = Regex("""(?:^|\s)یا\s+\S+(?:\s+\S+){0,15}\s+یا\s+\S+""")
        val matchedPolarization = polarizationTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val binaryMatch = binaryRegex.find(normalizePersian(rawText))?.value?.trim()

        if (matchedPolarization.isNotEmpty() || binaryMatch != null) {
            hasPolarization = true
            delta += 24
            tags.add(TECH_POLARIZATION)
            val evidenceCue = matchedPolarization.firstOrNull() ?: binaryMatch.orEmpty()
            reasons.add("ساختار دوقطبی‌ساز و روایت سیاه‌وسفید («$evidenceCue») مخاطب را میان دو جبهه مطلق قرار می‌دهد تا بررسی جزئیات و گزینه‌های میانی متوقف شود.")
        }

        val distrustTerms = listOf(
            "همه دروغ می گویند", "هیچ منبعی راست", "هیچ مرجعی معتبر نیست", "رسانه ها پنهان می کنند",
            "همه رسانه ها دروغ", "همه رسانه ها جعلی", "کارشناسان همه", "نهادها همه فاسد",
            "سانسور کامل", "پشت پرده", "همه فاسدند", "به هیچکس اعتماد نکنید", "به هیچ مرجعی اعتماد نکنید", "فقط این کانال راست"
        )
        val matchedDistrust = distrustTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedDistrust.isNotEmpty()) {
            hasDistrust = true
            delta += 24
            tags.add(TECH_DISTRUST)
            reasons.add("عبارت «${matchedDistrust.first()}» بدون ارائه سند متقابل، همه منابع، کارشناسان یا رسانه‌ها را یک‌جا بی‌اعتبار معرفی می‌کند تا مخاطب تنها به ادعای غیررسمی تکیه کند.")
        }

        val economicEntities = listOf(
            "دلار", "ارز", "طلا", "سکه", "بورس", "بنزین", "نان", "یارانه",
            "بانک", "حساب", "کارت", "سرمایه", "قیمت", "تورم", "گرانی", "قحطی", "جیره بندی", "مسکن"
        )
        val shockPredictors = listOf(
            "سه برابر", "دو برابر", "چند برابر", "جهش", "سقوط", "ورشکست", "خالی کردن",
            "قطع", "کمبود", "تعطیلی", "انفجار قیمت", "صف", "قفل", "از دست رفتن", "ضرر سنگین", "مسدود شدن", "محدودیت بانکی"
        )
        val matchedEcon = economicEntities.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        val matchedShock = shockPredictors.filter { matchesPersianTerm(normalizedAll, compactAll, it) }

        if ((matchedEcon.isNotEmpty() && matchedShock.isNotEmpty()) ||
            matchesPersianTerm(normalizedAll, compactAll, "قحطی") ||
            matchesPersianTerm(normalizedAll, compactAll, "جیره بندی") ||
            matchesPersianTerm(normalizedAll, compactAll, "خالی کردن حساب") ||
            matchesPersianTerm(normalizedAll, compactAll, "سقوط بورس")
        ) {
            hasEconomicAnxiety = true
            delta += 26
            tags.add(TECH_ECONOMIC)
            val econCue = (matchedEcon.take(1) + matchedShock.take(1)).distinct().joinToString("» و «")
            reasons.add("پیش‌بینی یا هشدار التهاب‌آور درباره «$econCue» بدون تکیه بر آمار یا بیانیه نهاد مسئول، نگرانی معیشتی را برای برانگیختن واکنش مالی عجولانه هدف می‌گیرد.")
        }

        return CognitiveEvalResult(
            scoreDelta = delta,
            tags = tags,
            reasons = reasons,
            hasPolarization = hasPolarization,
            hasDistrust = hasDistrust,
            hasEconomicAnxiety = hasEconomicAnxiety
        )
    }

    private fun evaluateEmotionalUrgency(
        normalizedAll: String,
        compactAll: String,
        rawText: String
    ): DimensionEvaluation {
        var delta = 0
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()

        val sharePressureTerms = listOf(
            "همین الان بفرستید", "همین الان", "تا دیر نشده", "قبل از حذف شدن",
            "نشر دهید", "فورا نشر دهید", "تا حذف نشده", "تا پاک نشده",
            "پاک میشه", "پاک میشود", "به همه بفرستید", "برای همه ارسال کنید"
        )
        val matchedShare = sharePressureTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedShare.isNotEmpty()) {
            delta += 24
            tags.add(TECH_URGENCY)
            reasons.add("فشار مستقیم و فوریت زمانی («${matchedShare.first()}») ترفند شناخته‌شده‌ای است تا کاربر پیش از مکث و راستی‌آزمایی پیام را پخش یا اقدام کند.")
        }

        val alarmTerms = listOf("فوری", "هشدار جدی", "هشدار فوری", "فاش شد", "محرمانه", "۱۰۰ درصد", "قطعا", "تضمینی")
        val matchedAlarm = alarmTerms.filter { matchesPersianTerm(normalizedAll, compactAll, it) }
        if (matchedAlarm.isNotEmpty()) {
            delta += (matchedAlarm.size * 10).coerceAtMost(24)
            tags.add(TECH_URGENCY)
            reasons.add("تکیه بر واژگان قطعیت‌نما و هیجانی («${matchedAlarm.take(2).joinToString("» و «")}») برای ایجاد اضطراب و جایگزینی احساس به جای بررسی شواهد به کار رفته است.")
        }

        val exclamationCount = rawText.count { it == '!' || it == '！' }
        val questionCluster = rawText.contains("؟؟") || rawText.contains("??")
        if (exclamationCount >= 3 || questionCluster) {
            delta += 14
            tags.add(TECH_URGENCY)
            tags.add("لحن هیجانی و غیرحرفه‌ای")
            reasons.add("تکرار چندباره علامت تعجب یا سؤال در نگارش متن، نشانه لحن هیجانی و فاصله گرفتن از ساختار اطلاع‌رسانی حرفه‌ای است.")
        }

        return DimensionEvaluation(delta, tags, reasons)
    }

    private fun evaluateCredibleDampener(
        matchedSources: List<String>,
        hasDatedContext: Boolean,
        verifiedDomainHost: String?,
        isHighStakesClaim: Boolean,
        hasAnyRiskyManipulation: Boolean
    ): DimensionEvaluation {
        if ((matchedSources.isEmpty() && verifiedDomainHost == null) || hasAnyRiskyManipulation) {
            return DimensionEvaluation(0)
        }
        val sourceLabel = matchedSources.firstOrNull() ?: verifiedDomainHost.orEmpty()
        val tags = mutableListOf<String>()
        val reasons = mutableListOf<String>()

        if (isHighStakesClaim) {
            // If high-stakes claim still cites a named agency/date calmly, dampen moderately without calling it safe unless official domain present
            val damp = if (verifiedDomainHost != null) -14 else -6
            reasons.add("لحن متن آرام است و به «$sourceLabel» اشاره دارد، اما به دلیل حساسیت بالای موضوع همچنان تطبیق مستقل با مرجع اصلی توصیه می‌شود.")
            return DimensionEvaluation(damp, tags, reasons)
        }

        tags.add(TECH_CREDIBLE)
        reasons.add("لحن متن آرام، توصیفی و عاری از کلیدواژه‌های ترس‌آفرین، دوقطبی‌ساز یا فشار برای بازنشر عجولانه است.")
        if (sourceLabel.isNotBlank()) {
            val datedNote = if (hasDatedContext) " همراه با بستر زمانی/رسمی مشخص" else ""
            reasons.add("استناد شفاف به مرجع «$sourceLabel»$datedNote، امکان راستی‌آزمایی مستقیم خبر را فراهم می‌کند.")
        }
        val delta = when {
            verifiedDomainHost != null -> -10
            hasDatedContext -> -6
            else -> 4
        }
        return DimensionEvaluation(delta, tags, reasons)
    }

    private fun ensureAnalyticalReasons(
        reasons: LinkedHashSet<String>,
        status: RiskStatus,
        subjectSnippet: String,
        hasSourceAttribution: Boolean,
        allUrls: Set<String>
    ): List<String> {
        if (reasons.size < 3) {
            if (status == RiskStatus.SAFE) {
                if (allUrls.isEmpty()) {
                    reasons.add("اگرچه نشانه فیشینگ یا درخواست اطلاعات بانکی در متن دیده نشد، نبود لینک مستقیم ایجاب می‌کند تاریخ انتشار در سایت مرجع بررسی شود.")
                } else {
                    reasons.add("در لینک و متن بررسی‌شده، الگوی فریب فیشینگ، درخواست کد تایید یا آدرس کوتاه‌شده پنهان مشاهده نشد.")
                }
                if (reasons.size < 3) {
                    reasons.add("محتوای «$subjectSnippet» در چارچوب اطلاع‌رسانی متعارف تنظیم شده؛ همواره پیش از استناد در موضوعات حساس، زمان انتشار را تطبیق دهید.")
                }
            } else {
                if (!hasSourceAttribution && reasons.none { it.contains("منبع") || it.contains("مرجع") }) {
                    reasons.add("در بررسی «$subjectSnippet» هیچ نام نهاد رسمی، خبرنگار یا لینک مستندی برای تأیید مستقل وجود ندارد.")
                }
                if (reasons.size < 3) {
                    reasons.add("لحن پیام بدون ارائه آمار قابل‌پیگیری یا سند متنی، بر نتیجه‌گیری قطعی تکیه کرده که نیازمند تطبیق با دو مرجع رسمی است.")
                }
                if (reasons.size < 3) {
                    reasons.add("پیش از هر واکنش یا بازنشر در گروه‌های خانوادگی، باید زمان، مکان و متن کامل موضوع در منابع معتبر بررسی شود.")
                }
            }
        }
        return reasons.take(4)
    }

    private fun buildExpertSummary(
        status: RiskStatus,
        subjectSnippet: String,
        isPhishing: Boolean,
        isHighStakesUnverified: Boolean,
        hasPolarization: Boolean,
        hasDistrust: Boolean,
        hasEconomicAnxiety: Boolean,
        hasUrgency: Boolean,
        matchedSources: List<String>,
        verifiedDomainHost: String?
    ): String = when {
        isPhishing ->
            "محتوای «$subjectSnippet» با بهره‌گیری از ترفند مهندسی اجتماعی یا لینک مشکوک، ریسک بالای سرقت اطلاعات و فریب مالی دارد."
        isHighStakesUnverified ->
            "ادعای پربازتاب درباره «$subjectSnippet» فاقد هرگونه سند یا ارجاع رسمی است و می‌تواند بخشی از موج شایعه‌سازی باشد."
        hasEconomicAnxiety && (hasPolarization || hasDistrust || hasUrgency) ->
            "این پیام ترکیبی از نگرانی معیشتی، لحن هیجانی و بی‌اعتمادسازی را بدون ارائه مدرک قابل‌راستی‌آزمایی در متن به کار می‌گیرد."
        hasEconomicAnxiety ->
            "متن با پیش‌بینی قطعی و تاییدنشده اقتصادی پیرامون «$subjectSnippet» تلاش دارد واکنش عجولانه و اضطراب مالی ایجاد کند."
        hasPolarization || hasDistrust ->
            "ساختار پیام بر روایت دوقطبی و تضعیف مراجع رسمی استوار است تا مخاطب به‌جای راستی‌آزمایی، موضع‌گیری احساسی بگیرد."
        status == RiskStatus.SAFE ->
            "بررسی ساختار «$subjectSnippet» نشان‌دهنده لحن متعادل و ارجاع شفاف به «${verifiedDomainHost ?: matchedSources.firstOrNull() ?: "مرجع رسمی"}» بدون نشانه فریب است."
        else ->
            "ادعای مطرح‌شده درباره «$subjectSnippet» فاقد سند و مرجع قابل‌راستی‌آزمایی است و پیش از اعتماد یا بازنشر باید بررسی شود."
    }

    private fun buildTailoredRecommendation(
        status: RiskStatus,
        isPhishing: Boolean,
        isHighStakesUnverified: Boolean,
        hasEconomicAnxiety: Boolean,
        hasPolarizationOrDistrust: Boolean,
        hasImage: Boolean,
        matchedSources: List<String>
    ): String {
        val base = when {
            isPhishing ->
                "روی پیوند پیام کلیک نکنید و رمز پویا، شماره کارت یا کد تایید وارد نسازید. نشانی سامانه رسمی (مانند adliran.ir یا درگاه بانک) را خودتان دستی در مرورگر بنویسید."
            isHighStakesUnverified ->
                "پیش از بازنشر، عنوان اصلی ادعا را در دو خبرگزاری رسمی (مانند ایرنا، ایسنا یا صداوسیما) جستجو کنید و تا زمان تأیید رسمی، پیام را در گروه‌های خانوادگی نفرستید."
            hasEconomicAnxiety ->
                "بر اساس پیش‌بینی‌های بدون منبع تصمیم مالی نگیرید؛ نرخ و وضعیت رسمی را مستقیماً از پایگاه بانک مرکزی (cbi.ir) یا اطلاعیه‌های وزارتخانه مربوط بررسی کنید."
            hasPolarizationOrDistrust ->
                "از خود بپرسید «چه جزئیات و آمار مستندی در این روایت سیاه‌وسفید حذف شده است؟» و موضوع را در منابع مستقل و غیرهمسو نیز جستجو کنید."
            status == RiskStatus.SUSPICIOUS ->
                "تیتر اصلی پیام را همراه با واژه «تکذیبیه» یا نام نهاد مرتبط جستجو کنید تا مطمئن شوید خبر قدیمی یا تقطیع‌شده نیست."
            else -> {
                val src = matchedSources.firstOrNull() ?: "مرجع رسمی"
                "با وجود ارجاع شفاف به «$src» و لحن متوازن، پیش از بازنشر تاریخ انتشار و آدرس دقیق دامنه را در مرورگر بررسی کنید."
            }
        }
        return if (hasImage) {
            "$base همچنین چک‌لیست ۴ مرحله‌ای راستی‌آزمایی تصویر زیر را تکمیل کنید."
        } else {
            base
        }
    }

    private fun extractSubjectSnippet(text: String): String {
        val cleaned = text.replace(Regex("""https?://\S+"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (cleaned.isEmpty()) return "محتوای ارسالی"
        if (cleaned.length <= 42) return cleaned
        val cut = cleaned.substring(0, 42)
        val lastSpace = cut.lastIndexOf(' ')
        return (if (lastSpace > 18) cut.substring(0, lastSpace) else cut) + "..."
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
