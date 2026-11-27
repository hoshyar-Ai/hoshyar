package com.example.data

import com.example.model.AnalysisResult
import com.example.model.AnalysisSource
import com.example.model.RiskStatus
import java.net.URI

object OfflineHeuristicAnalyzer {

    fun analyze(
        text: String,
        url: String,
        hasImage: Boolean
    ): AnalysisResult {
        val combinedText = "$text\n$url".trim()
        val normalized = normalizePersian(combinedText)
        val normalizedTextOnly = normalizePersian(text)
        val reasons = mutableListOf<String>()
        var score = 15

        // 1. Extract & inspect URLs
        val extractedUrls = extractUrls(combinedText)
        val allUrls = buildSet {
            if (url.isNotBlank()) add(url.trim())
            addAll(extractedUrls)
        }

        val suspiciousTlds = listOf(
            ".xyz", ".top", ".tk", ".cc", ".pw", ".click", ".ml", ".ga", ".cf",
            ".vip", ".loan", ".work", ".club", ".icu", ".buzz"
        )
        val shorteners = listOf(
            "bit.ly", "tinyurl.com", "yun.ir", "b2n.ir", "cutt.ly", "t.co", "goo.gl", "is.gd", "rb.gy"
        )
        val officialIranDomains = listOf(
            "adliran.ir", "gov.ir", "ac.ir", "irna.ir", "iribnews.ir", "isna.ir",
            "tasnimnews.com", "mehrnews.com", "farsnews.ir", "ict.gov.ir", "cbi.ir",
            "bmi.ir", "post.ir", "shaparak.ir", "medu.ir", "irimo.ir"
        )
        val typoBrands = listOf(
            "adliran", "sana", "shaparak", "eblagh", "yarane", "mellat",
            "melli", "saderat", "irancell", "mci", "post"
        )

        var hasVerifiedOfficialDomain = false
        var hasSuspiciousUrl = false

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
                val isIp = Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(host)
                if (isIp) {
                    hasSuspiciousUrl = true
                    score += 40
                    reasons.add("استفاده از آدرس IP عددی ($host) به جای دامنه معتبر؛ نشانه قوی بدافزار یا فیشینگ.")
                }

                if (suspiciousTlds.any { host.endsWith(it) }) {
                    hasSuspiciousUrl = true
                    score += 38
                    reasons.add("دامنه مشکوک و غیررسمی ($host) با پسوند پرریسک (مانند .xyz، .top یا .cc) شناسایی شد.")
                }

                if (shorteners.any { host == it || host.endsWith(".$it") }) {
                    hasSuspiciousUrl = true
                    score += 24
                    reasons.add("استفاده از لینک کوتاه‌شده ($host) که نشانی واقعی مقصد را از کاربر پنهان می‌کند.")
                }

                if (lowerUrl.startsWith("http://")) {
                    hasSuspiciousUrl = true
                    score += 14
                    reasons.add("لینک از پروتکل ناامن HTTP (بدون رمزنگاری HTTPS) استفاده می‌کند.")
                }

                val isStrictlyOfficial = officialIranDomains.any { official ->
                    host == official || host.endsWith(".$official")
                }

                if (isStrictlyOfficial && !hasSuspiciousUrl) {
                    hasVerifiedOfficialDomain = true
                    score -= 10
                    reasons.add("آدرس اینترنتی ($host) متعلق به یک دامنه رسمی و شناخته‌شده است.")
                } else {
                    val impersonatesBrand = typoBrands.any { brand -> host.contains(brand) }
                    val fakeIrSubdomain = host.contains(".ir.") || host.contains(".gov.")
                    if (impersonatesBrand || fakeIrSubdomain) {
                        hasSuspiciousUrl = true
                        score += 36
                        reasons.add("نشانی ($host) شباهت فریبنده به نام‌های دولتی یا بانکی دارد (جعل نام دامنه).")
                    }
                }
            }
        }

        // 2. Phishing & Social Engineering Lures
        val phishingKeywords = listOf(
            "ثنا" to "اشاره به سامانه «ثنا» در پیام غیررسمی؛ یکی از رایج‌ترین تله‌های فیشینگ پیامکی در ایران.",
            "ابلاغیه" to "استفاده از عنوان «ابلاغیه» برای ایجاد اضطراب و وادار کردن کاربر به کلیک سریع.",
            "قوه قضائیه" to "ادعای ارسال پیام از قوه قضائیه بدون سرشماره یا دامنه رسمی adliran.ir.",
            "یارانه" to "استفاده از کلیدواژه «یارانه» جهت کشاندن کاربر به درگاه‌های جعلی.",
            "سبد کالا" to "وعده «سبد کالا» برای سرقت اطلاعات بانکی و هویتی.",
            "سهام عدالت" to "طرح موضوع «سهام عدالت» برای فریب به ثبت شماره کارت یا شبا.",
            "برنده" to "اعلام «برنده شدن» بدون شرکت در قرعه‌کشی معتبر، نشانه کلاسیک کلاهبرداری است.",
            "جایزه" to "وعده «جایزه» نقدی یا هدیه برای گرفتن اطلاعات شخصی کاربر.",
            "مسدودی حساب" to "تهدید به «مسدودی حساب» برای سلب تصمیم‌گیری منطقی و کلیک عجولانه.",
            "مسدود" to "ایجاد ترس از مسدود شدن حساب بانکی یا سیم‌کارت.",
            "کلیک کنید" to "فراخوان مستقیم به «کلیک کنید» برای هدایت به صفحه یا بدافزار خارجی.",
            "احراز هویت" to "درخواست «احراز هویت» از طریق لینک ناشناس بسیار پرخطر است.",
            "رمز پویا" to "هشدار شدید: درخواست یا اشاره به رمز پویا، رمز دوم یا اطلاعات کارت بانکی.",
            "شماره کارت" to "درخواست اطلاعات کارت بانکی در پیام غیرمعتبر.",
            "کد تایید" to "حساسیت بالا: درخواست کد تایید پیامکی (OTP) نشانه تلاش برای سرقت حساب است.",
            "پرداخت کارمزد" to "درخواست «پرداخت کارمزد» اندک برای سرقت اطلاعات کارت در درگاه جعلی.",
            "بسته پستی" to "پیامک جعلی درباره «بسته پستی» برای نصب بدافزار یا کلاهبرداری."
        )

        var phishingHits = 0
        for ((keyword, reason) in phishingKeywords) {
            if (normalized.contains(normalizePersian(keyword))) {
                phishingHits++
                if (!reasons.contains(reason)) reasons.add(reason)
            }
        }
        if (phishingHits > 0) {
            score += (phishingHits * 22).coerceAtMost(58)
        }

        // 3. Source Attribution & Evidence Check
        val sourceMarkers = listOf(
            "منبع", "خبرگزاری", "سخنگو", "رسمی", "بیانیه", "اطلاعیه",
            "ایرنا", "ایسنا", "فارس", "تسنیم", "صداوسیما", "مهر",
            "روابط عمومی", "بر اساس گزارش", "اعلام کرد"
        )
        val sourceHits = sourceMarkers.count { normalized.contains(normalizePersian(it)) }
        val hasSourceAttribution = sourceHits > 0 || hasVerifiedOfficialDomain

        // 4. High-Stakes Unverified Crisis / War / Military / Shock Claims
        val crisisAttackKeywords = listOf(
            "حمله میکند", "حمله می کند", "حمله میکنه", "حمله میشه", "حمله میشود", "حمله نظامی",
            "جنگ میشه", "جنگ میشود", "شروع جنگ", "بمباران", "موشک", "شلیک",
            "کودتا", "قطع سراسری", "سقوط", "انفجار", "حالت فوق العاده",
            "محرمانه", "لو رفت", "فاش شد", "ورشکست", "تعطیلی سراسری"
        )
        val timeUrgencyMarkers = listOf("امشب", "فردا", "ساعات آینده", "تا ساعاتی دیگر", "همین امشب")
        val crisisEntityMarkers = listOf("آمریکا", "امریکا", "اسرائیل", "اسراییل", "ایران", "تهران", "بانک مرکزی", "اینترنت کل کشور", "پمپ بنزین")

        val crisisHits = crisisAttackKeywords.count { normalized.contains(normalizePersian(it)) }
        val timeHits = timeUrgencyMarkers.count { normalized.contains(normalizePersian(it)) }
        val entityHits = crisisEntityMarkers.count { normalized.contains(normalizePersian(it)) }

        val isHighStakesCrisisClaim = crisisHits > 0 || (timeHits > 0 && entityHits > 0)

        if (isHighStakesCrisisClaim) {
            if (!hasSourceAttribution) {
                score = maxOf(score + 55, 82)
                reasons.add("ادعای مهم و بحرانی (نظامی، امنیتی یا شوک عمومی) مطرح شده که فاقد هرگونه منبع، سند یا نقل‌قول رسمی است.")
                reasons.add("در متن ارسالی هیچ ارجاعی به خبرگزاری معتبر، بیانیه رسمی یا سخنگوی تاییدشده دیده نمی‌شود.")
                if (timeHits > 0) {
                    reasons.add("استفاده از قیدهای زمانی قطعی و هیجانی (مثل «امشب» یا «فردا») بدون مدرک، الگوی رایج شایعه‌سازی و عملیات روانی است.")
                }
            } else if (!hasVerifiedOfficialDomain) {
                score = maxOf(score, 45)
                reasons.add("موضوع حساس و بحرانی است؛ هرچند اشاره‌ای به منبع در متن شده، اما لینک رسمی قابل راستی‌آزمایی ضمیمه نشده است.")
            }
        }

        // 5. Emotional / Manipulative Framing & Panic Triggers
        val manipulationTriggers = listOf(
            "همین الان بفرستید" to "فشار مستقیم برای بازنشر فوری («همین الان بفرستید»)؛ شگرد اصلی گسترش شایعات.",
            "نشر دهید" to "درخواست اصرارآمیز برای بازنشر بدون فرصت بررسی و راستی‌آزمایی.",
            "تا حذف نشده" to "عبارت «تا حذف نشده» ترفندی روانی برای وادار کردن مخاطب به باور و ارسال عجولانه است.",
            "پاک میشه" to "ایجاد حس فوریت کاذب با ادعای حذف شدن خبر («پاک میشه»).",
            "پاک میشود" to "ایجاد حس فوریت کاذب با ادعای حذف شدن خبر («پاک می‌شود»).",
            "ما در برابر آنها" to "استفاده از دوگانه‌سازی و دوقطبی‌سازی احساسی برای تحریک تعصب به جای تحلیل.",
            "فوری" to "استفاده از برچسب «فوری» برای ایجاد اضطراب و کاهش دقت مخاطب.",
            "هشدار جدی" to "تیتر ترس‌آفرین («هشدار جدی») بدون پشتوانه کارشناسی یا رسمی.",
            "تضمینی" to "وعده «تضمینی» در مسائل مالی یا خبری معمولاً نشانه بزرگ‌نمایی یا فریب است.",
            "قطع یارانه" to "موج‌سواری روی دغدغه‌های معیشتی و نگرانی اقتصادی بدون استناد رسمی.",
            "خالی کردن حساب" to "دامن زدن به وحشت مالی و اقتصادی با ادعای تائیدنشده."
        )

        var manipulationHits = 0
        for ((trigger, reason) in manipulationTriggers) {
            if (normalized.contains(normalizePersian(trigger))) {
                manipulationHits++
                if (!reasons.contains(reason)) reasons.add(reason)
            }
        }
        if (manipulationHits > 0) {
            score += (manipulationHits * 15).coerceAtMost(40)
        }

        val exclamationCount = combinedText.count { it == '!' || it == '！' }
        val questionCluster = combinedText.contains("؟؟") || combinedText.contains("??")
        if (exclamationCount >= 3 || questionCluster) {
            score += 14
            reasons.add("تکرار زیاد علامت تعجب (!!!) یا سؤال (؟؟؟) نشانه لحن هیجانی و غیرحرفه‌ای است.")
        }

        // 6. Plain assertion without source or evidence MUST NOT be marked safe!
        val isSubstantiveText = normalizedTextOnly.length >= 12
        val isUnverifiedPlainAssertion = isSubstantiveText &&
            !hasSourceAttribution &&
            !hasVerifiedOfficialDomain &&
            !hasSuspiciousUrl &&
            phishingHits == 0 &&
            !isHighStakesCrisisClaim

        if (isUnverifiedPlainAssertion) {
            score = maxOf(score, 48)
            reasons.add("این متن یک ادعا یا خبر بدون ذکر منبع، لینک معتبر یا استناد رسمی است و به تنهایی قابل تأیید نیست.")
            reasons.add("نبود نشانه فیشینگ به معنای درست بودن خبر نیست؛ هر ادعای بدون منبع نیازمند راستی‌آزمایی است.")
        }

        // 7. Verified / Credible calm news handling
        if (hasSourceAttribution && phishingHits == 0 && !hasSuspiciousUrl && manipulationHits == 0 && !isHighStakesCrisisClaim) {
            score = if (hasVerifiedOfficialDomain && sourceHits >= 1) 12 else 22
            if (reasons.none { it.contains("منبع") || it.contains("رسمی") }) {
                reasons.add("متن دارای لحن متعادل و اشاره به نهاد یا منبع رسمی مشخص است.")
            }
            reasons.add("هیچ نشانه فیشینگ، لینک پرریسک یا درخواست بازنشر هیجانی در محتوا دیده نشد.")
        }

        // 8. Image attached in offline mode
        if (hasImage) {
            if (combinedText.isBlank()) {
                score = maxOf(score, 45)
                reasons.add("تصویر پیوست‌شده در حالت آفلاین بدون متن یا منبع است و باید با چک‌لیست ۳ مرحله‌ای بررسی شود.")
            } else {
                reasons.add("تصویر پیوست‌شده نیاز به بررسی چشمی و تطبیق منبع با چک‌لیست سه‌مرحله‌ای دارد.")
            }
        }

        // Guarantee 3 to 5 clear bullet points
        if (reasons.size < 3) {
            if (score >= 32) {
                if (reasons.none { it.contains("منبع") }) {
                    reasons.add("در محتوای بررسی‌شده، سند یا لینک رسمی و قابل اتکا برای تأیید ادعا ارائه نشده است.")
                }
                if (reasons.size < 3) {
                    reasons.add("پیش از باور کردن یا ارسال پیام به دیگران، موضوع را از حداقل دو خبرگزاری رسمی استعلام بگیرید.")
                }
                if (reasons.size < 3) {
                    reasons.add("از کلیک روی لینک‌های ناشناس یا تصمیم‌گیری هیجانی بر اساس پیام‌های دست‌به‌دست‌شده خودداری کنید.")
                }
            } else {
                reasons.add("الگوی لینک مشکوک، تهدید فوری یا کلمات فریبنده بانکی در این متن مشاهده نشد.")
                if (reasons.size < 3) {
                    reasons.add("با این حال، در اخبار مهم همیشه تاریخ انتشار و نام کامل رسانه مبدأ را کنترل کنید.")
                }
            }
        }

        val finalScore = score.coerceIn(5, 96)
        val status = when {
            finalScore >= 65 -> RiskStatus.DANGER
            finalScore >= 32 -> RiskStatus.SUSPICIOUS
            else -> RiskStatus.SAFE
        }

        val verdictTitle = when {
            phishingHits > 0 || hasSuspiciousUrl -> "هشدار فیشینگ و لینک کلاهبرداری"
            isHighStakesCrisisClaim && !hasSourceAttribution -> "تاییدنشده و فاقد منبع معتبر"
            status == RiskStatus.DANGER -> "احتمال بالای شایعه یا عملیات روانی"
            status == RiskStatus.SUSPICIOUS -> "فاقد منبع و نیازمند راستی‌آزمایی"
            else -> "محتوای دارای منبع مشخص و کم‌ریسک"
        }

        val recommendation = when {
            phishingHits > 0 || hasSuspiciousUrl ->
                "هرگز روی لینک این پیام کلیک نکنید و اطلاعات بانکی یا کد تایید خود را وارد نسازید. برای پیگیری امور قضایی یا بانکی، نشانی رسمی را خودتان در مرورگر تایپ کنید."
            isHighStakesCrisisClaim && !hasSourceAttribution ->
                "این ادعا هیچ منبع قابل راستی‌آزمایی ندارد. تا زمان انتشار خبر در خبرگزاری‌های رسمی و معتبر (مانند ایرنا، ایسنا یا صداوسیما)، آن را باور نکنید و برای دیگران فوروارد نفرستید."
            status == RiskStatus.DANGER ->
                "احتمال شایعه یا دستکاری روانی در این پیام بالاست. بدون بررسی چندمنبعی آن را بازنشر ندهید و بر اساس آن تصمیم عجولانه نگیرید."
            status == RiskStatus.SUSPICIOUS ->
                "این پیام فاقد سند کافی برای تأیید است. پیش از اشتراک‌گذاری در گروه‌های خانوادگی، موضوع را در وب‌سایت نهاد مسئول یا رسانه‌های رسمی جستجو کنید."
            else ->
                "محتوای بررسی‌شده نشانه فریب یا خطر فوری ندارد و به منبع رسمی استناد کرده است. با این حال همواره به تاریخ دقیق خبر و اصالت دامنه توجه داشته باشید."
        }

        return AnalysisResult(
            riskScore = finalScore,
            status = status,
            verdictTitle = verdictTitle,
            reasons = reasons.distinct().take(5),
            recommendation = recommendation,
            source = AnalysisSource.OFFLINE_HEURISTIC,
            hasImageChecklist = hasImage
        )
    }

    private fun extractUrls(text: String): List<String> {
        val regex = Regex("""(?i)\b((?:https?://|www\.)[^\s<>]+|[a-z0-9.-]+\.(?:ir|com|org|net|xyz|top|tk|cc|pw|ml|ga|cf|vip|click|info|io)(?:/[^\s<>]*)?)""")
        return regex.findAll(text).map { it.value.trimEnd('.', ',', '،', ')', ']') }.toList()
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
