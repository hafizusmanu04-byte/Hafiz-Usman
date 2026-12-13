package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FeeRecord
import com.example.model.FeeStatus
import com.example.model.LearningTrack
import com.example.model.PaymentMethod
import com.example.model.QuranCatalog
import com.example.model.RecitationGrade
import com.example.model.RecitationSessionType
import com.example.model.Student
import com.example.model.StudentStatus
import com.example.model.SurahInfo
import com.example.ui.theme.ArabicFontFamily
import com.example.viewmodel.AcademyViewModel

@Composable
fun SurahPickerDialog(
  initialSurahNumber: Int,
  onSelect: (SurahInfo) -> Unit,
  onDismiss: () -> Unit,
) {
  var search by remember { mutableStateOf("") }
  val filtered =
    remember(search) {
      val q = search.trim().lowercase()
      if (q.isEmpty()) QuranCatalog.surahs
      else
        QuranCatalog.surahs.filter {
          it.englishName.lowercase().contains(q) ||
            it.arabicName.contains(q) ||
            it.number.toString() == q
        }
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Select Surah", style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = search,
          onValueChange = { search = it },
          placeholder = { Text("Search Surah name or number...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
          items(filtered, key = { it.number }) { surah ->
            val selected = surah.number == initialSurahNumber
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    onSelect(surah)
                    onDismiss()
                  }
                  .padding(vertical = 2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${surah.number}. ${surah.englishName}",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = "${surah.ayahCount} Ayat · Juz ${surah.defaultJuz}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = surah.arabicName,
                  fontFamily = ArabicFontFamily,
                  fontSize = 20.sp,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditStudentDialog(
  existingStudent: Student? = null,
  onSave: (
    studentId: String?,
    fullName: String,
    guardianName: String,
    guardianPhone: String,
    track: LearningTrack,
    halqa: String,
    currentJuz: Int,
    currentSurahNumber: Int,
    monthlyFee: Double,
    status: StudentStatus,
    notes: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var fullName by remember(existingStudent) { mutableStateOf(existingStudent?.fullName ?: "") }
  var guardianName by remember(existingStudent) { mutableStateOf(existingStudent?.guardianName ?: "") }
  var guardianPhone by remember(existingStudent) { mutableStateOf(existingStudent?.guardianPhone ?: "") }
  var track by remember(existingStudent) { mutableStateOf(existingStudent?.trackEnum ?: LearningTrack.HIFZ) }
  var halqa by remember(existingStudent) { mutableStateOf(existingStudent?.halqa ?: "Fajr Circle") }
  var currentJuz by remember(existingStudent) { mutableIntStateOf((existingStudent?.currentJuz ?: 1L).toInt()) }
  var currentSurahNumber by remember(existingStudent) { mutableIntStateOf((existingStudent?.currentSurahNumber ?: 1L).toInt()) }
  var monthlyFeeText by remember(existingStudent) {
    mutableStateOf(
      existingStudent?.monthlyFee?.let { if (it > 0) it.toInt().toString() else "" } ?: "80"
    )
  }
  var status by remember(existingStudent) { mutableStateOf(existingStudent?.statusEnum ?: StudentStatus.ACTIVE) }
  var notes by remember(existingStudent) { mutableStateOf(existingStudent?.notes ?: "") }
  var showSurahPicker by remember { mutableStateOf(false) }

  val selectedSurah = QuranCatalog.findByNumber(currentSurahNumber)

  if (showSurahPicker) {
    SurahPickerDialog(
      initialSurahNumber = currentSurahNumber,
      onSelect = { surah ->
        currentSurahNumber = surah.number
        currentJuz = surah.defaultJuz
      },
      onDismiss = { showSurahPicker = false },
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (existingStudent == null) "Enroll Student" else "Edit Student",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { if (it.length <= 80) fullName = it },
          label = { Text("Student Full Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_name_input"),
        )
        OutlinedTextField(
          value = halqa,
          onValueChange = { if (it.length <= 50) halqa = it },
          label = { Text("Halqa / Circle *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_halqa_input"),
        )

        Text("Learning Track", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          LearningTrack.entries.forEach { item ->
            FilterChip(
              selected = track == item,
              onClick = { track = item },
              label = { Text(item.label) },
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Current Juz: $currentJuz / 30", style = MaterialTheme.typography.titleSmall)
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (currentJuz > 1) currentJuz-- }) {
              Icon(Icons.Filled.Remove, contentDescription = "Decrease Juz")
            }
            Text("$currentJuz", fontWeight = FontWeight.Bold)
            IconButton(onClick = { if (currentJuz < 30) currentJuz++ }) {
              Icon(Icons.Filled.Add, contentDescription = "Increase Juz")
            }
          }
        }

        OutlinedButton(
          onClick = { showSurahPicker = true },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Surah: ${selectedSurah.number}. ${selectedSurah.englishName} (${selectedSurah.arabicName})")
        }

        OutlinedTextField(
          value = monthlyFeeText,
          onValueChange = { if (it.length <= 8) monthlyFeeText = it },
          label = { Text("Monthly Tuition ($)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_fee_input"),
        )

        OutlinedTextField(
          value = guardianName,
          onValueChange = { if (it.length <= 80) guardianName = it },
          label = { Text("Guardian Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = guardianPhone,
          onValueChange = { if (it.length <= 30) guardianPhone = it },
          label = { Text("Guardian Phone") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        if (existingStudent != null) {
          Text("Status", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudentStatus.entries.forEach { item ->
              FilterChip(
                selected = status == item,
                onClick = { status = item },
                label = { Text(item.label) },
              )
            }
          }
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { if (it.length <= 500) notes = it },
          label = { Text("Notes / Tajweed Focus") },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val fee = monthlyFeeText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
          onSave(
            existingStudent?.id,
            fullName.trim(),
            guardianName.trim(),
            guardianPhone.trim(),
            track,
            halqa.trim().ifBlank { "General Circle" },
            currentJuz,
            currentSurahNumber,
            fee,
            status,
            notes.trim(),
          )
          onDismiss()
        },
        enabled = fullName.isNotBlank(),
        modifier = Modifier.testTag("save_student_button"),
      ) {
        Text(if (existingStudent == null) "Enroll" else "Update")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddRecitationLogDialog(
  students: List<Student>,
  preselectedStudent: Student? = null,
  onSave: (
    student: Student,
    sessionType: RecitationSessionType,
    surahNumber: Int,
    ayahFrom: Int,
    ayahTo: Int,
    juzNumber: Int,
    grade: RecitationGrade,
    sessionDate: String,
    notes: String,
    advancePosition: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedStudent by remember(preselectedStudent, students) {
    mutableStateOf(preselectedStudent ?: students.firstOrNull())
  }
  var sessionType by remember { mutableStateOf(RecitationSessionType.SABAQ) }
  var surahNumber by remember(selectedStudent) {
    mutableIntStateOf((selectedStudent?.currentSurahNumber ?: 1L).toInt())
  }
  var juzNumber by remember(selectedStudent) {
    mutableIntStateOf((selectedStudent?.currentJuz ?: 1L).toInt())
  }
  var ayahFromText by remember { mutableStateOf("1") }
  var ayahToText by remember { mutableStateOf("10") }
  var grade by remember { mutableStateOf(RecitationGrade.JAYYID_JIDDAN) }
  var sessionDate by remember { mutableStateOf(AcademyViewModel.todayIsoDate()) }
  var notes by remember { mutableStateOf("") }
  var advancePosition by remember { mutableStateOf(true) }
  var showSurahPicker by remember { mutableStateOf(false) }

  val surah = QuranCatalog.findByNumber(surahNumber)

  if (showSurahPicker) {
    SurahPickerDialog(
      initialSurahNumber = surahNumber,
      onSelect = {
        surahNumber = it.number
        juzNumber = it.defaultJuz
        ayahFromText = "1"
        ayahToText = minOf(10, it.ayahCount).toString()
      },
      onDismiss = { showSurahPicker = false },
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Quran Recitation", style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (preselectedStudent == null && students.isNotEmpty()) {
          Text("Student", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            students.take(12).forEach { stu ->
              FilterChip(
                selected = selectedStudent?.id == stu.id,
                onClick = {
                  selectedStudent = stu
                  surahNumber = stu.currentSurahNumber.toInt()
                  juzNumber = stu.currentJuz.toInt()
                },
                label = { Text(stu.fullName) },
              )
            }
          }
        } else if (selectedStudent != null) {
          Text(
            text = "Student: ${selectedStudent!!.fullName}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Text("Session Type", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RecitationSessionType.entries.forEach { item ->
            FilterChip(
              selected = sessionType == item,
              onClick = { sessionType = item },
              label = { Text(item.label) },
            )
          }
        }

        OutlinedButton(
          onClick = { showSurahPicker = true },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Surah ${surah.number}. ${surah.englishName} (${surah.arabicName})")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = ayahFromText,
            onValueChange = { ayahFromText = it.filter(Char::isDigit).take(3) },
            label = { Text("Ayah From") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = ayahToText,
            onValueChange = { ayahToText = it.filter(Char::isDigit).take(3) },
            label = { Text("Ayah To (/${surah.ayahCount})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Juz: $juzNumber", style = MaterialTheme.typography.titleSmall)
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (juzNumber > 1) juzNumber-- }) {
              Icon(Icons.Filled.Remove, contentDescription = "Decrease Juz")
            }
            Text("$juzNumber", fontWeight = FontWeight.Bold)
            IconButton(onClick = { if (juzNumber < 30) juzNumber++ }) {
              Icon(Icons.Filled.Add, contentDescription = "Increase Juz")
            }
          }
        }

        Text("Evaluation Grade", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RecitationGrade.entries.forEach { item ->
            FilterChip(
              selected = grade == item,
              onClick = { grade = item },
              label = { Text(item.label) },
            )
          }
        }

        OutlinedTextField(
          value = sessionDate,
          onValueChange = { if (it.length <= 10) sessionDate = it },
          label = { Text("Date (YYYY-MM-DD)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { if (it.length <= 400) notes = it },
          label = { Text("Teacher Feedback / Mistakes") },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth().clickable { advancePosition = !advancePosition },
        ) {
          Checkbox(checked = advancePosition, onCheckedChange = { advancePosition = it })
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Update student's current Surah & Juz",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val stu = selectedStudent ?: return@Button
          val from = (ayahFromText.toIntOrNull() ?: 1).coerceIn(1, surah.ayahCount)
          val to = (ayahToText.toIntOrNull() ?: from).coerceIn(from, surah.ayahCount)
          val validDate =
            if (sessionDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) sessionDate
            else AcademyViewModel.todayIsoDate()
          onSave(
            stu,
            sessionType,
            surah.number,
            from,
            to,
            juzNumber,
            grade,
            validDate,
            notes.trim(),
            advancePosition,
          )
          onDismiss()
        },
        enabled = selectedStudent != null,
        modifier = Modifier.testTag("save_recitation_button"),
      ) {
        Text("Save Log")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddFeeRecordDialog(
  students: List<Student>,
  defaultMonth: String,
  existingRecord: FeeRecord? = null,
  preselectedStudent: Student? = null,
  onSave: (
    feeId: String?,
    student: Student,
    billingMonth: String,
    amount: Double,
    status: FeeStatus,
    method: PaymentMethod,
    note: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedStudent by remember(existingRecord, preselectedStudent, students) {
    mutableStateOf(
      preselectedStudent
        ?: existingRecord?.let { rec -> students.firstOrNull { it.id == rec.studentId } }
        ?: students.firstOrNull()
    )
  }
  var billingMonth by remember(existingRecord, defaultMonth) {
    mutableStateOf(existingRecord?.billingMonth ?: defaultMonth)
  }
  var amountText by remember(existingRecord, selectedStudent) {
    mutableStateOf(
      existingRecord?.amount?.toString()
        ?: selectedStudent?.monthlyFee?.let { if (it > 0) it.toInt().toString() else "80" }
        ?: "80"
    )
  }
  var status by remember(existingRecord) {
    mutableStateOf(existingRecord?.statusEnum ?: FeeStatus.PAID)
  }
  var method by remember(existingRecord) {
    mutableStateOf(existingRecord?.paymentMethodEnum ?: PaymentMethod.CASH)
  }
  var note by remember(existingRecord) { mutableStateOf(existingRecord?.note ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (existingRecord == null) "Record Tuition Fee" else "Update Fee Record",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (existingRecord == null && preselectedStudent == null && students.isNotEmpty()) {
          Text("Student", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            students.take(12).forEach { stu ->
              FilterChip(
                selected = selectedStudent?.id == stu.id,
                onClick = {
                  selectedStudent = stu
                  if (stu.monthlyFee > 0) amountText = stu.monthlyFee.toInt().toString()
                },
                label = { Text(stu.fullName) },
              )
            }
          }
        } else if (selectedStudent != null) {
          Text(
            text = "Student: ${selectedStudent!!.fullName}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        OutlinedTextField(
          value = billingMonth,
          onValueChange = { if (it.length <= 7) billingMonth = it },
          label = { Text("Billing Month (YYYY-MM)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = amountText,
          onValueChange = { if (it.length <= 8) amountText = it },
          label = { Text("Amount ($)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Text("Payment Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FeeStatus.entries.forEach { item ->
            FilterChip(
              selected = status == item,
              onClick = { status = item },
              label = { Text(item.label) },
            )
          }
        }

        Text("Payment Method", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PaymentMethod.entries.forEach { item ->
            FilterChip(
              selected = method == item,
              onClick = { method = item },
              label = { Text(item.label) },
            )
          }
        }

        OutlinedTextField(
          value = note,
          onValueChange = { if (it.length <= 250) note = it },
          label = { Text("Receipt / Reference Note") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val stu = selectedStudent ?: return@Button
          val validMonth =
            if (billingMonth.matches(Regex("^[0-9]{4}-[0-9]{2}$"))) billingMonth
            else AcademyViewModel.currentBillingMonth()
          val amount = amountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
          onSave(existingRecord?.id, stu, validMonth, amount, status, method, note.trim())
          onDismiss()
        },
        enabled = selectedStudent != null,
        modifier = Modifier.testTag("save_fee_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
