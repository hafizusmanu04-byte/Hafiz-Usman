package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FeeRecord
import com.example.model.FeeStatus
import com.example.model.RecitationLog
import com.example.model.Student
import com.example.model.StudentStatus
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.IslamicHeroBanner
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LoadingPane
import com.example.ui.components.QuickActionChip
import com.example.ui.theme.ArabicFontFamily
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.UiState

@Composable
fun DashboardScreen(
  profileState: UiState<UserProfile?>,
  studentsState: UiState<List<Student>>,
  logsState: UiState<List<RecitationLog>>,
  attendanceState: UiState<List<AttendanceRecord>>,
  feesState: UiState<List<FeeRecord>>,
  onOpenSettings: () -> Unit,
  onEnrollStudent: () -> Unit,
  onLogRecitation: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onNavigateToReports: () -> Unit,
  onOpenStudentDetail: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (studentsState is UiState.Loading && logsState is UiState.Loading) {
    LoadingPane("Loading Al-Huda Academy dashboard...")
    return
  }

  val profile = (profileState as? UiState.Success)?.data
  val students = (studentsState as? UiState.Success)?.data.orEmpty()
  val logs = (logsState as? UiState.Success)?.data.orEmpty()
  val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
  val fees = (feesState as? UiState.Success)?.data.orEmpty()

  val activeStudents = students.filter { it.statusEnum == StudentStatus.ACTIVE }
  val today = AcademyViewModel.todayIsoDate()
  val thisMonth = AcademyViewModel.currentBillingMonth()
  val todayAttendance = attendance.filter { it.sessionDate == today }
  val presentCount =
    todayAttendance.count {
      it.statusEnum == AttendanceStatus.PRESENT || it.statusEnum == AttendanceStatus.LATE
    }
  val avgJuz =
    if (activeStudents.isEmpty()) 0 else activeStudents.sumOf { it.currentJuz.toInt() } / activeStudents.size
  val collectedMonth =
    fees
      .filter { it.billingMonth == thisMonth && it.statusEnum == FeeStatus.PAID }
      .sumOf { it.amount }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      IslamicHeroBanner(
        academyName = profile?.academyName ?: "Al-Huda Quran Academy",
        teacherName = profile?.displayName ?: "Coordinator",
        subtitle = today,
        onOpenSettings = onOpenSettings,
        modifier = Modifier.widthIn(max = 840.dp),
      )
    }

    val firstError =
      listOf(profileState, studentsState, logsState, attendanceState, feesState)
        .filterIsInstance<UiState.Error>()
        .firstOrNull()
    if (firstError != null) {
      item {
        ErrorBannerCard(
          message = firstError.message,
          modifier = Modifier.widthIn(max = 840.dp),
        )
      }
    }

    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          KpiMetricCard(
            title = "Active Students",
            value = activeStudents.size.toString(),
            caption = "${students.size} total enrolled",
            icon = Icons.Filled.Group,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
          )
          KpiMetricCard(
            title = "Present Today",
            value = "$presentCount/${activeStudents.size}",
            caption = if (todayAttendance.isEmpty()) "Roll-call pending" else "${todayAttendance.size} marked",
            icon = Icons.Filled.CheckCircle,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          KpiMetricCard(
            title = "Avg Quran Progress",
            value = "Juz $avgJuz",
            caption = "${logs.size} recitations logged",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
          )
          KpiMetricCard(
            title = "Tuition ($thisMonth)",
            value = "$${collectedMonth.toInt()}",
            caption = "${fees.count { it.billingMonth == thisMonth && it.statusEnum == FeeStatus.PENDING }} pending",
            icon = Icons.Filled.AttachMoney,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Quick Actions",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionChip(
            icon = Icons.Filled.PersonAdd,
            label = "Enroll",
            onClick = onEnrollStudent,
            testTag = "quick_enroll_button",
            modifier = Modifier.weight(1f),
          )
          QuickActionChip(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            label = "Log Sabaq",
            onClick = onLogRecitation,
            testTag = "quick_recitation_button",
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionChip(
            icon = Icons.AutoMirrored.Filled.PlaylistAddCheck,
            label = "Roll Call",
            onClick = onNavigateToAttendance,
            testTag = "quick_attendance_button",
            modifier = Modifier.weight(1f),
          )
          QuickActionChip(
            icon = Icons.Filled.TableChart,
            label = "Excel Export",
            onClick = onNavigateToReports,
            testTag = "quick_export_button",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Recent Quran Recitations",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (students.isNotEmpty()) {
          TextButton(onClick = onLogRecitation) { Text("+ Add Log") }
        }
      }
    }

    if (students.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.PersonAdd,
          title = "Begin Your Halqa Roster",
          body =
            "Enroll your first student to record Sabaq, Sabqi, Manzil progress, daily attendance, and monthly tuition.",
          actionLabel = "Enroll First Student",
          onAction = onEnrollStudent,
          actionTestTag = "dashboard_empty_enroll_button",
          modifier = Modifier.widthIn(max = 840.dp),
        )
      }
    } else if (logs.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.AutoMirrored.Filled.MenuBook,
          title = "No Recitations Logged Yet",
          body = "Tap Log Sabaq to record today's Quran listening session and evaluation grade.",
          actionLabel = "Log First Recitation",
          onAction = onLogRecitation,
          actionTestTag = "dashboard_empty_log_button",
          modifier = Modifier.widthIn(max = 840.dp),
        )
      }
    } else {
      items(logs.take(10), key = { it.id }) { log ->
        RecitationSummaryCard(
          log = log,
          onClick = { onOpenStudentDetail(log.studentId) },
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        )
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun RecitationSummaryCard(
  log: RecitationLog,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val surah = log.surahInfo
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.clickable(onClick = onClick).testTag("recitation_card_${log.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = log.studentName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${log.sessionTypeEnum.label} · ${log.sessionDate} · Juz ${log.juzNumber}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = surah.arabicName,
          fontFamily = ArabicFontFamily,
          fontSize = 22.sp,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "${surah.englishName} · Ayat ${log.ayahFrom}–${log.ayahTo}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        GradeBadge(grade = log.gradeEnum)
      }
      if (log.notes.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = log.notes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
