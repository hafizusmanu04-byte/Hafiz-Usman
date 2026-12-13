package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val academyName: String = "Al-Huda Quran Academy",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Student(
  @DocumentId val id: String = "",
  val userId: String = "",
  val fullName: String = "",
  val guardianName: String = "",
  val guardianPhone: String = "",
  val track: String = LearningTrack.HIFZ.name,
  val halqa: String = "Fajr Circle",
  val currentJuz: Long = 1L,
  val currentSurahNumber: Long = 1L,
  val monthlyFee: Double = 0.0,
  val status: String = StudentStatus.ACTIVE.name,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val trackEnum: LearningTrack
    get() = LearningTrack.fromRaw(track)

  val statusEnum: StudentStatus
    get() = StudentStatus.fromRaw(status)

  val surahInfo: SurahInfo
    get() = QuranCatalog.findByNumber(currentSurahNumber.toInt())
}

@Keep
@IgnoreExtraProperties
data class RecitationLog(
  @DocumentId val id: String = "",
  val userId: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val sessionType: String = RecitationSessionType.SABAQ.name,
  val surahNumber: Long = 1L,
  val ayahFrom: Long = 1L,
  val ayahTo: Long = 1L,
  val juzNumber: Long = 1L,
  val grade: String = RecitationGrade.JAYYID_JIDDAN.name,
  val sessionDate: String = "",
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val sessionTypeEnum: RecitationSessionType
    get() = RecitationSessionType.fromRaw(sessionType)

  val gradeEnum: RecitationGrade
    get() = RecitationGrade.fromRaw(grade)

  val surahInfo: SurahInfo
    get() = QuranCatalog.findByNumber(surahNumber.toInt())
}

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val halqa: String = "",
  val sessionDate: String = "",
  val status: String = AttendanceStatus.PRESENT.name,
  val note: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: AttendanceStatus
    get() = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class FeeRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val billingMonth: String = "",
  val amount: Double = 0.0,
  val status: String = FeeStatus.PENDING.name,
  val paymentMethod: String = PaymentMethod.CASH.name,
  val note: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: FeeStatus
    get() = FeeStatus.fromRaw(status)

  val paymentMethodEnum: PaymentMethod
    get() = PaymentMethod.fromRaw(paymentMethod)
}
