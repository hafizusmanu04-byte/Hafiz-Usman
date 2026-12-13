package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FeeRecord
import com.example.model.FeeStatus
import com.example.model.LearningTrack
import com.example.model.PaymentMethod
import com.example.model.QuranCatalog
import com.example.model.RecitationGrade
import com.example.model.RecitationLog
import com.example.model.RecitationSessionType
import com.example.model.Student
import com.example.model.StudentStatus
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun userDoc(uid: String) = db.collection("users").document(uid)

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user changed." }
    val path = "users/$uid"
    emitAll(
      userDoc(uid)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              UserProfile::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          } else {
            null
          }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.GET, path, uid)
          throw error
        }
    )
  }

  fun observeStudents(userId: String): Flow<List<Student>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user changed." }
    val path = "users/$uid/students"
    emitAll(
      userDoc(uid)
        .collection("students")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(Student::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.fullName.lowercase() }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeRecitationLogs(userId: String): Flow<List<RecitationLog>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user changed." }
    val path = "users/$uid/recitationLogs"
    emitAll(
      userDoc(uid)
        .collection("recitationLogs")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(RecitationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<RecitationLog> { it.sessionDate }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeAttendance(userId: String): Flow<List<AttendanceRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user changed." }
    val path = "users/$uid/attendance"
    emitAll(
      userDoc(uid)
        .collection("attendance")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              AttendanceRecord::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.sessionDate }
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeFeeRecords(userId: String): Flow<List<FeeRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user changed." }
    val path = "users/$uid/feeRecords"
    emitAll(
      userDoc(uid)
        .collection("feeRecords")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(FeeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<FeeRecord> { it.billingMonth }
                .thenBy { it.studentName.lowercase() }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  private fun logStreamErrorIfActive(
    error: Throwable,
    operationType: OperationType,
    path: String,
    uid: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
      handleFirestoreError(exceptionToLog, operationType, path)
    }
  }

  suspend fun ensureUserProfile(displayName: String, email: String?): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val ref = userDoc(uid)
      docPath = ref.path
      val existing = ref.get().await()
      val safeName = displayName.trim().ifBlank { "Academy Teacher" }.take(80)
      val safeEmail = email?.trim()?.take(120)
      if (!existing.exists()) {
        val payload =
          mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "email" to safeEmail,
            "academyName" to "Al-Huda Quran Academy",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        ref.set(payload).await()
      } else if (safeName.isNotBlank()) {
        val updateMap =
          mapOf(
            "displayName" to safeName,
            "email" to safeEmail,
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        ref.update(updateMap).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateAcademyName(academyName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val cleanName = academyName.trim().take(100)
      require(cleanName.isNotEmpty()) { "Academy name cannot be empty." }
      val ref = userDoc(uid)
      docPath = ref.path
      ref.update(
        mapOf(
          "academyName" to cleanName,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveStudent(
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
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
    return try {
      val uid = requireUserId()
      val cleanName = fullName.trim().take(80)
      val cleanHalqa = halqa.trim().ifBlank { "General Circle" }.take(50)
      val cleanGuardian = guardianName.trim().take(80)
      val cleanPhone = guardianPhone.trim().take(30)
      val cleanNotes = notes.trim().take(500)
      require(cleanName.isNotEmpty()) { "Student name is required." }
      val clampedJuz = currentJuz.coerceIn(1, 30)
      val clampedSurah = currentSurahNumber.coerceIn(1, 114)
      val clampedFee = monthlyFee.coerceIn(0.0, 100000.0)

      val collection = userDoc(uid).collection("students")
      if (studentId.isNullOrBlank()) {
        val docRef = collection.document()
        docPath = docRef.path
        val payload =
          mapOf(
            "userId" to uid,
            "fullName" to cleanName,
            "guardianName" to cleanGuardian.ifEmpty { null },
            "guardianPhone" to cleanPhone.ifEmpty { null },
            "track" to track.name,
            "halqa" to cleanHalqa,
            "currentJuz" to clampedJuz,
            "currentSurahNumber" to clampedSurah,
            "monthlyFee" to clampedFee,
            "status" to status.name,
            "notes" to cleanNotes.ifEmpty { null },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val docRef = collection.document(studentId)
        docPath = docRef.path
        val updatePayload =
          mapOf(
            "fullName" to cleanName,
            "guardianName" to cleanGuardian,
            "guardianPhone" to cleanPhone,
            "track" to track.name,
            "halqa" to cleanHalqa,
            "currentJuz" to clampedJuz,
            "currentSurahNumber" to clampedSurah,
            "monthlyFee" to clampedFee,
            "status" to status.name,
            "notes" to cleanNotes,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteStudentAndRelated(studentId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students/$studentId"
    return try {
      val uid = requireUserId()
      require(studentId.isNotBlank()) { "Student ID must not be blank." }
      val userRef = userDoc(uid)
      val studentRef = userRef.collection("students").document(studentId)
      docPath = studentRef.path

      val logs = userRef.collection("recitationLogs").whereEqualTo("studentId", studentId).get().await()
      val attendance = userRef.collection("attendance").whereEqualTo("studentId", studentId).get().await()
      val fees = userRef.collection("feeRecords").whereEqualTo("studentId", studentId).awaitGet()

      val allRefs =
        buildList {
          addAll(logs.documents.map { it.reference })
          addAll(attendance.documents.map { it.reference })
          addAll(fees.documents.map { it.reference })
          add(studentRef)
        }
      allRefs.chunked(400).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { batch.delete(it) }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  private suspend fun com.google.firebase.firestore.Query.awaitGet() = get().await()

  suspend fun addRecitationLog(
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
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recitationLogs"
    return try {
      val uid = requireUserId()
      require(student.id.isNotBlank()) { "Student must exist." }
      val surah = QuranCatalog.findByNumber(surahNumber)
      val safeFrom = ayahFrom.coerceIn(1, surah.ayahCount)
      val safeTo = ayahTo.coerceIn(safeFrom, surah.ayahCount)
      val safeJuz = juzNumber.coerceIn(1, 30)
      require(sessionDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
        "Session date must use YYYY-MM-DD format."
      }
      val cleanNotes = notes.trim().take(400)
      val userRef = userDoc(uid)
      val logRef = userRef.collection("recitationLogs").document()
      docPath = logRef.path

      val payload =
        mapOf(
          "userId" to uid,
          "studentId" to student.id,
          "studentName" to student.fullName.take(80),
          "sessionType" to sessionType.name,
          "surahNumber" to surah.number,
          "ayahFrom" to safeFrom,
          "ayahTo" to safeTo,
          "juzNumber" to safeJuz,
          "grade" to grade.name,
          "sessionDate" to sessionDate,
          "notes" to cleanNotes.ifEmpty { null },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }

      if (advanceStudentPosition) {
        val batch = db.batch()
        batch.set(logRef, payload)
        batch.update(
          userRef.collection("students").document(student.id),
          mapOf(
            "currentJuz" to safeJuz,
            "currentSurahNumber" to surah.number,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        batch.commit().await()
      } else {
        logRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteRecitationLog(logId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recitationLogs/$logId"
    return try {
      val uid = requireUserId()
      require(logId.isNotBlank()) { "Log ID cannot be blank." }
      val ref = userDoc(uid).collection("recitationLogs").document(logId)
      docPath = ref.path
      ref.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun upsertAttendanceRecord(
    student: Student,
    sessionDate: String,
    status: AttendanceStatus,
    note: String = "",
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/attendance"
    return try {
      val uid = requireUserId()
      require(student.id.isNotBlank()) { "Student ID cannot be blank." }
      require(sessionDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
        "Date must use YYYY-MM-DD format."
      }
      val recordId = "${sessionDate}_${student.id}"
      val ref = userDoc(uid).collection("attendance").document(recordId)
      docPath = ref.path
      val snapshot = ref.get().await()
      val cleanNote = note.trim().take(250)
      if (!snapshot.exists()) {
        val payload =
          mapOf(
            "userId" to uid,
            "studentId" to student.id,
            "studentName" to student.fullName.take(80),
            "halqa" to student.halqa.ifBlank { "General Circle" }.take(50),
            "sessionDate" to sessionDate,
            "status" to status.name,
            "note" to cleanNote.ifEmpty { null },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        ref.set(payload).await()
      } else {
        ref.update(
          mapOf(
            "studentName" to student.fullName.take(80),
            "halqa" to student.halqa.ifBlank { "General Circle" }.take(50),
            "status" to status.name,
            "note" to cleanNote,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveFeeRecord(
    feeId: String? = null,
    student: Student,
    billingMonth: String,
    amount: Double,
    status: FeeStatus,
    paymentMethod: PaymentMethod,
    note: String,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/feeRecords"
    return try {
      val uid = requireUserId()
      require(student.id.isNotBlank()) { "Student ID cannot be blank." }
      require(billingMonth.matches(Regex("^[0-9]{4}-[0-9]{2}$"))) {
        "Billing month must use YYYY-MM format."
      }
      val safeAmount = amount.coerceIn(0.0, 100000.0)
      val cleanNote = note.trim().take(250)
      val col = userDoc(uid).collection("feeRecords")
      if (feeId.isNullOrBlank()) {
        val ref = col.document()
        docPath = ref.path
        val payload =
          mapOf(
            "userId" to uid,
            "studentId" to student.id,
            "studentName" to student.fullName.take(80),
            "billingMonth" to billingMonth,
            "amount" to safeAmount,
            "status" to status.name,
            "paymentMethod" to paymentMethod.name,
            "note" to cleanNote.ifEmpty { null },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        ref.set(payload).await()
      } else {
        val ref = col.document(feeId)
        docPath = ref.path
        ref.update(
          mapOf(
            "studentName" to student.fullName.take(80),
            "billingMonth" to billingMonth,
            "amount" to safeAmount,
            "status" to status.name,
            "paymentMethod" to paymentMethod.name,
            "note" to cleanNote,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteFeeRecord(feeId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/feeRecords/$feeId"
    return try {
      val uid = requireUserId()
      require(feeId.isNotBlank()) { "Fee record ID cannot be blank." }
      val ref = userDoc(uid).collection("feeRecords").document(feeId)
      docPath = ref.path
      ref.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
