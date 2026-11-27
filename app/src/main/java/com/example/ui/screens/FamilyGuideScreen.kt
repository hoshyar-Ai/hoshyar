package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EducationalContent
import com.example.data.UserProgressSnapshot
import com.example.ui.SmartShieldUiState
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmberSuspicious
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrustBlue

@Composable
fun FamilyGuideScreen(
    uiState: SmartShieldUiState,
    progress: UserProgressSnapshot,
    onToggleChecklistQuestion: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onToggleParentTopic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val checklistQuestions = EducationalContent.familyChecklistQuestions
    val checkedCount = checklistQuestions.count { it.id in progress.checkedFamilyQuestions }

    val (statusBannerText, statusColor) = when (checkedCount) {
        0 -> "هنوز عجله نکن؛ اول تیک‌ها را بزن تا مطمئن شوی" to AmberSuspicious
        1, 2 -> "شروع خوبیه! بقیه سوال‌ها را هم قبل از ارسال مرور کن" to SkyAccent
        3, 4 -> "خیلی نزدیک شدی؛ فقط یک قدم تا اطمینان بیشتر" to TrustBlue
        else -> "عالی! حالا با خیال راحت‌تر تصمیم بگیر" to EmeraldSafe
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateBlue,
                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldSafe.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FamilyRestroom,
                            contentDescription = null,
                            tint = EmeraldSafe,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "راهنمای فوری خانواده‌ها",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "چک‌لیست پیش از بازنشر، گفت‌وگوی صمیمی با نوجوانان و اقدام سریع در لحظه‌های اضطراری",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Section 1: Interactive 5-Question Pre-Share Checklist
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateBlue,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_preshare_checklist")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FactCheck,
                            contentDescription = null,
                            tint = SkyAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "قبل از بازنشر، این ۵ سوال را بپرس",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${toPersianDigits(checkedCount)} از ۵",
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Dynamic Status Message Banner
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checklist_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (checkedCount == 5) Icons.Filled.CheckCircle else Icons.Filled.Shield,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = statusBannerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    checklistQuestions.forEachIndexed { index, item ->
                        val isChecked = item.id in progress.checkedFamilyQuestions
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isChecked) EmeraldSafe.copy(alpha = 0.14f) else DeepNavy.copy(alpha = 0.72f),
                            border = BorderStroke(
                                1.dp,
                                if (isChecked) EmeraldSafe.copy(alpha = 0.5f) else SlateBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleChecklistQuestion(item.id) }
                                .testTag("family_question_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { onToggleChecklistQuestion(item.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldSafe,
                                        uncheckedColor = TextSecondary,
                                        checkmarkColor = DeepNavy
                                    )
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 8.dp, end = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${toPersianDigits(index + 1)}. ${item.question}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isChecked) EmeraldSafe else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.helperTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onResetChecklist,
                        enabled = checkedCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (checkedCount > 0) SkyAccent.copy(alpha = 0.5f) else SlateBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SkyAccent,
                            disabledContentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reset_family_checklist")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "پاک کردن تیک‌ها / شروع مجدد",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Section 2: Parent-Teen Conversation Guide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        tint = SkyAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "راهنمای گفت‌وگوی صمیمی با نوجوانان",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                EducationalContent.parentGuideTopics.forEach { topic ->
                    val expanded = topic.id in uiState.expandedParentTopicIds
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SlateBlue,
                        border = BorderStroke(
                            1.dp,
                            if (expanded) SkyAccent.copy(alpha = 0.5f) else SlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_topic_${topic.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleParentTopic(topic.id) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SkyAccent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = topic.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SkyAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (expanded) "بستن" else "باز کردن",
                                    tint = TextSecondary
                                )
                            }

                            Text(
                                text = topic.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            AnimatedVisibility(
                                visible = expanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DeepNavy.copy(alpha = 0.72f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    topic.actionableTips.forEach { tip ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 7.dp)
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldSafe)
                                            )
                                            Text(
                                                text = tip,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Quick Emergency Action Box (4 Clear Steps)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CrimsonDanger.copy(alpha = 0.12f),
                border = BorderStroke(1.5.dp, CrimsonDanger.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emergency_action_box")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonDanger.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = CrimsonDanger,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اقدامات فوری در لحظه‌های مشکوک یا اضطراری",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonDanger,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "هنگام کلیک روی لینک فیشینگ، پیامک مشکوک یا احتمال هک، این ۴ قدم را سریع انجام دهید:",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    EducationalContent.emergencySteps.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, CrimsonDanger.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonDanger),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = toPersianDigits(step.number),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = step.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateBlue,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneInTalk,
                                contentDescription = null,
                                tint = SkyAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "مرکز فوریت‌های سایبری پلیس فتا: شماره ۰۹۶۳۸۰ (پاسخگویی شبانه‌روزی)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
