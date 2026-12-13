package com.example.model

data class SurahInfo(
  val number: Int,
  val englishName: String,
  val arabicName: String,
  val ayahCount: Int,
  val defaultJuz: Int,
)

enum class LearningTrack(val label: String, val arabicLabel: String) {
  HIFZ("Hifz", "حفظ"),
  NAZRA("Nazra", "ناظرة"),
  TAJWEED("Tajweed", "تجويد"),
  QAIDA("Qaida", "قاعدة");

  companion object {
    fun fromRaw(raw: String?): LearningTrack =
      entries.firstOrNull { it.name == raw } ?: HIFZ
  }
}

enum class StudentStatus(val label: String) {
  ACTIVE("Active"),
  PAUSED("Paused"),
  GRADUATED("Graduated");

  companion object {
    fun fromRaw(raw: String?): StudentStatus =
      entries.firstOrNull { it.name == raw } ?: ACTIVE
  }
}

enum class RecitationSessionType(val label: String, val subtitle: String) {
  SABAQ("Sabaq", "New Lesson"),
  SABQI("Sabqi", "Recent Revision"),
  MANZIL("Manzil", "Old Revision"),
  TAJWEED("Tajweed", "Pronunciation");

  companion object {
    fun fromRaw(raw: String?): RecitationSessionType =
      entries.firstOrNull { it.name == raw } ?: SABAQ
  }
}

enum class RecitationGrade(val label: String) {
  MUMTAZ("Mumtaz (Excellent)"),
  JAYYID_JIDDAN("Jayyid Jiddan (Very Good)"),
  JAYYID("Jayyid (Good)"),
  NEEDS_REVIEW("Needs Review");

  companion object {
    fun fromRaw(raw: String?): RecitationGrade =
      entries.firstOrNull { it.name == raw } ?: JAYYID_JIDDAN
  }
}

enum class AttendanceStatus(val label: String, val shortLabel: String) {
  PRESENT("Present", "P"),
  LATE("Late", "L"),
  ABSENT("Absent", "A"),
  EXCUSED("Excused", "E");

  companion object {
    fun fromRaw(raw: String?): AttendanceStatus =
      entries.firstOrNull { it.name == raw } ?: PRESENT
  }
}

enum class FeeStatus(val label: String) {
  PAID("Paid"),
  PENDING("Pending"),
  PARTIAL("Partial"),
  WAIVED("Waived");

  companion object {
    fun fromRaw(raw: String?): FeeStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING
  }
}

enum class PaymentMethod(val label: String) {
  CASH("Cash"),
  BANK_TRANSFER("Bank Transfer"),
  CARD("Card"),
  OTHER("Other");

  companion object {
    fun fromRaw(raw: String?): PaymentMethod =
      entries.firstOrNull { it.name == raw } ?: CASH
  }
}

