package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.AcademyRepository
import com.example.model.FeeRecord
import com.example.model.Student
import com.example.ui.components.AcademySettingsDialog
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.AddFeeRecordDialog
import com.example.ui.components.AddRecitationLogDialog
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.AlHudaTheme
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_STUDENTS = "students"
const val ROUTE_ATTENDANCE = "attendance"
const val ROUTE_REPORTS = "reports"
const val ROUTE_STUDENT_DETAIL = "student_detail"

private data class NavDestinationItem(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopDestinations =
  listOf(
    NavDestinationItem(
      route = ROUTE_DASHBOARD,
      labelRes = R.string.nav_dashboard,
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_dashboard",
    ),
    NavDestinationItem(
      route = ROUTE_STUDENTS,
      labelRes = R.string.nav_students,
      selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
      unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
      testTag = "nav_students",
    ),
    NavDestinationItem(
      route = ROUTE_ATTENDANCE,
      labelRes = R.string.nav_attendance,
      selectedIcon = Icons.Filled.CalendarMonth,
      unselectedIcon = Icons.Outlined.CalendarMonth,
      testTag = "nav_attendance",
    ),
    NavDestinationItem(
      route = ROUTE_REPORTS,
      labelRes = R.string.nav_reports,
      selectedIcon = Icons.Filled.TableChart,
      unselectedIcon = Icons.Outlined.TableChart,
      testTag = "nav_reports",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { AlHudaTheme { AppContent() } }
  }
}

@Composable
fun AppContent() {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
  } else {
    key(user.uid) {
      AlHudaAcademyApp(
        currentUserId = user.uid,
        userEmail = user.email.orEmpty(),
      )
    }
  }
}

