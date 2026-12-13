package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FeeRecord
import com.example.model.FeeStatus
import com.example.model.LearningTrack
import com.example.model.PaymentMethod
import com.example.model.RecitationGrade
import com.example.model.RecitationLog
import com.example.model.RecitationSessionType
import com.example.model.Student
import com.example.model.StudentStatus
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

class AcademyViewModel(
  private val repository: AcademyRepository,
  private val currentUserId: String,
) : ViewModel() {

  val userProfile: StateFlow<UiState<UserProfile?>> =
    repository.observeUserProfile(currentUserId).toUiState("profile")

  val studentsState: StateFlow<UiState<List<Student>>> =
    repository.observeStudents(currentUserId).toUiState("students")

  val recitationLogsState: StateFlow<UiState<List<RecitationLog>>> =
    repository.observeRecitationLogs(currentUserId).toUiState("recitation logs")

  val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
    repository.observeAttendance(currentUserId).toUiState("attendance")

  val feeRecordsState: StateFlow<UiState<List<FeeRecord>>> =
    repository.observeFeeRecords(currentUserId).toUiState("fee records")

  private val _selectedDate = MutableStateFlow(todayIsoDate())
  val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

  private val _selectedBillingMonth = MutableStateFlow(currentBillingMonth())
  val selectedBillingMonth: StateFlow<String> = _selectedBillingMonth.asStateFlow()

  private val _studentSearch = MutableStateFlow("")
  val studentSearch: StateFlow<String> = _studentSearch.asStateFlow()

  private val _selectedTrackFilter = MutableStateFlow<LearningTrack?>(null)
  val selectedTrackFilter: StateFlow<LearningTrack?> = _selectedTrackFilter.asStateFlow()

  private val _isMutating = MutableStateFlow(false)
  val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  init {
    viewModelScope.launch {
      val user = Firebase.auth.currentUser
      if (user != null && user.uid == currentUserId) {
        repository.ensureUserProfile(
          displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Academy Teacher",
          email = user.email,
        )
      }
    }
  }

  private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load $label"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun setStudentSearch(query: String) {
    _studentSearch.value = query
  }

  fun setTrackFilter(track: LearningTrack?) {
    _selectedTrackFilter.value = track
  }

  fun shiftSelectedDate(deltaDays: Int) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    try {
      cal.time = sdf.parse(_selectedDate.value) ?: Date()
    } catch (_: Exception) {
      cal.time = Date()
    }
    cal.add(Calendar.DAY_OF_MONTH, deltaDays)
    _selectedDate.value = sdf.format(cal.time)
  }

  fun setSelectedDateToToday() {
    _selectedDate.value = todayIsoDate()
  }

  fun shiftBillingMonth(deltaMonths: Int) {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    val cal = Calendar.getInstance()
    try {
      cal.time = sdf.parse(_selectedBillingMonth.value) ?: Date()
    } catch (_: Exception) {
      cal.time = Date()
    }
    cal.add(Calendar.MONTH, deltaMonths)
    _selectedBillingMonth.value = sdf.format(cal.time)
  }

  fun consumeFeedbackMessage() {
    _feedbackMessage.value = null
  }

  fun showFeedback(message: String) {
    _feedbackMessage.value = message
  }

  fun updateAcademyName(academyName: String) {
    launchMutation("Academy name updated") { repository.updateAcademyName(academyName) }
  }

  fun saveStudent(
    studentId: String? = null,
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
  ) {
    val msg = if (studentId == null) "Student enrolled" else "Student profile updated"
    launchMutation(msg) {
      repository.saveStudent(
        studentId = studentId,
        fullName = fullName,
        guardianName = guardianName,
        guardianPhone = guardianPhone,
        track = track,
        halqa = halqa,
        currentJuz = currentJuz,
        currentSurahNumber = currentSurahNumber,
        monthlyFee = monthlyFee,
        status = status,
        notes = notes,
      )
    }
  }

  fun deleteStudent(studentId: String) {
    launchMutation("Student record removed") { repository.deleteStudentAndRelated(studentId) }
  }

  fun addRecitationLog(
    student: Student,
    sessionType: RecitationSessionType,
    surahNumber: Int,
    ayahFrom: Int,
    ayahTo: Int,
    juzNumber: Int,
    grade: RecitationGrade,
    sessionDate: String,
    notes: String,
    advanceStudentPosition: Boolean,
  ) {
    launchMutation("Recitation session logged") {
      repository.addRecitationLog(
        student = student,
        sessionType = sessionType,
        surahNumber = surahNumber,
        ayahFrom = ayahFrom,
        ayahTo = ayahTo,
        juzNumber = juzNumber,
        grade = grade,
        sessionDate = sessionDate,
        notes = notes,
        advanceStudentPosition = advanceStudentPosition,
      )
    }
  }

  fun deleteRecitationLog(logId: String) {
    launchMutation("Recitation log deleted") { repository.deleteRecitationLog(logId) }
  }

  fun markAttendance(
    student: Student,
    sessionDate: String,
    status: AttendanceStatus,
    note: String = "",
  ) {
    launchMutation("${student.fullName} marked ${status.label}") {
      repository.upsertAttendanceRecord(student, sessionDate, status, note)
    }
  }

  fun markAllPresent(students: List<Student>, sessionDate: String) {
    viewModelScope.launch {
      _isMutating.value = true
      var failures = 0
      students
        .filter { it.statusEnum == StudentStatus.ACTIVE }
        .forEach { student ->
          val res =
            repository.upsertAttendanceRecord(student, sessionDate, AttendanceStatus.PRESENT, "")
          if (res.isFailure) failures++
        }
      _isMutating.value = false
      _feedbackMessage.value =
        if (failures == 0) "All active students marked Present"
        else "Marked attendance with $failures error(s)"
    }
  }

  fun saveFeeRecord(
    feeId: String? = null,
    student: Student,
    billingMonth: String,
    amount: Double,
    status: FeeStatus,
    paymentMethod: PaymentMethod,
    note: String,
  ) {
    launchMutation("Tuition record saved") {
      repository.saveFeeRecord(
        feeId = feeId,
        student = student,
        billingMonth = billingMonth,
        amount = amount,
        status = status,
        paymentMethod = paymentMethod,
        note = note,
      )
    }
  }

  fun deleteFeeRecord(feeId: String) {
    launchMutation("Tuition record removed") { repository.deleteFeeRecord(feeId) }
  }

  private fun launchMutation(successMessage: String, block: suspend () -> Result<Unit>) {
    viewModelScope.launch {
      _isMutating.value = true
      val result = block()
      _isMutating.value = false
      result.fold(
        onSuccess = { _feedbackMessage.value = successMessage },
        onFailure = { e -> _feedbackMessage.value = e.localizedMessage ?: "Operation failed" },
      )
    }
  }

  companion object {
    private const val TAG = "AcademyVM"
    private const val STOP_TIMEOUT_MILLIS = 5000L

    fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentBillingMonth(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
  }
}