object QuranCatalog {
  val surahs: List<SurahInfo> =
    listOf(
      SurahInfo(1, "Al-Fatihah", "الفاتحة", 7, 1),
      SurahInfo(2, "Al-Baqarah", "البقرة", 286, 1),
      SurahInfo(3, "Ali 'Imran", "آل عمران", 200, 3),
      SurahInfo(4, "An-Nisa", "النساء", 176, 4),
      SurahInfo(5, "Al-Ma'idah", "المائدة", 120, 6),
      SurahInfo(6, "Al-An'am", "الأنعام", 165, 7),
      SurahInfo(7, "Al-A'raf", "الأعراف", 206, 8),
      SurahInfo(8, "Al-Anfal", "الأنفال", 75, 9),
      SurahInfo(9, "At-Tawbah", "التوبة", 129, 10),
      SurahInfo(10, "Yunus", "يونس", 109, 11),
      SurahInfo(11, "Hud", "هود", 123, 11),
      SurahInfo(12, "Yusuf", "يوسف", 111, 12),
      SurahInfo(13, "Ar-Ra'd", "الرعد", 43, 13),
      SurahInfo(14, "Ibrahim", "إبراهيم", 52, 13),
      SurahInfo(15, "Al-Hijr", "الحجر", 99, 14),
      SurahInfo(16, "An-Nahl", "النحل", 128, 14),
      SurahInfo(17, "Al-Isra", "الإسراء", 111, 15),
      SurahInfo(18, "Al-Kahf", "الكهف", 110, 15),
      SurahInfo(19, "Maryam", "مريم", 98, 16),
      SurahInfo(20, "Taha", "طه", 135, 16),
      SurahInfo(21, "Al-Anbya", "الأنبياء", 112, 17),
      SurahInfo(22, "Al-Hajj", "الحج", 78, 17),
      SurahInfo(23, "Al-Mu'minun", "المؤمنون", 118, 18),
      SurahInfo(24, "An-Nur", "النور", 64, 18),
      SurahInfo(25, "Al-Furqan", "الفرقان", 77, 18),
      SurahInfo(26, "Ash-Shu'ara", "الشعراء", 227, 19),
      SurahInfo(27, "An-Naml", "النمل", 93, 19),
      SurahInfo(28, "Al-Qasas", "القصص", 88, 20),
      SurahInfo(29, "Al-'Ankabut", "العنكبوت", 69, 20),
      SurahInfo(30, "Ar-Rum", "الروم", 60, 21),
      SurahInfo(31, "Luqman", "لقمان", 34, 21),
      SurahInfo(32, "As-Sajdah", "السجدة", 30, 21),
      SurahInfo(33, "Al-Ahzab", "الأحزاب", 73, 21),
      SurahInfo(34, "Saba", "سبأ", 54, 22),
      SurahInfo(35, "Fatir", "فاطر", 45, 22),
      SurahInfo(36, "Ya-Sin", "يس", 83, 22),
      SurahInfo(37, "As-Saffat", "الصافات", 182, 23),
      SurahInfo(38, "Sad", "ص", 88, 23),
      SurahInfo(39, "Az-Zumar", "الزمر", 75, 23),
      SurahInfo(40, "Ghafir", "غافر", 85, 24),
      SurahInfo(41, "Fussilat", "فصلت", 54, 24),
      SurahInfo(42, "Ash-Shuraa", "الشورى", 53, 25),
      SurahInfo(43, "Az-Zukhruf", "الزخرف", 89, 25),
      SurahInfo(44, "Ad-Dukhan", "الدخان", 59, 25),
      SurahInfo(45, "Al-Jathiyah", "الجاثية", 37, 25),
      SurahInfo(46, "Al-Ahqaf", "الأحقاف", 35, 26),
      SurahInfo(47, "Muhammad", "محمد", 38, 26),
      SurahInfo(48, "Al-Fath", "الفتح", 29, 26),
      SurahInfo(49, "Al-Hujurat", "الحجرات", 18, 26),
      SurahInfo(50, "Qaf", "ق", 45, 26),
      SurahInfo(51, "Adh-Dhariyat", "الذاريات", 60, 26),
      SurahInfo(52, "At-Tur", "الطور", 49, 27),
      SurahInfo(53, "An-Najm", "النجم", 62, 27),
      SurahInfo(54, "Al-Qamar", "القمر", 55, 27),
      SurahInfo(55, "Ar-Rahman", "الرحمن", 78, 27),
      SurahInfo(56, "Al-Waqi'ah", "الواقعة", 96, 27),
      SurahInfo(57, "Al-Hadid", "الحديد", 29, 27),
      SurahInfo(58, "Al-Mujadila", "المجادلة", 22, 28),
      SurahInfo(59, "Al-Hashr", "الحشر", 24, 28),
      SurahInfo(60, "Al-Mumtahanah", "الممتحنة", 13, 28),
      SurahInfo(61, "As-Saf", "الصف", 14, 28),
      SurahInfo(62, "Al-Jumu'ah", "الجمعة", 11, 28),
      SurahInfo(63, "Al-Munafiqun", "المنافقون", 11, 28),
      SurahInfo(64, "At-Taghabun", "التغابن", 18, 28),
      SurahInfo(65, "At-Talaq", "الطلاق", 12, 28),
      SurahInfo(66, "At-Tahrim", "التحريم", 12, 28),
      SurahInfo(67, "Al-Mulk", "الملك", 30, 29),
      SurahInfo(68, "Al-Qalam", "القلم", 52, 29),
      SurahInfo(69, "Al-Haqqah", "الحاقة", 52, 29),
      SurahInfo(70, "Al-Ma'arij", "المعارج", 44, 29),
      SurahInfo(71, "Nuh", "نوح", 28, 29),
      SurahInfo(72, "Al-Jinn", "الجن", 28, 29),
      SurahInfo(73, "Al-Muzzammil", "المزمل", 20, 29),
      SurahInfo(74, "Al-Muddaththir", "المدثر", 56, 29),
      SurahInfo(75, "Al-Qiyamah", "القيامة", 40, 29),
      SurahInfo(76, "Al-Insan", "الإنسان", 31, 29),
      SurahInfo(77, "Al-Mursalat", "المرسلات", 50, 29),
      SurahInfo(78, "An-Naba", "النبأ", 40, 30),
      SurahInfo(79, "An-Nazi'at", "النازعات", 46, 30),
      SurahInfo(80, "'Abasa", "عبس", 42, 30),
      SurahInfo(81, "At-Takwir", "التكوير", 29, 30),
      SurahInfo(82, "Al-Infitar", "الإنفطار", 19, 30),
      SurahInfo(83, "Al-Mutaffifin", "المطففين", 36, 30),
      SurahInfo(84, "Al-Inshiqaq", "الإنشقاق", 25, 30),
      SurahInfo(85, "Al-Buruj", "البروج", 22, 30),
      SurahInfo(86, "At-Tariq", "الطارق", 17, 30),
      SurahInfo(87, "Al-A'la", "الأعلى", 19, 30),
      SurahInfo(88, "Al-Ghashiyah", "الغاشية", 26, 30),
      SurahInfo(89, "Al-Fajr", "الفجر", 30, 30),
      SurahInfo(90, "Al-Balad", "البلد", 20, 30),
      SurahInfo(91, "Ash-Shams", "الشمس", 15, 30),
      SurahInfo(92, "Al-Layl", "الليل", 21, 30),
      SurahInfo(93, "Ad-Duhaa", "الضحى", 11, 30),
      SurahInfo(94, "Ash-Sharh", "الشرح", 8, 30),
      SurahInfo(95, "At-Tin", "التين", 8, 30),
      SurahInfo(96, "Al-'Alaq", "العلق", 19, 30),
      SurahInfo(97, "Al-Qadr", "القدر", 5, 30),
      SurahInfo(98, "Al-Bayyinah", "البينة", 8, 30),
      SurahInfo(99, "Az-Zalzalah", "الزلزلة", 8, 30),
      SurahInfo(100, "Al-'Adiyat", "العاديات", 11, 30),
      SurahInfo(101, "Al-Qari'ah", "القارعة", 11, 30),
      SurahInfo(102, "At-Takathur", "التكاثر", 8, 30),
      SurahInfo(103, "Al-'Asr", "العصر", 3, 30),
      SurahInfo(104, "Al-Humazah", "الهمزة", 9, 30),
      SurahInfo(105, "Al-Fil", "الفيل", 5, 30),
      SurahInfo(106, "Quraysh", "قريش", 4, 30),
      SurahInfo(107, "Al-Ma'un", "الماعون", 7, 30),
      SurahInfo(108, "Al-Kawthar", "الكوثر", 3, 30),
      SurahInfo(109, "Al-Kafirun", "الكافرون", 6, 30),
      SurahInfo(110, "An-Nasr", "النصر", 3, 30),
      SurahInfo(111, "Al-Masad", "المسد", 5, 30),
      SurahInfo(112, "Al-Ikhlas", "الإخلاص", 4, 30),
      SurahInfo(113, "Al-Falaq", "الفلق", 5, 30),
      SurahInfo(114, "An-Nas", "الناس", 6, 30),
    )

  fun findByNumber(number: Int): SurahInfo =
    surahs.getOrElse((number - 1).coerceIn(0, surahs.lastIndex)) { surahs.first() }
}
