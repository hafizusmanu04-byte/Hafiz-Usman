package com.example.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.AttendanceRecord
import com.example.model.FeeRecord
import com.example.model.QuranCatalog
import com.example.model.RecitationLog
import com.example.model.Student
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object SpreadsheetExporter {

  fun buildXlsxBytes(
    academyName: String,
    students: List<Student>,
    logs: List<RecitationLog>,
    attendance: List<AttendanceRecord>,
    fees: List<FeeRecord>,
  ): ByteArray {
    val bos = ByteArrayOutputStream()
    ZipOutputStream(bos).use { zip ->
      writeEntry(zip, "[Content_Types].xml", contentTypesXml())
      writeEntry(zip, "_rels/.rels", rootRelsXml())
      writeEntry(zip, "xl/workbook.xml", workbookXml())
      writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
      writeEntry(zip, "xl/styles.xml", stylesXml())

      val studentRows =
        listOf(
          listOf(
            "Academy",
            "Student Name",
            "Track",
            "Halqa",
            "Current Juz",
            "Current Surah",
            "Monthly Fee",
            "Status",
            "Guardian",
            "Guardian Phone",
            "Notes",
          )
        ) +
          students.map { s ->
            val surah = QuranCatalog.findByNumber(s.currentSurahNumber.toInt())
            listOf(
              academyName,
              s.fullName,
              s.trackEnum.label,
              s.halqa,
              s.currentJuz.toString(),
              "${surah.number}. ${surah.englishName} (${surah.arabicName})",
              String.format("%.2f", s.monthlyFee),
              s.statusEnum.label,
              s.guardianName,
              s.guardianPhone,
              s.notes,
            )
          }

      val logRows =
        listOf(
          listOf(
            "Date",
            "Student Name",
            "Session Type",
            "Surah",
            "Ayah From",
            "Ayah To",
            "Juz",
            "Grade",
            "Notes",
          )
        ) +
          logs.map { l ->
            val surah = QuranCatalog.findByNumber(l.surahNumber.toInt())
            listOf(
              l.sessionDate,
              l.studentName,
              l.sessionTypeEnum.label,
              "${surah.number}. ${surah.englishName}",
              l.ayahFrom.toString(),
              l.ayahTo.toString(),
              l.juzNumber.toString(),
              l.gradeEnum.label,
              l.notes,
            )
          }

      val attendanceRows =
        listOf(listOf("Date", "Student Name", "Halqa", "Status", "Note")) +
          attendance.map { a ->
            listOf(a.sessionDate, a.studentName, a.halqa, a.statusEnum.label, a.note)
          }

      val feeRows =
        listOf(
          listOf("Month", "Student Name", "Amount", "Status", "Payment Method", "Note")
        ) +
          fees.map { f ->
            listOf(
              f.billingMonth,
              f.studentName,
              String.format("%.2f", f.amount),
              f.statusEnum.label,
              f.paymentMethodEnum.label,
              f.note,
            )
          }

      writeEntry(zip, "xl/worksheets/sheet1.xml", sheetXml(studentRows))
      writeEntry(zip, "xl/worksheets/sheet2.xml", sheetXml(logRows))
      writeEntry(zip, "xl/worksheets/sheet3.xml", sheetXml(attendanceRows))
      writeEntry(zip, "xl/worksheets/sheet4.xml", sheetXml(feeRows))
    }
    return bos.toByteArray()
  }

  fun buildCsvString(
    students: List<Student>,
    logs: List<RecitationLog>,
    attendance: List<AttendanceRecord>,
    fees: List<FeeRecord>,
  ): String = buildString {
    appendLine("SECTION,COL1,COL2,COL3,COL4,COL5,COL6,COL7,COL8")
    students.forEach { s ->
      val surah = QuranCatalog.findByNumber(s.currentSurahNumber.toInt())
      appendCsvRow(
        listOf(
          "STUDENT",
          s.fullName,
          s.trackEnum.label,
          s.halqa,
          "Juz ${s.currentJuz}",
          surah.englishName,
          String.format("%.2f", s.monthlyFee),
          s.statusEnum.label,
          s.guardianPhone,
        )
      )
    }
    logs.forEach { l ->
      val surah = QuranCatalog.findByNumber(l.surahNumber.toInt())
      appendCsvRow(
        listOf(
          "RECITATION",
          l.sessionDate,
          l.studentName,
          l.sessionTypeEnum.label,
          surah.englishName,
          "${l.ayahFrom}-${l.ayahTo}",
          "Juz ${l.juzNumber}",
          l.gradeEnum.label,
          l.notes,
        )
      )
    }
    attendance.forEach { a ->
      appendCsvRow(
        listOf("ATTENDANCE", a.sessionDate, a.studentName, a.halqa, a.statusEnum.label, a.note, "", "", "")
      )
    }
    fees.forEach { f ->
      appendCsvRow(
        listOf(
          "FEE",
          f.billingMonth,
          f.studentName,
          String.format("%.2f", f.amount),
          f.statusEnum.label,
          f.paymentMethodEnum.label,
          f.note,
          "",
          "",
        )
      )
    }
  }

  fun writeXlsxToStream(
    outputStream: OutputStream,
    academyName: String,
    students: List<Student>,
    logs: List<RecitationLog>,
    attendance: List<AttendanceRecord>,
    fees: List<FeeRecord>,
  ) {
    val bytes = buildXlsxBytes(academyName, students, logs, attendance, fees)
    outputStream.use { it.write(bytes) }
  }

  fun createShareIntent(
    context: Context,
    fileName: String,
    mimeType: String,
    bytes: ByteArray,
  ): Intent {
    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val targetFile = File(exportDir, fileName)
    targetFile.writeBytes(bytes)
    val uri: Uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Al-Huda Quran Academy Report")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    return Intent.createChooser(sendIntent, "Share Academy Report")
  }

  private fun StringBuilder.appendCsvRow(cells: List<String>) {
    appendLine(
      cells.joinToString(",") { cell ->
        val escaped = cell.replace("\"", "\"\"")
        "\"$escaped\""
      }
    )
  }

  private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
    zip.putNextEntry(ZipEntry(name))
    zip.write(content.toByteArray(Charsets.UTF_8))
    zip.closeEntry()
  }

  private fun escapeXml(value: String): String =
    buildString(value.length) {
      value.forEach { ch ->
        when (ch) {
          '&' -> append("&amp;")
          '<' -> append("&lt;")
          '>' -> append("&gt;")
          '"' -> append("&quot;")
          '\'' -> append("&apos;")
          else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') append(ch)
        }
      }
    }

  private fun columnRef(colIndex: Int): String {
    var n = colIndex
    val sb = StringBuilder()
    while (n >= 0) {
      sb.append(('A'.code + (n % 26)).toChar())
      n = (n / 26) - 1
    }
    return sb.reverse().toString()
  }

  private fun sheetXml(rows: List<List<String>>): String = buildString {
    append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
    append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
    rows.forEachIndexed { rowIdx, cells ->
      val rowNum = rowIdx + 1
      append("""<row r="$rowNum">""")
      cells.forEachIndexed { colIdx, text ->
        val ref = "${columnRef(colIdx)}$rowNum"
        val styleAttr = if (rowIdx == 0) """ s="1"""" else ""
        append("""<c r="$ref" t="inlineStr"$styleAttr><is><t>${escapeXml(text)}</t></is></c>""")
      }
      append("</row>")
    }
    append("</sheetData></worksheet>")
  }

  private fun contentTypesXml(): String =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet4.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

  private fun rootRelsXml(): String =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

  private fun workbookXml(): String =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Students" sheetId="1" r:id="rId1"/>
    <sheet name="Recitation Logs" sheetId="2" r:id="rId2"/>
    <sheet name="Attendance" sheetId="3" r:id="rId3"/>
    <sheet name="Tuition Fees" sheetId="4" r:id="rId4"/>
  </sheets>
</workbook>"""

  private fun workbookRelsXml(): String =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
  <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet4.xml"/>
  <Relationship Id="rId5" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

  private fun stylesXml(): String =
    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0F5132"/></patternFill></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>"""
}
