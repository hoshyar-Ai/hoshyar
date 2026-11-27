package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RemoveModerator
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EducationalContent
import com.example.data.UserProgressSnapshot
import com.example.model.LearningLesson
import com.example.model.LessonIconType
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

@Composable
fun LearnScreen(
    uiState: SmartShieldUiState,
    progress: UserProgressSnapshot,
    onToggleBookmarkedFilter: (Boolean) -> Unit,
    onToggleExpandLesson: (String) -> Unit,
    onToggleReadLesson: (String) -> Unit,
    onToggleBookmarkLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allLessons = EducationalContent.lessons
    val readCount = allLessons.count { it.id in progress.readLessonIds }
    val totalCount = allLessons.size
    val progressRatio = if (totalCount > 0) readCount.toFloat() / totalCount else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "learn_progress"
    )

    val displayedLessons = if (uiState.showBookmarkedLessonsOnly) {
        allLessons.filter { it.id in progress.bookmarkedLessonIds }
    } else {
        allLessons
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reading Progress Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateBlue,
                border = BorderStroke(1.dp, TrustBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("learn_progress_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    .background(SkyAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = SkyAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "آموزش سریع سواد رسانه‌ای و شناختی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${toPersianDigits(readCount)} از ${toPersianDigits(totalCount)} کارت مطالعه شده • ۳۰ ثانیه‌ای",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (readCount == totalCount) EmeraldSafe.copy(alpha = 0.16f) else DeepNavy,
                            border = BorderStroke(
                                1.dp,
                                if (readCount == totalCount) EmeraldSafe.copy(alpha = 0.5f) else SlateBorder
                            )
                        ) {
                            Text(
                                text = "${toPersianDigits((progressRatio * 100).toInt())}٪",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (readCount == totalCount) EmeraldSafe else SkyAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (readCount == totalCount) EmeraldSafe else SkyAccent,
                        trackColor = DeepNavy
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !uiState.showBookmarkedLessonsOnly,
                            onClick = { onToggleBookmarkedFilter(false) },
                            label = {
                                Text("همه کارت‌ها (${toPersianDigits(totalCount)})")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TrustBlue,
                                selectedLabelColor = Color.White,
                                containerColor = DeepNavy,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("filter_all_lessons")
                        )
                        FilterChip(
                            selected = uiState.showBookmarkedLessonsOnly,
                            onClick = { onToggleBookmarkedFilter(true) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text("نشانه‌گذاری‌ها (${toPersianDigits(progress.bookmarkedLessonIds.size)})")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSuspicious.copy(alpha = 0.25f),
                                selectedLabelColor = AmberSuspicious,
                                selectedLeadingIconColor = AmberSuspicious,
                                containerColor = DeepNavy,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("filter_bookmarked_lessons")
                        )
                    }
                }
            }

            if (displayedLessons.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SlateBlue,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = AmberSuspicious,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "هنوز کارتی نشانه‌گذاری نشده است",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "برای مرور سریع کارت‌های مهم، روی آیکون نشانک بزنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                displayedLessons.forEachIndexed { index, lesson ->
                    MicroLessonCard(
                        indexNumber = index + 1,
                        lesson = lesson,
                        isRead = lesson.id in progress.readLessonIds,
                        isBookmarked = lesson.id in progress.bookmarkedLessonIds,
                        isExpanded = lesson.id in uiState.expandedLessonIds,
                        onToggleExpand = { onToggleExpandLesson(lesson.id) },
                        onToggleRead = { onToggleReadLesson(lesson.id) },
                        onToggleBookmark = { onToggleBookmarkLesson(lesson.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MicroLessonCard(
    indexNumber: Int,
    lesson: LearningLesson,
    isRead: Boolean,
    isBookmarked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val (icon, accentColor) = lessonVisual(lesson.iconType)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateBlue,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRead) EmeraldSafe.copy(alpha = 0.5f) else SlateBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${toPersianDigits(indexNumber)}. ${lesson.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (isRead) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "مطالعه شده",
                                tint = EmeraldSafe,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "بستن کارت" else "باز کردن کارت",
                    tint = TextSecondary
                )
            }

            // Strict 3-Part Micro-Format Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Part 1: 1-line real example
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepNavy.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatQuote,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "مثال واقعی:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lesson.realExample,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Part 2: Short explanation (1-2 crisp sentences)
                    Text(
                        text = lesson.shortExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

                    // Part 3: Compact Callout Box "چطور گول نخوریم؟"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSafe.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = EmeraldSafe,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "چطور گول نخوریم؟",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSafe,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lesson.howToAvoid,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Action row: Mark as Read + Bookmark
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isRead) EmeraldSafe.copy(alpha = 0.16f) else SlateElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isRead) EmeraldSafe.copy(alpha = 0.5f) else SlateBorder
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleRead() }
                                .testTag("toggle_read_${lesson.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRead) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isRead) EmeraldSafe else TextSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (isRead) "مطالعه شد" else "علامت‌گذاری مطالعه",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isRead) EmeraldSafe else TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("toggle_bookmark_${lesson.id}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isBookmarked) "حذف نشانه‌گذاری" else "نشانه‌گذاری درس",
                                tint = if (isBookmarked) AmberSuspicious else TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun lessonVisual(type: LessonIconType): Pair<ImageVector, Color> = when (type) {
    LessonIconType.PHISHING_SMS -> Icons.Filled.Phishing to CrimsonDanger
    LessonIconType.CLICKBAIT -> Icons.Filled.Campaign to AmberSuspicious
    LessonIconType.DEEPFAKE_AI -> Icons.Filled.FaceRetouchingNatural to SkyAccent
    LessonIconType.CONFIRMATION_BIAS -> Icons.Filled.VerifiedUser to AmberSuspicious
    LessonIconType.ECHO_CHAMBER -> Icons.Filled.BubbleChart to TrustBlue
    LessonIconType.COGNITIVE_WARFARE -> Icons.Filled.Psychology to SkyAccent
    LessonIconType.PSYOPS -> Icons.Filled.RecordVoiceOver to CrimsonDanger
    LessonIconType.POLARIZATION -> Icons.Filled.CompareArrows to AmberSuspicious
    LessonIconType.DISTRUST -> Icons.Filled.RemoveModerator to CrimsonDanger
    LessonIconType.ECONOMIC_FEAR -> Icons.Filled.AccountBalance to AmberSuspicious
    LessonIconType.TWO_FACTOR_SECURITY -> Icons.Filled.Lock to EmeraldSafe
    LessonIconType.SOURCE_VERIFICATION -> Icons.Filled.FactCheck to EmeraldSafe
}
