package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.Student
import com.example.model.StudentStatus
import com.example.ui.components.AttendanceColor
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingPane
import com.example.viewmodel.UiState

@Composable
fun AttendanceScreen(
  studentsState: UiState<List<Student>>,
  attendanceState: UiState<List<AttendanceRecord>>,
  selectedDate: String,
  onShiftDate: (Int) -> Unit,
  onResetToday: () -> Unit,
  onMarkAttendance: (Student, AttendanceStatus) -> Unit,
  onMarkAllPresent: (List<Student>) -> Unit,
  onEnrollStudent: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (studentsState is UiState.Loading || attendanceState is UiState.Loading) {
    LoadingPane("Loading daily roll-call...")
    return
  }

  val students =
    (studentsState as? UiState.Success)?.data?.filter { it.statusEnum == StudentStatus.ACTIVE }.orEmpty()
  val allRecords = (attendanceState as? UiState.Success)?.data.orEmpty()
  val dateMap =
    allRecords.filter { it.sessionDate == selectedDate }.associateBy { it.studentId }

  val presentCount = dateMap.values.count { it.statusEnum == AttendanceStatus.PRESENT }
  val lateCount = dateMap.values.count { it.statusEnum == AttendanceStatus.LATE }
  val absentCount = dateMap.values.count { it.statusEnum == AttendanceStatus.ABSENT }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Daily Attendance",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = { onShiftDate(-1) },
              modifier = Modifier.testTag("prev_date_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(selectedDate, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "$presentCount Present · $lateCount Late · $absentCount Absent",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onShiftDate(1) },
              modifier = Modifier.testTag("next_date_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
            }
          }
        }

        if (students.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onResetToday,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Today")
            }
            Button(
              onClick = { onMarkAllPresent(students) },
              modifier = Modifier.weight(2f).testTag("mark_all_present_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
              Icon(Icons.Filled.DoneAll, contentDescription = null)
              Spacer(Modifier.padding(4.dp))
              Text("Mark All Present")
            }
          }
        }
      }
    }

    val errorState =
      listOf(studentsState, attendanceState).filterIsInstance<UiState.Error>().firstOrNull()
    if (errorState != null) {
      item {
        ErrorBannerCard(errorState.message, modifier = Modifier.widthIn(max = 840.dp))
      }
    }

    if (students.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.EventAvailable,
          title = "No Active Students",
          body = "Enroll students first to take daily Halqa attendance.",
          actionLabel = "Enroll Student",
          onAction = onEnrollStudent,
          actionTestTag = "attendance_empty_enroll_button",
          modifier = Modifier.widthIn(max = 840.dp),
        )
      }
    } else {
      items(students, key = { it.id }) { student ->
        val currentStatus = dateMap[student.id]?.statusEnum
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(student.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = "${student.halqa} · ${student.trackEnum.label}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (currentStatus != null) {
                Surface(
                  color = AttendanceColor(currentStatus).copy(alpha = 0.14f),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text(
                    text = currentStatus.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = AttendanceColor(currentStatus),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AttendanceStatus.entries.forEach { status ->
                val selected = currentStatus == status
                val accent = AttendanceColor(status)
                FilterChip(
                  selected = selected,
                  onClick = { onMarkAttendance(student, status) },
                  label = { Text(status.label, maxLines = 1) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = accent,
                      selectedLabelColor = Color.White,
                    ),
                  modifier = Modifier.weight(1f).testTag("att_${student.id}_${status.name}"),
                )
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}
