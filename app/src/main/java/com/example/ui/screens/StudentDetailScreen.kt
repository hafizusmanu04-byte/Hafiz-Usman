package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceRecord
import com.example.model.FeeRecord
import com.example.model.RecitationLog
import com.example.model.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeeStatusBadge
import com.example.ui.components.GradeBadge
import com.example.ui.components.TrackBadge
import com.example.ui.theme.ArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
  student: Student?,
  logs: List<RecitationLog>,
  attendance: List<AttendanceRecord>,
  fees: List<FeeRecord>,
  onBack: () -> Unit,
  onEditStudent: (Student) -> Unit,
  onDeleteStudent: (String) -> Unit,
  onLogRecitation: (Student) -> Unit,
  onDeleteRecitation: (String) -> Unit,
  onRecordFee: (Student) -> Unit,
) {
  BackHandler(onBack = onBack)

  var showDeleteConfirm by remember { mutableStateOf(false) }

  if (student == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Student Profile") },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
        )
      }
    ) { padding ->
      Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        EmptyStateCard(
          icon = Icons.AutoMirrored.Filled.MenuBook,
          title = "Student Not Found",
          body = "This student record may have been removed.",
          actionLabel = "Go Back",
          onAction = onBack,
        )
      }
    }
    return
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("Remove Student?") },
      text = {
        Text(
          "This will remove ${student.fullName} along with their recitation logs, attendance records, and fee history."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteStudent(student.id)
            onBack()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_delete_student_button"),
        ) {
          Text("Delete")
        }
      },
      dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } },
    )
  }

  val surah = student.surahInfo
  val studentLogs = logs.filter { it.studentId == student.id }
  val studentAttendance = attendance.filter { it.studentId == student.id }
  val studentFees = fees.filter { it.studentId == student.id }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text(student.fullName) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("student_detail_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to students")
          }
        },
        actions = {
          IconButton(
            onClick = { onEditStudent(student) },
            modifier = Modifier.testTag("edit_student_button"),
          ) {
            Icon(Icons.Filled.Edit, contentDescription = "Edit student")
          }
          IconButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.testTag("delete_student_button"),
          ) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete student")
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TrackBadge(track = student.trackEnum)
              Text(
                text = surah.arabicName,
                fontFamily = ArabicFontFamily,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Text(
              text = "${student.halqa} · ${student.statusEnum.label} · Monthly Fee $${student.monthlyFee.toInt()}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Current Position: Juz ${student.currentJuz} of 30 — Surah ${surah.number}. ${surah.englishName}",
              style = MaterialTheme.typography.titleSmall,
            )
            LinearProgressIndicator(
              progress = { (student.currentJuz.toFloat() / 30f).coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth().height(7.dp),
            )
            if (student.guardianName.isNotBlank() || student.guardianPhone.isNotBlank()) {
              Text(
                text =
                  "Guardian: ${student.guardianName.ifBlank { "—" }} (${student.guardianPhone.ifBlank { "No phone" }})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (student.notes.isNotBlank()) {
              Text(
                text = "Notes: ${student.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { onLogRecitation(student) },
                modifier = Modifier.weight(1f).testTag("detail_log_recitation_button"),
              ) {
                Text("Log Recitation")
              }
              OutlinedButton(
                onClick = { onRecordFee(student) },
                modifier = Modifier.weight(1f).testTag("detail_record_fee_button"),
              ) {
                Text("Record Fee")
              }
            }
          }
        }
      }

      item {
        Text(
          text = "Recitation History (${studentLogs.size})",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        )
      }

      if (studentLogs.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            title = "No Recitation Logs",
            body = "Tap Log Recitation above to record Sabaq, Sabqi, Manzil, or Tajweed.",
            modifier = Modifier.widthIn(max = 840.dp),
          )
        }
      } else {
        items(studentLogs, key = { it.id }) { log ->
          val logSurah = log.surahInfo
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "${log.sessionTypeEnum.label} · ${logSurah.englishName} (${log.ayahFrom}–${log.ayahTo})",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "${log.sessionDate} · Juz ${log.juzNumber}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                GradeBadge(grade = log.gradeEnum)
                if (log.notes.isNotBlank()) {
                  Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              IconButton(onClick = { onDeleteRecitation(log.id) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete log")
              }
            }
          }
        }
      }

      item {
        Text(
          text = "Recent Attendance (${studentAttendance.size})",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        )
      }

      if (studentAttendance.isNotEmpty()) {
        items(studentAttendance.take(8), key = { it.id }) { record ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(record.sessionDate, style = MaterialTheme.typography.titleSmall)
              Text(
                text = record.statusEnum.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      item {
        Text(
          text = "Tuition History (${studentFees.size})",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        )
      }

      if (studentFees.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.AttachMoney,
            title = "No Fee Records Yet",
            body = "Record monthly tuition payments for ${student.fullName}.",
            modifier = Modifier.widthIn(max = 840.dp),
          )
        }
      } else {
        items(studentFees, key = { it.id }) { fee ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("${fee.billingMonth} · $${fee.amount.toInt()}", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = fee.paymentMethodEnum.label,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              FeeStatusBadge(status = fee.statusEnum)
            }
          }
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}
