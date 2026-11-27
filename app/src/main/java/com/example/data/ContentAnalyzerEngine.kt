package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.model.AnalysisResult
import com.example.model.AnalysisSource
import com.example.model.RiskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class ContentAnalyzerEngine(
    private val context: Context,
    private val networkMonitor: NetworkMonitor
) {
    private val aiTimeoutMs = 3500L

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(3500, TimeUnit.MILLISECONDS)
        .readTimeout(3500, TimeUnit.MILLISECONDS)
        .writeTimeout(3500, TimeUnit.MILLISECONDS)
        .callTimeout(3500, TimeUnit.MILLISECONDS)
        .build()

    fun analyzeInstantLocal(
        text: String,
        url: String,
        imageUri: Uri?
    ): AnalysisResult = OfflineHeuristicAnalyzer.analyze(
        text = text.trim(),
        url = url.trim(),
        hasImage = imageUri != null
    )

    suspend fun tryAiRefinement(
        text: String,
        url: String,
        imageUri: Uri?,
        localBaseline: AnalysisResult
    ): AnalysisResult? = withContext(Dispatchers.IO) {
        val internalKey = readBuildConfigString("INTERNAL_AI_API_KEY")
        val internalEndpoint = readBuildConfigString("INTERNAL_AI_ENDPOINT")

        if ((internalKey.isBlank() && internalEndpoint.isBlank()) || !networkMonitor.isCurrentlyOnline()) {
            return@withContext null
        }

        val targetEndpoint = internalEndpoint.ifBlank { "https://api.openai.com/v1/chat/completions" }
        val cleanText = text.trim()
        val cleanUrl = url.trim()

        // Strict 3.5-second abortable timeout (Android OkHttp equivalent of AbortController)
        val aiResult = withTimeoutOrNull(aiTimeoutMs) {
            runCatching {
                callInternalAi(
                    endpoint = targetEndpoint,
                    apiKey = internalKey,
                    text = cleanText,
                    url = cleanUrl,
                    imageUri = imageUri
                )
            }.getOrNull()
        } ?: return@withContext null

        OfflineHeuristicAnalyzer.applyStrictVerificationGuard(
            aiResult = aiResult,
            localBaseline = localBaseline
        )
    }

    suspend fun analyze(
        text: String,
        url: String,
        imageUri: Uri?
    ): AnalysisResult {
        val localResult = analyzeInstantLocal(text, url, imageUri)
        return tryAiRefinement(text, url, imageUri, localResult) ?: localResult
    }

    private suspend fun callInternalAi(
        endpoint: String,
        apiKey: String,
        text: String,
        url: String,
        imageUri: Uri?
    ): AnalysisResult? {
        val systemPrompt = """
            تو دستیار سخت‌گیر و تخصصی سواد رسانه‌ای و راستی‌آزمایی در اپلیکیشن «سپر هوشیار» هستی.
            قوانین حیاتی راستی‌آزمایی:
            ۱. هرگز یک ادعای فوری، نظامی، جنگی، امنیتی، سیاسی یا بحران اقتصادی (مانند «آمریکا امشب به ایران حمله می‌کند») را بدون وجود منبع معتبر و قابل راستی‌آزمایی در متن ورودی، «safe» یا درست اعلام نکن.
            ۲. یک ادعای ساده بدون مدرک و منبع هرگز حقیقت تاییدشده نیست. اگر متن یک ادعای بحرانی یا حمله بدون منبع است، riskScore را بالا (بین ۷۰ تا ۹۲) و status را "suspicious" یا "danger" قرار بده، در reasons دقیقاً توضیح بده که هیچ منبع یا سند معتبری در متن وجود ندارد و توصیه کن فقط از خبرگزاری‌های رسمی استعلام بگیرند و بازنشر نکنند.
            ۳. فقط زمانی status را "safe" قرار بده که محتوا دارای منبع معتبر مشخص، لینک رسمی (مانند .gov.ir یا خبرگزاری‌های شناخته‌شده) و فاقد ترفند فیشینگ یا هیجان‌سازی باشد.
            ۴. فیشینگ، لینک‌های .xyz/.top/.tk/.cc/.pw/.click، کوتاه‌کننده‌های لینک و دستکاری احساسی/عملیات روانی و دوقطبی‌سازی را با دقت شناسایی کن.

            پاسخ را فقط به صورت یک JSON معتبر و به زبان فارسی روان برگردان:
            {
              "riskScore": number (0 تا 100),
              "status": "safe" | "suspicious" | "danger",
              "verdictLabel": "عنوان کوتاه وضعیت به فارسی (مثلاً تاییدنشده و فاقد منبع معتبر)",
              "detectedTechniques": ["برچسب‌های تکنیک مثل عدم ذکر منبع معتبر، فوریت کاذب، دوقطبی‌سازی، تضعیف مرجعیت، احتمال فیشینگ"],
              "reasons": ["۳ تا ۵ دلیل شفاف به فارسی"],
              "recommendation": "توصیه عملی و دقیق برای اقدام بعدی کاربر"
            }
        """.trimIndent()

        val userPromptBuilder = StringBuilder()
        if (text.isNotBlank()) {
            userPromptBuilder.append("متن محتوا:\n").append(text).append("\n\n")
        }
        if (url.isNotBlank()) {
            userPromptBuilder.append("لینک ضمیمه‌شده:\n").append(url).append("\n\n")
        }
        if (imageUri != null) {
            userPromptBuilder.append("کاربر یک تصویر نیز برای راستی‌آزمایی پیوست کرده است. نشانه‌های دستکاری بصری یا کلاهبرداری متنی درون تصویر را نیز بررسی کن.")
        }

        val userContent: Any = if (imageUri != null) {
            val base64 = encodeImageToBase64(imageUri)
            if (base64 != null) {
                JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "text")
                        put("text", userPromptBuilder.toString().ifBlank { "این تصویر را از نظر اصالت یا دستکاری بررسی کن." })
                    })
                    put(JSONObject().apply {
                        put("type", "image_url")
                        put("image_url", JSONObject().apply {
                            put("url", "data:image/jpeg;base64,$base64")
                        })
                    })
                }
            } else {
                userPromptBuilder.toString()
            }
        } else {
            userPromptBuilder.toString()
        }

        val payload = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put("temperature", 0.2)
            put("response_format", JSONObject().apply { put("type", "json_object") })
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userContent)
                })
            })
        }

        val requestBuilder = Request.Builder()
            .url(endpoint)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))

        if (apiKey.isNotBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $apiKey")
        }

        val call = httpClient.newCall(requestBuilder.build())
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                call.cancel()
            }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resume(null)
                }

                override fun onResponse(call: Call, response: Response) {
                    val parsed = response.use { res ->
                        if (!res.isSuccessful) return@use null
                        val bodyString = res.body?.string() ?: return@use null
                        parseStructuredResponse(bodyString, imageUri != null)
                    }
                    if (continuation.isActive) continuation.resume(parsed)
                }
            })
        }
    }

    private fun parseStructuredResponse(bodyString: String, hasImage: Boolean): AnalysisResult? {
        return runCatching {
            val root = JSONObject(bodyString)
            val content = if (root.has("choices")) {
                root.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
            } else {
                bodyString
            }

            val resultJson = JSONObject(content)
            val score = resultJson.optInt("riskScore", 65).coerceIn(0, 100)
            val statusStr = resultJson.optString("status", "suspicious").lowercase()
            val status = when (statusStr) {
                "safe" -> RiskStatus.SAFE
                "danger" -> RiskStatus.DANGER
                else -> RiskStatus.SUSPICIOUS
            }

            val verdictLabel = resultJson.optString("verdictLabel")
                .ifBlank { resultJson.optString("verdictTitle") }
                .trim()
                .ifEmpty {
                    when (status) {
                        RiskStatus.SAFE -> "دارای شاخص‌های معتبر و قابل‌بررسی"
                        RiskStatus.SUSPICIOUS -> "فاقد منبع و نیازمند راستی‌آزمایی"
                        RiskStatus.DANGER -> "احتمال بالای شایعه یا عملیات روانی"
                    }
                }

            val techniquesJson = resultJson.optJSONArray("detectedTechniques")
            val detectedTechniques = buildList {
                if (techniquesJson != null) {
                    for (i in 0 until techniquesJson.length()) {
                        val tag = techniquesJson.optString(i).trim()
                        if (tag.isNotEmpty()) add(tag)
                    }
                }
            }.take(5)

            val reasonsJson = resultJson.optJSONArray("reasons")
            val reasons = buildList {
                if (reasonsJson != null) {
                    for (i in 0 until reasonsJson.length()) {
                        val item = reasonsJson.optString(i).trim()
                        if (item.isNotEmpty()) add(item)
                    }
                }
            }.ifEmpty {
                listOf("تحلیل محتوا بر اساس معیارهای راستی‌آزمایی و امنیت سایبری انجام شد.")
            }

            val recommendation = resultJson.optString("recommendation")
                .trim()
                .ifEmpty { "پیش از اعتماد یا بازنشر محتوا، صحت آن را از خبرگزاری‌ها و مراجع رسمی بررسی کنید." }

            AnalysisResult(
                riskScore = score,
                status = status,
                verdictLabel = verdictLabel,
                detectedTechniques = detectedTechniques,
                reasons = reasons.take(5),
                recommendation = recommendation,
                source = AnalysisSource.ONLINE_AI,
                hasImageChecklist = hasImage
            )
        }.getOrNull()
    }

    private fun encodeImageToBase64(uri: Uri): String? {
        return runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = input.use { BitmapFactory.decodeStream(it) } ?: return null
            val maxDim = 768
            val scale = minOf(
                maxDim.toFloat() / original.width.coerceAtLeast(1),
                maxDim.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }
            val stream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, stream)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun readBuildConfigString(fieldName: String): String {
        return runCatching {
            (BuildConfig::class.java.getField(fieldName).get(null) as? String)?.trim().orEmpty()
        }.getOrDefault("")
    }
}
