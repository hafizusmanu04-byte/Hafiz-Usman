package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningTrack
import com.example.model.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingPane
import com.example.ui.components.TrackBadge
import com.example.ui.theme.ArabicFontFamily
import com.example.viewmodel.UiState

@Composable
fun StudentsScreen(
  studentsState: UiState<List<Student>>,
  searchQuery: String,
  selectedTrack: LearningTrack?,
  onSearchChange: (String) -> Unit,
  onTrackFilterChange: (LearningTrack?) -> Unit,
  onEnrollStudent: () -> Unit,
  onSelectStudent: (Student) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      FloatingActionButton(
        onClick = onEnrollStudent,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_enroll_student"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Enroll student")
      }
    },
  ) { innerPadding ->
    when (studentsState) {
      is UiState.Loading -> LoadingPane("Loading enrolled students...")
      is UiState.Error -> {
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
          ErrorBannerCard(studentsState.message)
        }
      }
      is UiState.Success -> {
        val allStudents = studentsState.data
        val filtered =
          allStudents.filter { stu ->
            val matchesTrack = selectedTrack == null || stu.trackEnum == selectedTrack
            val q = searchQuery.trim().lowercase()
            val matchesQuery =
              q.isEmpty() ||
                stu.fullName.lowercase().contains(q) ||
                stu.halqa.lowercase().contains(q) ||
                stu.guardianName.lowercase().contains(q)
            matchesTrack && matchesQuery
          }

        LazyColumn(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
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
                text = "Students & Halqas",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search by student, halqa, or guardian...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("student_search_input"),
              )
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected = selectedTrack == null,
                  onClick = { onTrackFilterChange(null) },
                  label = { Text("All (${allStudents.size})") },
                )
                LearningTrack.entries.forEach { track ->
                  val count = allStudents.count { it.trackEnum == track }
                  FilterChip(
                    selected = selectedTrack == track,
                    onClick = {
                      onTrackFilterChange(if (selectedTrack == track) null else track)
                    },
                    label = { Text("${track.label} ($count)") },
                  )
                }
              }
            }
          }

          if (filtered.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.PersonAdd,
                title =
                  if (allStudents.isEmpty()) "No Students Enrolled"
                  else "No Matching Students",
                body =
                  if (allStudents.isEmpty())
                    "Tap the + button to enroll a student and assign their Halqa, Juz, and Surah."
                  else "Try clearing your search or track filter.",
                actionLabel = if (allStudents.isEmpty()) "Enroll Student" else null,
                onAction = if (allStudents.isEmpty()) onEnrollStudent else null,
                actionTestTag = "empty_students_enroll_button",
                modifier = Modifier.widthIn(max = 840.dp),
              )
            }
          } else {
            items(filtered, key = { it.id }) { student ->
              StudentRosterCard(
                student = student,
                onClick = { onSelectStudent(student) },
                modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp),
              )
            }
          }

          item { Spacer(Modifier.height(72.dp)) }
        }
      }
    }
  }
}

@Composable
private fun StudentRosterCard(
  student: Student,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val surah = student.surahInfo
  val progress = (student.currentJuz.toFloat() / 30f).coerceIn(0f, 1f)

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.clickable(onClick = onClick).testTag("student_card_${student.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = student.fullName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(2.dp))
          Text(
            text = "${student.halqa} · ${student.statusEnum.label}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = surah.arabicName,
          fontFamily = ArabicFontFamily,
          fontSize = 22.sp,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TrackBadge(track = student.trackEnum)
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "Juz ${student.currentJuz}/30 · ${surah.englishName}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(6.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
      )
    }
  }
}
