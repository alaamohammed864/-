package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.EmptyStateView
import com.example.core.designsystem.HeaderCircleAction
import com.example.core.designsystem.RoundedSectionCard
import com.example.core.designsystem.TealCurvedHeader
import com.example.domain.model.GradingStatus
import com.example.domain.model.LeaderboardEntry
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.ErrorBorder
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorSurface
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.SilverMedal
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSurface
import com.example.ui.theme.TealHeader
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningSurface

@Composable
fun ResultsScreen(
    uiState: MainUiState,
    onOpenAnalytics: () -> Unit,
    onStartNewQuiz: () -> Unit,
    onStartMistakeReview: () -> Unit,
    onExplainQuestionWithAi: (subjectCode: String, questionText: String) -> Unit,
) {
    val last = uiState.lastQuizSummary
    val history = uiState.quizResults

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TealCurvedHeader(
            title = "النتائج ومراجعة الأخطاء",
            subtitle = "سجل الدرجات والحلول النموذجية",
            trailingActions = {
                HeaderCircleAction(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = "تحليل المستوى",
                    testTag = "results_open_analytics_button",
                    onClick = onOpenAnalytics,
                )
            },
        )

        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (last != null) {
                item {
                    RoundedSectionCard(
                        containerColor = TealSoft.copy(alpha = 0.65f),
                        modifier = Modifier.testTag("last_result_card"),
                    ) {
                        Text("نتيجة آخر اختبار", style = MaterialTheme.typography.titleMedium, color = TealPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(last.titleAr, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${last.scorePercent}%",
                                style = MaterialTheme.typography.displaySmall,
                                color = if (last.scorePercent >= 50) SuccessEmerald else ErrorCoral,
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text("صحيحة: ${last.correctCount} • خاطئة: ${last.wrongCount}")
                                val mins = last.durationSeconds / 60
                                val secs = last.durationSeconds % 60
                                Text("المدة: $mins د $secs ث", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+${last.pointsEarned} نقطة ترتيب", color = TealPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (last.humanReviewPendingCount > 0) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = WarningSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, WarningBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    "تنبيه: يتضمن الاختبار ${last.humanReviewPendingCount} سؤالاً مقالياً/مسألة خاضعة لمعايير التصحيح وتستلزم مراجعة بشرية للدرجة الرسمية.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarningAmber,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onStartNewQuiz,
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("اختبار جديد")
                            }
                            if (last.wrongCount > 0 || uiState.wrongQuestionsCount > 0) {
                                OutlinedButton(
                                    onClick = onStartMistakeReview,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("results_review_mistakes_btn"),
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("مراجعة الأخطاء")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onOpenAnalytics,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("تحليل الأداء")
                                }
                            }
                        }
                    }
                }

                // Detailed Answer & Solution Breakdown
                if (last.records.isNotEmpty()) {
                    item {
                        Text("مراجعة الأسئلة والحلول (${last.records.size})", style = MaterialTheme.typography.titleLarge)
                    }
                    items(last.records, key = { it.question.id }) { rec ->
                        val isAuto = rec.gradingStatus == GradingStatus.AUTO_GRADED
                        RoundedSectionCard(
                            borderColor = if (rec.isCorrect) SuccessEmerald.copy(alpha = 0.5f) else ErrorBorder,
                            containerColor = if (rec.isCorrect) MaterialTheme.colorScheme.surface else ErrorSurface.copy(alpha = 0.5f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = if (rec.isCorrect) SuccessSurface else ErrorSurface,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        if (rec.isCorrect) "إجابة صحيحة ✓" else if (isAuto) "تحتاج مراجعة ✗" else rec.gradingStatus.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rec.isCorrect) SuccessEmerald else ErrorCoral,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text("${rec.marksEarned}/${rec.maxMarks} درجة", style = MaterialTheme.typography.labelMedium, color = TealPrimary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(rec.question.questionTextAr, style = MaterialTheme.typography.titleSmall)
                            if (rec.writtenAnswerAr.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text("إجابتك: ${rec.writtenAnswerAr}", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "الإجابة النموذجية: ${rec.question.modelAnswerAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onExplainQuestionWithAi(rec.question.subjectCode, rec.question.questionTextAr) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("اشرح بالمساعد الذكي", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Text("سجل النتائج المحفوظة (${history.size})", style = MaterialTheme.typography.titleLarge)
            }

            if (history.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "لا توجد نتائج مسجلة بعد",
                        description = "ابدأ باختيار مادة من صفحة الاختبارات لتحفظ نتائجك هنا.",
                        actionLabel = "الانتقال للاختبارات",
                        onAction = onStartNewQuiz,
                    )
                }
            } else {
                items(history, key = { it.id }) { item ->
                    RoundedSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.titleAr, style = MaterialTheme.typography.titleMedium)
                                val timeSuffix = if (item.durationSeconds > 0) " • ${item.durationSeconds / 60}د ${item.durationSeconds % 60}ث" else ""
                                Text(
                                    "${item.subjectAr} • ${item.correctCount}/${item.totalQuestions} صحيح$timeSuffix • +${item.pointsEarned} نقطة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                color = if (item.scorePercent >= 50) SuccessSurface else ErrorSurface,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    "${item.scorePercent}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (item.scorePercent >= 50) SuccessEmerald else ErrorCoral,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onStartWeakSubjectQuiz: (String) -> Unit,
    onStartMistakeReview: () -> Unit,
) {
    val report = remember(uiState.quizResults, uiState.questionAttempts, uiState.catalogState) {
        viewModel.studentAnalyticsReport()
    }
    val stats = remember(uiState.quizResults) { viewModel.quizStats() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TealCurvedHeader(
            title = "تحليل مستوى الطالب",
            subtitle = "نقاط الضعف • قياس التحسن • خطة المراجعة الذكية",
            onBackClick = onBack,
        )

        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Overall & Improvement Trend
            item {
                RoundedSectionCard(containerColor = TealSoft.copy(alpha = 0.55f)) {
                    Text("المؤشر العام للأداء والتحسن", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("متوسط الدرجات: ${report.overallAveragePercent}%", fontWeight = FontWeight.Bold)
                        val deltaSign = if (report.overallImprovementDelta >= 0) "+" else ""
                        Surface(
                            color = if (report.overallImprovementDelta >= 0) SuccessSurface else WarningSurface,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                "التحسن: $deltaSign${report.overallImprovementDelta}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (report.overallImprovementDelta >= 0) SuccessEmerald else WarningAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "الاختبارات: ${stats.totalQuizzes} • تصحيح آلي: ${report.totalAutoGradedAttempts} • مراجعة معايير/بشرية: ${report.pendingHumanReviewCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (report.overallAveragePercent / 100f).coerceIn(0.05f, 1f) },
                        color = TealPrimary,
                        trackColor = Color.White,
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                    )
                }
            }

            // Recurring Mistakes Analysis
            if (report.recurringMistakes.isNotEmpty()) {
                item {
                    RoundedSectionCard(
                        containerColor = ErrorSurface.copy(alpha = 0.55f),
                        borderColor = ErrorBorder,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(18.dp))
                                Text("الأخطاء المتكررة (${report.recurringMistakes.size})", style = MaterialTheme.typography.titleMedium, color = ErrorCoral)
                            }
                            Button(
                                onClick = onStartMistakeReview,
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("اختبار الأخطاء", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        report.recurringMistakes.take(4).forEach { mistake ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${mistake.subjectAr} — ${mistake.topicAr}", style = MaterialTheme.typography.labelLarge)
                                    Text(mistake.questionPreviewAr, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                }
                                Text("${mistake.wrongCount}×", style = MaterialTheme.typography.labelLarge, color = ErrorCoral)
                            }
                        }
                    }
                }
            }

            // Smart Study Plan
            if (report.studyPlan.isNotEmpty()) {
                item {
                    Text("خطة المراجعة الذكية المقترحة", style = MaterialTheme.typography.titleLarge)
                }
                items(report.studyPlan, key = { "${it.dayLabelAr}_${it.subjectCode}" }) { planItem ->
                    RoundedSectionCard(borderColor = TealPrimary.copy(alpha = 0.35f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                                Text("${planItem.dayLabelAr} • ${planItem.subjectAr}", style = MaterialTheme.typography.titleSmall, color = TealPrimary)
                            }
                            Surface(color = TealSoft, shape = RoundedCornerShape(8.dp)) {
                                Text("${planItem.durationMinutes} د • ${planItem.priorityLabelAr}", style = MaterialTheme.typography.labelSmall, color = TealPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(planItem.actionTitleAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${planItem.focusChapterAr} — ${planItem.rationaleAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { onStartWeakSubjectQuiz(planItem.subjectCode) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text("ابدأ هذه الجلسة", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            item {
                Text("تحليل مستوى كل مادة", style = MaterialTheme.typography.titleLarge)
            }

            items(report.subjectMasteries, key = { it.subjectCode }) { subj ->
                RoundedSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(subj.subjectNameAr, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (subj.improvementDeltaPercent != 0) {
                                val sign = if (subj.improvementDeltaPercent > 0) "+" else ""
                                Text(
                                    "$sign${subj.improvementDeltaPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (subj.improvementDeltaPercent > 0) SuccessEmerald else ErrorCoral,
                                )
                            }
                            Text(
                                text = if (subj.quizzesCount == 0) "لا اختبارات" else "${subj.averageScorePercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = TealPrimary,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (subj.averageScorePercent / 100f).coerceIn(0.04f, 1f) },
                        color = if (subj.averageScorePercent >= 75) SuccessEmerald else TealPrimary,
                        trackColor = TealSoft,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            subj.weakTopicsAr.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = { onStartWeakSubjectQuiz(subj.subjectCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("تدرّب", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onOpenPrivacySettings: () -> Unit = {},
) {
    var scopeIraqWide by remember { mutableStateOf(true) }
    val allEntries = remember(uiState.account, uiState.quizResults) { viewModel.leaderboard() }
    val entries = remember(allEntries, scopeIraqWide, uiState.account.governorateAr) {
        if (scopeIraqWide) {
            allEntries
        } else {
            allEntries.filter { it.governorateAr == uiState.account.governorateAr || it.isCurrentUser }
                .mapIndexed { idx, e -> e.copy(rank = idx + 1) }
        }
    }
    val top3 = entries.take(3)
    val rest = entries.drop(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TealCurvedHeader(
            title = "ترتيب الطلاب",
            subtitle = if (scopeIraqWide) "على مستوى العراق" else "محافظة ${uiState.account.governorateAr}",
            trailingActions = {
                HeaderCircleAction(
                    icon = Icons.Filled.Refresh,
                    contentDescription = "تحديث الترتيب",
                    testTag = "leaderboard_refresh",
                    onClick = { viewModel.loadCatalog() },
                )
            },
        )

        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = scopeIraqWide,
                        onClick = { scopeIraqWide = true },
                        label = { Text("على مستوى العراق") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealSoft,
                            selectedLabelColor = TealPrimary,
                        ),
                    )
                    FilterChip(
                        selected = !scopeIraqWide,
                        onClick = { scopeIraqWide = false },
                        label = { Text("محافظتي (${uiState.account.governorateAr})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealSoft,
                            selectedLabelColor = TealPrimary,
                        ),
                    )
                }
            }

            item {
                Surface(
                    color = TealHeader,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = GoldMedal)
                        Text(
                            "المنافسة التشجيعية • ارفع نقاطك بحل اختبارات المنهج الموثقة",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }

            item {
                RoundedSectionCard(
                    containerColor = TealSoft.copy(alpha = 0.45f),
                    borderColor = TealPrimary.copy(alpha = 0.35f),
                    modifier = Modifier.testTag("leaderboard_privacy_banner"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = if (uiState.account.hideNameOnLeaderboard) {
                                        "حماية القاصرين مفعلة: اسمك مخفي بلقب رمزي"
                                    } else {
                                        "الخصوصية: لا تُعرض أرقام الهواتف أو البيانات الخاصة"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TealPrimary,
                                )
                                Text(
                                    "أرقام الهواتف والبيانات الشخصية محمية ولا تظهر للعامة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenPrivacySettings,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("leaderboard_privacy_settings_button"),
                        ) {
                            Text("الخصوصية", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (top3.isNotEmpty()) {
                item {
                    RoundedSectionCard(modifier = Modifier.testTag("leaderboard_podium_card")) {
                        Image(
                            painter = painterResource(id = R.drawable.img_trophy_banner_1796275507212),
                            contentDescription = "كأس الترتيب",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            val second = top3.getOrNull(1)
                            val first = top3.getOrNull(0)
                            val third = top3.getOrNull(2)
                            if (second != null) PodiumColumn(second, SilverMedal, 72.dp, Modifier.weight(1f))
                            if (first != null) PodiumColumn(first, GoldMedal, 98.dp, Modifier.weight(1f))
                            if (third != null) PodiumColumn(third, BronzeMedal, 58.dp, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("بقية الترتيب", style = MaterialTheme.typography.titleMedium)
                    Text("ترتيبك الحالي: #${uiState.account.iraqiRank}", style = MaterialTheme.typography.labelLarge, color = TealPrimary)
                }
            }

            items(rest, key = { "${it.rank}_${it.nameAr}" }) { entry ->
                RoundedSectionCard(
                    borderColor = if (entry.isCurrentUser) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                    containerColor = if (entry.isCurrentUser) TealSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("#${entry.rank}", style = MaterialTheme.typography.titleMedium, color = TealPrimary)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(TealSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(entry.nameAr, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${entry.governorateAr} • ✓ ${entry.correctCount} • ✗ ${entry.wrongCount} • ${entry.quizzesCount} اختبار",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${entry.points}+", style = MaterialTheme.typography.titleMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
                            Text("${entry.accuracyPercent}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    entry: LeaderboardEntry,
    medalColor: Color,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (entry.rank == 1) {
            Surface(color = GoldMedal, shape = RoundedCornerShape(10.dp)) {
                Text("الأول على العراق", style = MaterialTheme.typography.labelSmall, color = Color.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
            Spacer(Modifier.height(6.dp))
        }
        Box(
            modifier = Modifier
                .size(if (entry.rank == 1) 62.dp else 52.dp)
                .clip(CircleShape)
                .background(medalColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = medalColor,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(entry.nameAr, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 1)
        Text("${entry.points}+ نقطة", style = MaterialTheme.typography.labelSmall, color = medalColor, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(medalColor.copy(alpha = 0.28f), medalColor.copy(alpha = 0.08f))
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${entry.rank}",
                style = MaterialTheme.typography.headlineSmall,
                color = medalColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
