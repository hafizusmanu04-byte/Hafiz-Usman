package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceStatus
import com.example.model.FeeStatus
import com.example.model.LearningTrack
import com.example.model.RecitationGrade
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusExcused
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPresent

@Composable
fun IslamicHeroBanner(
  academyName: String,
  teacherName: String,
  subtitle: String,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val tertiary = MaterialTheme.colorScheme.tertiary
  val gold = MaterialTheme.colorScheme.secondary

  Card(
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(primary, primary.copy(alpha = 0.88f), tertiary)
            )
          )
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        val starCenter = Offset(size.width * 0.88f, size.height * 0.28f)
        for (i in 1..4) {
          drawCircle(
            color = gold.copy(alpha = 0.22f),
            radius = i * 32f,
            center = starCenter,
            style = Stroke(width = 2f),
          )
        }
        drawCircle(
          color = Color.White.copy(alpha = 0.06f),
          radius = 120f,
          center = Offset(size.width * 0.08f, size.height * 0.92f),
        )
      }

      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
              fontFamily = ArabicFontFamily,
              fontSize = 18.sp,
              color = Color(0xFFF3D58D),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = academyName,
              style = MaterialTheme.typography.headlineSmall,
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Coordinator: $teacherName · $subtitle",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f),
            )
          }

          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("academy_settings_button"),
          ) {
            Surface(
              shape = CircleShape,
              color = Color.White.copy(alpha = 0.16f),
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Settings,
                  contentDescription = "Academy settings and account",
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun KpiMetricCard(
  title: String,
  value: String,
  caption: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = containerColor,
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = caption,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun TrackBadge(track: LearningTrack, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (track) {
      LearningTrack.HIFZ ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
      LearningTrack.NAZRA ->
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
      LearningTrack.TAJWEED ->
        MaterialTheme.colorScheme.secondaryContainer to
          MaterialTheme.colorScheme.onSecondaryContainer
      LearningTrack.QAIDA ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
  Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = modifier) {
    Text(
      text = "${track.label} · ${track.arabicLabel}",
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun GradeBadge(grade: RecitationGrade, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (grade) {
      RecitationGrade.MUMTAZ -> StatusPresent.copy(alpha = 0.14f) to StatusPresent
      RecitationGrade.JAYYID_JIDDAN ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
      RecitationGrade.JAYYID -> StatusLate.copy(alpha = 0.14f) to StatusLate
      RecitationGrade.NEEDS_REVIEW -> StatusAbsent.copy(alpha = 0.14f) to StatusAbsent
    }
  Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = modifier) {
    Text(
      text = grade.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun FeeStatusBadge(status: FeeStatus, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (status) {
      FeeStatus.PAID -> StatusPresent.copy(alpha = 0.14f) to StatusPresent
      FeeStatus.PARTIAL -> StatusLate.copy(alpha = 0.14f) to StatusLate
      FeeStatus.PENDING -> StatusAbsent.copy(alpha = 0.14f) to StatusAbsent
      FeeStatus.WAIVED -> StatusExcused.copy(alpha = 0.14f) to StatusExcused
    }
  Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = modifier) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun AttendanceColor(status: AttendanceStatus): Color =
  when (status) {
    AttendanceStatus.PRESENT -> StatusPresent
    AttendanceStatus.LATE -> StatusLate
    AttendanceStatus.ABSENT -> StatusAbsent
    AttendanceStatus.EXCUSED -> StatusExcused
  }

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  body: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  actionTestTag: String = "empty_action_button",
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (!actionLabel.isNullOrBlank() && onAction != null) {
        Spacer(Modifier.height(18.dp))
        Button(
          onClick = onAction,
          modifier = Modifier.testTag(actionTestTag),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun LoadingPane(label: String = "Loading academy records...") {
  Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(12.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun ErrorBannerCard(message: String, modifier: Modifier = Modifier) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.ErrorOutline,
        contentDescription = "Error",
        tint = MaterialTheme.colorScheme.onErrorContainer,
      )
      Spacer(Modifier.width(12.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onErrorContainer,
      )
    }
  }
}

@Composable
fun AcademySettingsDialog(
  currentAcademyName: String,
  userEmail: String,
  onSaveAcademyName: (String) -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  var nameInput by remember(currentAcademyName) { mutableStateOf(currentAcademyName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Academy Profile", style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Signed in as $userEmail",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = nameInput,
          onValueChange = { if (it.length <= 100) nameInput = it },
          label = { Text("Academy / Halqa Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("academy_name_input"),
        )
        OutlinedButton(
          onClick = {
            onDismiss()
            onSignOut()
          },
          modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
        ) {
          Text("Sign out of Google Account")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (nameInput.isNotBlank()) {
            onSaveAcademyName(nameInput.trim())
            onDismiss()
          }
        },
        enabled = nameInput.isNotBlank(),
        modifier = Modifier.testTag("save_academy_name_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

@Composable
fun QuickActionChip(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    modifier = modifier.clickable(onClick = onClick).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
