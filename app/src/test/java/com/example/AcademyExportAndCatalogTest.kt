package com.example

import com.example.export.SpreadsheetExporter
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
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyExportAndCatalogTest {

  @Test
  fun quranCatalogContainsAll114SurahsInOrder() {
    assertEquals(114, QuranCatalog.surahs.size)
    assertEquals("Al-Fatihah", QuranCatalog.findByNumber(1).englishName)
    assertEquals("An-Nas", QuranCatalog.findByNumber(114).englishName)
    assertEquals(286, QuranCatalog.findByNumber(2).ayahCount)
  }

  @Test
  fun xlsxExporterProducesValidFourSheetWorkbook() {
    val students =
      listOf(
        Student(
          id = "s1",
          userId = "u1",
          fullName = "Zayd & Tariq",
          track = LearningTrack.HIFZ.name,
          halqa = "Fajr Circle",
          currentJuz = 15L,
          currentSurahNumber = 18L,
          monthlyFee = 85.0,
          status = StudentStatus.ACTIVE.name,
        )
      )
    val logs =
      listOf(
        RecitationLog(
          id = "l1",
          userId = "u1",
          studentId = "s1",
          studentName = "Zayd & Tariq",
          sessionType = RecitationSessionType.SABAQ.name,
          surahNumber = 18L,
          ayahFrom = 1L,
          ayahTo = 10L,
          juzNumber = 15L,
          grade = RecitationGrade.MUMTAZ.name,
          sessionDate = "2026-12-12",
        )
      )
    val attendance =
      listOf(
        AttendanceRecord(
          id = "2026-12-12_s1",
          userId = "u1",
          studentId = "s1",
          studentName = "Zayd & Tariq",
          halqa = "Fajr Circle",
          sessionDate = "2026-12-12",
          status = AttendanceStatus.PRESENT.name,
        )
      )
    val fees =
      listOf(
        FeeRecord(
          id = "f1",
          userId = "u1",
          studentId = "s1",
          studentName = "Zayd & Tariq",
          billingMonth = "2026-12",
          amount = 85.0,
          status = FeeStatus.PAID.name,
          paymentMethod = PaymentMethod.CASH.name,
        )
      )

    val bytes =
      SpreadsheetExporter.buildXlsxBytes(
        academyName = "Al-Huda Quran Academy",
        students = students,
        logs = logs,
        attendance = attendance,
        fees = fees,
      )

    val entryNames = mutableSetOf<String>()
    var sheet1Xml = ""
    ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        entryNames.add(entry.name)
        if (entry.name == "xl/worksheets/sheet1.xml") {
          sheet1Xml = zis.readBytes().toString(Charsets.UTF_8)
        }
        entry = zis.nextEntry
      }
    }

    assertTrue(entryNames.contains("[Content_Types].xml"))
    assertTrue(entryNames.contains("xl/workbook.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet1.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet2.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet3.xml"))
    assertTrue(entryNames.contains("xl/worksheets/sheet4.xml"))
    assertTrue(sheet1Xml.contains("Zayd &amp; Tariq"))
  }
}