@Composable
fun AlHudaAcademyApp(currentUserId: String, userEmail: String) {
  val viewModel: AcademyViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            AcademyViewModel(AcademyRepository(db), currentUserId)
          }
        },
    )

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
  val logsState by viewModel.recitationLogsState.collectAsStateWithLifecycle()
  val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
  val feesState by viewModel.feeRecordsState.collectAsStateWithLifecycle()
  val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
  val selectedBillingMonth by viewModel.selectedBillingMonth.collectAsStateWithLifecycle()
  val studentSearch by viewModel.studentSearch.collectAsStateWithLifecycle()
  val selectedTrackFilter by viewModel.selectedTrackFilter.collectAsStateWithLifecycle()
  val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeFeedbackMessage()
    }
  }

  var showSettingsDialog by remember { mutableStateOf(false) }
  var showStudentDialog by remember { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<Student?>(null) }
  var showRecitationDialog by remember { mutableStateOf(false) }
  var recitationStudent by remember { mutableStateOf<Student?>(null) }
  var showFeeDialog by remember { mutableStateOf(false) }
  var editingFee by remember { mutableStateOf<FeeRecord?>(null) }
  var feeStudent by remember { mutableStateOf<Student?>(null) }

  val students = (studentsState as? UiState.Success)?.data.orEmpty()
  val logs = (logsState as? UiState.Success)?.data.orEmpty()
  val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
  val fees = (feesState as? UiState.Success)?.data.orEmpty()
  val academyName =
    (profileState as? UiState.Success)?.data?.academyName ?: "Al-Huda Quran Academy"

  if (showSettingsDialog) {
    AcademySettingsDialog(
      currentAcademyName = academyName,
      userEmail = userEmail.ifBlank { "Google Account" },
      onSaveAcademyName = { viewModel.updateAcademyName(it) },
      onSignOut = { signOut(credentialManager, scope) },
      onDismiss = { showSettingsDialog = false },
    )
  }

  if (showStudentDialog) {
    AddEditStudentDialog(
      existingStudent = editingStudent,
      onSave = {
        studentId,
        fullName,
        guardianName,
        guardianPhone,
        track,
        halqa,
        currentJuz,
        currentSurahNumber,
        monthlyFee,
        status,
        notes ->
        viewModel.saveStudent(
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
      },
      onDismiss = {
        showStudentDialog = false
        editingStudent = null
      },
    )
  }

  if (showRecitationDialog) {
    AddRecitationLogDialog(
      students = students,
      preselectedStudent = recitationStudent,
      onSave = {
        stu,
        sessionType,
        surahNum,
        ayahFrom,
        ayahTo,
        juzNum,
        grade,
        date,
        notes,
        advance ->
        viewModel.addRecitationLog(
          student = stu,
          sessionType = sessionType,
          surahNumber = surahNum,
          ayahFrom = ayahFrom,
          ayahTo = ayahTo,
          juzNumber = juzNum,
          grade = grade,
          sessionDate = date,
          notes = notes,
          advanceStudentPosition = advance,
        )
      },
      onDismiss = {
        showRecitationDialog = false
        recitationStudent = null
      },
    )
  }

  if (showFeeDialog) {
    AddFeeRecordDialog(
      students = students,
      defaultMonth = selectedBillingMonth,
      existingRecord = editingFee,
      preselectedStudent = feeStudent,
      onSave = { feeId, stu, month, amount, status, method, note ->
        viewModel.saveFeeRecord(feeId, stu, month, amount, status, method, note)
      },
      onDismiss = {
        showFeeDialog = false
        editingFee = null
        feeStudent = null
      },
    )
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val showTopNavigation = TopDestinations.any { it.route == currentRoute }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail && showTopNavigation) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail && showTopNavigation) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("${dest.testTag}_rail"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(navController = navController, startDestination = ROUTE_DASHBOARD) {
            composable(ROUTE_DASHBOARD) {
              DashboardScreen(
                profileState = profileState,
                studentsState = studentsState,
                logsState = logsState,
                attendanceState = attendanceState,
                feesState = feesState,
                onOpenSettings = { showSettingsDialog = true },
                onEnrollStudent = {
                  editingStudent = null
                  showStudentDialog = true
                },
                onLogRecitation = {
                  if (students.isEmpty()) {
                    viewModel.showFeedback("Enroll a student first before logging recitation.")
                  } else {
                    recitationStudent = null
                    showRecitationDialog = true
                  }
                },
                onNavigateToAttendance = { navigateTopLevel(ROUTE_ATTENDANCE) },
                onNavigateToReports = { navigateTopLevel(ROUTE_REPORTS) },
                onOpenStudentDetail = { stuId ->
                  navController.navigate("$ROUTE_STUDENT_DETAIL/$stuId")
                },
              )
            }

            composable(ROUTE_STUDENTS) {
              StudentsScreen(
                studentsState = studentsState,
                searchQuery = studentSearch,
                selectedTrack = selectedTrackFilter,
                onSearchChange = viewModel::setStudentSearch,
                onTrackFilterChange = viewModel::setTrackFilter,
                onEnrollStudent = {
                  editingStudent = null
                  showStudentDialog = true
                },
                onSelectStudent = { stu ->
                  navController.navigate("$ROUTE_STUDENT_DETAIL/${stu.id}")
                },
              )
            }

            composable(
              route = "$ROUTE_STUDENT_DETAIL/{studentId}",
              arguments = listOf(navArgument("studentId") { type = NavType.StringType }),
            ) { backStackEntry ->
              val studentId = backStackEntry.arguments?.getString("studentId").orEmpty()
              val student = students.firstOrNull { it.id == studentId }
              StudentDetailScreen(
                student = student,
                logs = logs,
                attendance = attendance,
                fees = fees,
                onBack = { navController.popBackStack() },
                onEditStudent = { stu ->
                  editingStudent = stu
                  showStudentDialog = true
                },
                onDeleteStudent = { id -> viewModel.deleteStudent(id) },
                onLogRecitation = { stu ->
                  recitationStudent = stu
                  showRecitationDialog = true
                },
                onDeleteRecitation = { logId -> viewModel.deleteRecitationLog(logId) },
                onRecordFee = { stu ->
                  editingFee = null
                  feeStudent = stu
                  showFeeDialog = true
                },
              )
            }

            composable(ROUTE_ATTENDANCE) {
              AttendanceScreen(
                studentsState = studentsState,
                attendanceState = attendanceState,
                selectedDate = selectedDate,
                onShiftDate = viewModel::shiftSelectedDate,
                onResetToday = viewModel::setSelectedDateToToday,
                onMarkAttendance = { stu, status ->
                  viewModel.markAttendance(stu, selectedDate, status)
                },
                onMarkAllPresent = { active -> viewModel.markAllPresent(active, selectedDate) },
                onEnrollStudent = {
                  editingStudent = null
                  showStudentDialog = true
                },
              )
            }

            composable(ROUTE_REPORTS) {
              ReportsScreen(
                profileState = profileState,
                studentsState = studentsState,
                logsState = logsState,
                attendanceState = attendanceState,
                feesState = feesState,
                selectedBillingMonth = selectedBillingMonth,
                onShiftMonth = viewModel::shiftBillingMonth,
                onAddFeeRecord = {
                  editingFee = null
                  feeStudent = null
                  showFeeDialog = true
                },
                onEditFeeRecord = { fee ->
                  editingFee = fee
                  feeStudent = null
                  showFeeDialog = true
                },
                onDeleteFeeRecord = { id -> viewModel.deleteFeeRecord(id) },
              )
            }
          }
        }
      }
    }
  }
}
