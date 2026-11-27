package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.EducationalContent
import com.example.data.UserProgressSnapshot
import com.example.model.QuizQuestionType
import com.example.ui.SmartShieldUiState
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmberSuspicious
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrustBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    uiState: SmartShieldUiState,
    progress: UserProgressSnapshot,
    onSelectOption: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onStartNewRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val roundQuestions = uiState.activeChallengeRound
    val totalInRound = roundQuestions.size.coerceAtLeast(1)
    val currentQuestion = roundQuestions.getOrNull(uiState.quizCurrentIndex)
    val maxRoundScore = totalInRound * 20
    val bankSize = EducationalContent.quizQuestionBank.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dynamic Score, Pool Progress & Badges Header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateBlue,
                border = BorderStroke(1.dp, AmberSuspicious.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AmberSuspicious.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = AmberSuspicious,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "چالش و تمرین پویا",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "بانک ${toPersianDigits(bankSize)} سناریو بدون تکرار • امتیاز کل: ${toPersianDigits(progress.totalQuizScore)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = toPersianDigits(uiState.quizCurrentScore),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSafe,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "امتیاز این دور",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // Badges + Quick Fresh Round trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EducationalContent.allBadges.forEach { (badgeTitle, _) ->
                                val unlocked = badgeTitle in progress.unlockedBadges
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (unlocked) AmberSuspicious.copy(alpha = 0.18f) else DeepNavy,
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) AmberSuspicious else SlateBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = if (unlocked) AmberSuspicious else TextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = badgeTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) AmberSuspicious else TextSecondary,
                                            fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onStartNewRound,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SkyAccent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("start_new_challenge_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "شروع چالش جدید (۵ سناریوی تازه)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (uiState.quizIsFinished || currentQuestion == null) {
                // Celebratory Certificate Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SlateBlue,
                    border = BorderStroke(1.5.dp, EmeraldSafe.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_certificate_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(EmeraldSafe.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = "گواهینامه شهروند هوشیار سایبری",
                                tint = EmeraldSafe,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldSafe.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = EmeraldSafe,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "پایان دور چالش",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSafe,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "گواهینامه شهروند هوشیار سایبری",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "شما به ${toPersianDigits(uiState.quizCorrectCount)} سناریو از ${toPersianDigits(totalInRound)} پاسخ درست دادید و ${toPersianDigits(uiState.quizCurrentScore)} از ${toPersianDigits(maxRoundScore)} امتیاز این دور را گرفتید.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "نشان‌های فعال‌شده شما",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SkyAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (progress.unlockedBadges.isEmpty()) {
                                    Text(
                                        text = "با کسب ۴۰ امتیاز، اولین نشان کارآگاهی خود را آزاد کنید!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        progress.unlockedBadges.forEach { badge ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = AmberSuspicious.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, AmberSuspicious.copy(alpha = 0.5f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Shield,
                                                        contentDescription = null,
                                                        tint = AmberSuspicious,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = badge,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = AmberSuspicious,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onStartNewRound,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TrustBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("restart_quiz_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "شروع چالش جدید (سوالات تازه)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Active Scenario Card (supports both REAL_OR_FAKE & IDENTIFY_TECHNIQUE)
                val selectedOptionId = uiState.quizSelectedOptionId
                val answered = selectedOptionId != null
                val isCorrect = answered && selectedOptionId == currentQuestion.correctOptionId
                val correctOptionLabel = currentQuestion.options
                    .firstOrNull { it.id == currentQuestion.correctOptionId }
                    ?.label
                    .orEmpty()

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SlateBlue,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_question_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (currentQuestion.type == QuizQuestionType.IDENTIFY_TECHNIQUE) {
                                    AmberSuspicious.copy(alpha = 0.16f)
                                } else {
                                    TrustBlue.copy(alpha = 0.2f)
                                }
                            ) {
                                Text(
                                    text = currentQuestion.scenarioType,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (currentQuestion.type == QuizQuestionType.IDENTIFY_TECHNIQUE) {
                                        AmberSuspicious
                                    } else {
                                        SkyAccent
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "پرسش ${toPersianDigits(uiState.quizCurrentIndex + 1)} از ${toPersianDigits(totalInRound)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (uiState.quizCurrentIndex + 1).toFloat() / totalInRound },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = TrustBlue,
                            trackColor = DeepNavy
                        )

                        Text(
                            text = currentQuestion.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, SlateElevated),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentQuestion.sampleContent,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                currentQuestion.highlightCodeOrUrl?.let { urlOrCode ->
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = SlateElevated,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = urlOrCode,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SkyAccent,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Render Type A (2 side-by-side buttons) or Type B (clean vertical multiple-choice options)
                        if (currentQuestion.type == QuizQuestionType.REAL_OR_FAKE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                currentQuestion.options.forEach { option ->
                                    val isRealBtn = option.id == "real"
                                    val baseColor = if (isRealBtn) EmeraldSafe else CrimsonDanger
                                    val isSelected = selectedOptionId == option.id
                                    val isThisCorrect = answered && option.id == currentQuestion.correctOptionId

                                    val borderColor = when {
                                        !answered -> baseColor
                                        isThisCorrect -> EmeraldSafe
                                        isSelected -> CrimsonDanger
                                        else -> SlateBorder
                                    }
                                    val bgColor = when {
                                        !answered -> baseColor.copy(alpha = 0.16f)
                                        isThisCorrect -> EmeraldSafe.copy(alpha = 0.24f)
                                        isSelected -> CrimsonDanger.copy(alpha = 0.24f)
                                        else -> SlateElevated
                                    }
                                    val contentColor = when {
                                        !answered -> baseColor
                                        isThisCorrect -> EmeraldSafe
                                        isSelected -> CrimsonDanger
                                        else -> TextSecondary
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgColor,
                                        border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !answered) { onSelectOption(option.id) }
                                            .testTag("quiz_option_${option.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isRealBtn) Icons.Filled.CheckCircle else Icons.Filled.Dangerous,
                                                contentDescription = null,
                                                tint = contentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = contentColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Type B: Multiple-choice technique identification
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                currentQuestion.options.forEach { option ->
                                    val isSelected = selectedOptionId == option.id
                                    val isThisCorrect = answered && option.id == currentQuestion.correctOptionId

                                    val borderColor = when {
                                        !answered -> SlateBorder
                                        isThisCorrect -> EmeraldSafe
                                        isSelected -> CrimsonDanger
                                        else -> SlateBorder.copy(alpha = 0.5f)
                                    }
                                    val bgColor = when {
                                        !answered -> DeepNavy.copy(alpha = 0.72f)
                                        isThisCorrect -> EmeraldSafe.copy(alpha = 0.18f)
                                        isSelected -> CrimsonDanger.copy(alpha = 0.18f)
                                        else -> DeepNavy.copy(alpha = 0.45f)
                                    }
                                    val iconVector = when {
                                        !answered -> Icons.Filled.RadioButtonUnchecked
                                        isThisCorrect -> Icons.Filled.CheckCircle
                                        isSelected -> Icons.Filled.Dangerous
                                        else -> Icons.Filled.RadioButtonUnchecked
                                    }
                                    val iconTint = when {
                                        !answered -> SkyAccent
                                        isThisCorrect -> EmeraldSafe
                                        isSelected -> CrimsonDanger
                                        else -> TextSecondary
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgColor,
                                        border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !answered) { onSelectOption(option.id) }
                                            .testTag("quiz_option_${option.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = iconVector,
                                                contentDescription = null,
                                                tint = iconTint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (!answered || isThisCorrect || isSelected) TextPrimary else TextSecondary,
                                                fontWeight = if (isThisCorrect || isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Immediate Educational Feedback Card
                        AnimatedVisibility(
                            visible = answered,
                            enter = fadeIn() + expandVertically()
                        ) {
                            val feedbackColor = if (isCorrect) EmeraldSafe else CrimsonDanger
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = feedbackColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_feedback_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isCorrect) {
                                                "آفرین! کاملاً درست تشخیص دادید (+۲۰ امتیاز)"
                                            } else {
                                                "پاسخ درست: «$correctOptionLabel»"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = feedbackColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = currentQuestion.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }

                                Button(
                                    onClick = onNextQuestion,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TrustBlue,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("next_question_button")
                                ) {
                                    Text(
                                        text = if (uiState.quizCurrentIndex < totalInRound - 1) {
                                            "سوال بعدی"
                                        } else {
                                            "مشاهده گواهینامه و نتیجه دور"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
