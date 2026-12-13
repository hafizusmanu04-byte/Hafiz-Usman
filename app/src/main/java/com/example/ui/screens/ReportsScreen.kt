package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.export.SpreadsheetExporter
import com.example.model.AttendanceRecord
import com.example.model.FeeRecord
import com.example.model.FeeStatus
import com.example.model.RecitationLog
import com.example.model.Student
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.FeeStatusBadge
import com.example.ui.components.LoadingPane
import com.example.viewmodel.UiState

@Composable
fun ReportsScreen(
  profileState: UiState<UserProfile?>,
  studentsState: UiState<List<Student>>,
  logsState: UiState<List<RecitationLog>>,
  attendanceState: UiState<List<AttendanceRecord>>,
  feesState: UiState<List<FeeRecord>>,
  selectedBillingMonth: String,
  onShiftMonth: (Int) -> Unit,
  onAddFeeRecord: () -> Unit,
  onEditFeeRecord: (FeeRecord) -> Unit,
  onDeleteFeeRecord: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val profile = (profileState as? UiState.Success)?.data
  val academyName = profile?.academyName ?: "Al-Huda Quran Academy"
  val students = (studentsState as? UiState.Success)?.data.orEmpty()
  val logs = (logsState as? UiState.Success)?.data.orEmpty()
  val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
  val fees = (feesState as? UiState.Success)?.data.orEmpty()

  val createXlsxLauncher =
    rememberLauncherForActivityResult(
      ActivityResultContracts.CreateDocument(
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
      )
    ) { uri ->
      if (uri != null) {
        try {
          context.contentResolver.openOutputStream(uri)?.let { out ->
            SpreadsheetExporter.writeXlsxToStream(
              outputStream = out,
              academyName = academyName,
              students = students,
              logs = logs,
              attendance = attendance,
              fees = fees,
            )
            Toast.makeText(context, "Excel workbook saved!", Toast.LENGTH_SHORT).show()
          }
        } catch (e: Exception) {
          Toast.makeText(context, "Save failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
      }
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      if (students.isNotEmpty()) {
        FloatingActionButton(
          onClick = onAddFeeRecord,
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("fab_add_fee"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "Record tuition fee")
        }
      }
    },
  ) { innerPadding ->
    if (feesState is UiState.Loading && studentsState is UiState.Loading) {
      LoadingPane("Loading tuition & report center...")
      return@Scaffold
    }

    val monthFees = fees.filter { it.billingMonth == selectedBillingMonth }
    val paidTotal = monthFees.filter { it.statusEnum == FeeStatus.PAID }.sumOf { it.amount }
    val pendingTotal =
      monthFees
        .filter { it.statusEnum == FeeStatus.PENDING || it.statusEnum == FeeStatus.PARTIAL }
        .sumOf { it.amount }

    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        Text(
          text = "Tuition & Reports",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        )
      }

      val errorState =
        listOf(studentsState, feesState).filterIsInstance<UiState.Error>().firstOrNull()
      if (errorState != null) {
        item { ErrorBannerCard(errorState.message, modifier = Modifier.widthIn(max = 840.dp)) }
      }

      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Academy Spreadsheet Export", style = MaterialTheme.typography.titleLarge)
            Text(
              text =
                "Export all ${students.size} students, ${logs.size} recitations, ${attendance.size} attendance entries, and ${fees.size} tuition records as a multi-sheet .xlsx workbook or CSV.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = {
                  val bytes =
                    SpreadsheetExporter.buildXlsxBytes(
                      academyName = academyName,
                      students = students,
                      logs = logs,
                      attendance = attendance,
                      fees = fees,
                    )
                  val intent =
                    SpreadsheetExporter.createShareIntent(
                      context = context,
                      fileName = "al-huda-academy-report.xlsx",
                      mimeType =
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                      bytes = bytes,
                    )
                  context.startActivity(intent)
                },
                modifier = Modifier.weight(1f).testTag("share_xlsx_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Share .xlsx")
              }
              OutlinedButton(
                onClick = { createXlsxLauncher.launch("al-huda-academy-report.xlsx") },
                modifier = Modifier.weight(1f).testTag("save_xlsx_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Save .xlsx")
              }
            }
            OutlinedButton(
              onClick = {
                val csv =
                  SpreadsheetExporter.buildCsvString(
                    students = students,
                    logs = logs,
                    attendance = attendance,
                    fees = fees,
                  )
                val intent =
                  SpreadsheetExporter.createShareIntent(
                    context = context,
                    fileName = "al-huda-academy-report.csv",
                    mimeType = "text/csv",
                    bytes = csv.toByteArray(Charsets.UTF_8),
                  )
                context.startActivity(intent)
              },
              modifier = Modifier.fillMaxWidth().testTag("share_csv_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Share CSV Summary")
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { onShiftMonth(-1) }) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("Tuition Ledger · $selectedBillingMonth", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Collected: $${paidTotal.toInt()} · Pending/Partial: $${pendingTotal.toInt()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(onClick = { onShiftMonth(1) }) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
            }
          }
        }
      }

      if (monthFees.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.AttachMoney,
            title = "No Tuition Records for $selectedBillingMonth",
            body =
              if (students.isEmpty()) "Enroll students first to record monthly tuition payments."
              else "Record a tuition payment or pending invoice for this billing month.",
            actionLabel = if (students.isNotEmpty()) "Record Tuition" else null,
            onAction = if (students.isNotEmpty()) onAddFeeRecord else null,
            actionTestTag = "empty_fee_record_button",
            modifier = Modifier.widthIn(max = 840.dp),
          )
        }
      } else {
        items(monthFees, key = { it.id }) { fee ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            onClick = { onEditFeeRecord(fee) },
            modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(fee.studentName, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = "$${fee.amount.toInt()} · ${fee.paymentMethodEnum.label}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (fee.note.isNotBlank()) {
                  Text(
                    text = fee.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                FeeStatusBadge(status = fee.statusEnum)
                IconButton(onClick = { onDeleteFeeRecord(fee.id) }) {
                  Icon(Icons.Filled.Delete, contentDescription = "Delete fee record")
                }
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}
