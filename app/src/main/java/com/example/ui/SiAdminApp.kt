package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AppMetadata
import com.example.data.SiAdminRepository
import com.example.data.UiState
import com.example.data.signOutGoogle
import com.example.ui.components.AppFooterBar
import com.example.ui.components.BuildNotificationStrip
import com.example.ui.components.PillBottomNavigationBar
import com.example.ui.components.PillNavItem
import com.example.ui.components.PillNavigationRail
import com.example.ui.components.ReleaseHistoryDialog
import com.example.ui.screens.GlobalSearchSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JurnalScreen
import com.example.ui.screens.LainnyaScreen
import com.example.ui.screens.NilaiScreen
import com.example.ui.screens.PerangkatScreen
import com.google.firebase.auth.FirebaseUser

enum class AppTab(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    PERANGKAT("perangkat", "Perangkat", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    JURNAL("jurnal", "Jurnal", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    NILAI("nilai", "Nilai", Icons.Rounded.Grading, Icons.Outlined.Grading),
    LAINNYA("lainnya", "Lainnya", Icons.Rounded.GridView, Icons.Outlined.GridView)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiAdminApp(
    currentUser: FirebaseUser,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context, currentUser.uid) { SiAdminRepository(context) }
    val vm: SiAdminViewModel = viewModel(
        key = currentUser.uid,
        factory = SiAdminViewModel.factory(repository)
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val devicesState by vm.devicesState.collectAsStateWithLifecycle()
    val journalsState by vm.journalsState.collectAsStateWithLifecycle()
    val studentsState by vm.studentsState.collectAsStateWithLifecycle()
    val assessmentsState by vm.assessmentsState.collectAsStateWithLifecycle()
    val selectedGrade by vm.selectedGrade.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategoryFilter.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showReleaseDialog by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var pendingPerangkatAction by remember { mutableStateOf<String?>(null) }
    var pendingNilaiSubTab by remember { mutableStateOf<Int?>(null) }
    var pendingNilaiAction by remember { mutableStateOf<String?>(null) }
    var isNotificationDismissed by remember(context) {
        mutableStateOf(AppMetadata.isBuildNotificationDismissed(context))
    }
    val snackbarHostState = remember { SnackbarHostState() }

    val navItems = remember {
        AppTab.entries.map {
            PillNavItem(
                id = it.id,
                label = it.label,
                selectedIcon = it.selectedIcon,
                unselectedIcon = it.unselectedIcon
            )
        }
    }

    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back gesture from secondary tabs returns to Beranda
    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    val rawProfile = (profileState as? UiState.Success)?.data
    val profile = remember(rawProfile, context) {
        com.example.core.SchoolIdentity.effective(rawProfile, context)
    }
    val devices = (devicesState as? UiState.Success)?.data.orEmpty()
    val journals = (journalsState as? UiState.Success)?.data.orEmpty()
    val students = (studentsState as? UiState.Success)?.data.orEmpty()
    val assessments = (assessmentsState as? UiState.Success)?.data.orEmpty()

    val isInitialLoading = devicesState is UiState.Loading &&
        journalsState is UiState.Loading &&
        studentsState is UiState.Loading

    val firstError = listOfNotNull(
        (profileState as? UiState.Error)?.message,
        (devicesState as? UiState.Error)?.message,
        (journalsState as? UiState.Error)?.message,
        (studentsState as? UiState.Error)?.message,
        (assessmentsState as? UiState.Error)?.message
    ).firstOrNull()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    ),
                    title = {
                        Column {
                            Text(
                                text = when (currentTab) {
                                    AppTab.HOME -> AppMetadata.APP_NAME
                                    AppTab.PERANGKAT -> "Perangkat Ajar SMP"
                                    AppTab.JURNAL -> "Jurnal Mengajar"
                                    AppTab.NILAI -> "Nilai & Kehadiran"
                                    AppTab.LAINNYA -> "Lainnya"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (currentTab) {
                                    AppTab.HOME -> "Bahasa Indonesia • Kurikulum Merdeka"
                                    AppTab.PERANGKAT -> "Dikelompokkan per Kelas 7, 8 & 9"
                                    AppTab.JURNAL -> "Catatan Harian Siap Cetak"
                                    AppTab.NILAI -> "Formatif • Sumatif • STS • SAS"
                                    AppTab.LAINNYA -> "Identitas, Cetak Bundel & ${AppMetadata.PACKAGE_STANDARD_NAME}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSearchSheet = true },
                            modifier = Modifier.testTag("topbar_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Pencarian cepat lintas modul",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { showReleaseDialog = true },
                            modifier = Modifier.testTag("topbar_release_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NewReleases,
                                contentDescription = "Info versi dan build",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                    if (!useRail) {
                        PillBottomNavigationBar(
                            items = navItems,
                            selectedId = currentTab.id,
                            onSelect = { id ->
                                AppTab.entries.firstOrNull { it.id == id }?.let { currentTab = it }
                            }
                        )
                    }
                    // Standar PAKETAPLIKASI.MD: Notifikasi Build (hilang setelah diklik) + Footer Rata Tengah + Cek Update
                    AnimatedVisibility(visible = !isNotificationDismissed) {
                        BuildNotificationStrip(
                            onClick = {
                                AppMetadata.dismissBuildNotification(context)
                                isNotificationDismissed = true
                                showReleaseDialog = true
                            }
                        )
                    }
                    AppFooterBar(
                        profile = profile,
                        onCheckUpdate = {
                            AppMetadata.dismissBuildNotification(context)
                            isNotificationDismissed = true
                            showReleaseDialog = true
                            vm.emitMessage("Anda menggunakan versi terbaru ${AppMetadata.versionBadgeText()}.")
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    PillNavigationRail(
                        items = navItems,
                        selectedId = currentTab.id,
                        onSelect = { id ->
                            AppTab.entries.firstOrNull { it.id == id }?.let { currentTab = it }
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (isBusy) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (firstError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = firstError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (isInitialLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                Text(
                                    text = "Menyinkronkan data cloud...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                teacherEmail = currentUser.email,
                                profile = profile,
                                devices = devices,
                                journals = journals,
                                students = students,
                                assessments = assessments,
                                onOpenGradePerangkat = { grade ->
                                    vm.selectGrade(grade)
                                    currentTab = AppTab.PERANGKAT
                                },
                                onOpenJurnal = { currentTab = AppTab.JURNAL },
                                onOpenNilai = { currentTab = AppTab.NILAI },
                                onOpenProfileSettings = { currentTab = AppTab.LAINNYA },
                                onSeedAllPrompt = { grade -> vm.seedTemplatesForGrade(grade) },
                                onNotify = { vm.emitMessage(it) },
                                onSaveAssessment = vm::saveAssessment
                            )

                            AppTab.PERANGKAT -> PerangkatScreen(
                                selectedGrade = selectedGrade,
                                selectedCategory = selectedCategory,
                                profile = profile,
                                devices = devices,
                                onSelectGrade = vm::selectGrade,
                                onSelectCategory = vm::selectCategoryFilter,
                                onSaveDevice = vm::saveDevice,
                                onDeleteDevice = vm::deleteDevice,
                                onSeedTemplates = vm::seedTemplatesForGrade,
                                onNotify = vm::emitMessage,
                                pendingAction = pendingPerangkatAction,
                                onActionConsumed = { pendingPerangkatAction = null },
                                journals = journals,
                                onOpenJurnal = { currentTab = AppTab.JURNAL }
                            )

                            AppTab.JURNAL -> JurnalScreen(
                                profile = profile,
                                journals = journals,
                                onSaveJournal = vm::saveJournal,
                                onDeleteJournal = vm::deleteJournal,
                                onNotify = vm::emitMessage
                            )

                            AppTab.NILAI -> NilaiScreen(
                                profile = profile,
                                students = students,
                                assessments = assessments,
                                onSaveStudent = vm::saveStudent,
                                onDeleteStudent = vm::deleteStudent,
                                onImportStudents = vm::importStudents,
                                onSaveAssessment = vm::saveAssessment,
                                onDeleteAssessment = vm::deleteAssessment,
                                onNotify = vm::emitMessage,
                                pendingSubTab = pendingNilaiSubTab,
                                pendingAction = pendingNilaiAction,
                                onNavigationConsumed = {
                                    pendingNilaiSubTab = null
                                    pendingNilaiAction = null
                                },
                                devices = devices,
                                journals = journals,
                                onOpenJurnal = { currentTab = AppTab.JURNAL }
                            )

                            AppTab.LAINNYA -> LainnyaScreen(
                                userEmail = currentUser.email,
                                userDisplayName = currentUser.displayName,
                                profile = profile,
                                profileExistsAlready = rawProfile != null,
                                devices = devices,
                                journals = journals,
                                students = students,
                                assessments = assessments,
                                onSaveStudent = vm::saveStudent,
                                onDeleteStudent = vm::deleteStudent,
                                onSaveAssessment = vm::saveAssessment,
                                onSaveProfile = { p, exists ->
                                    com.example.core.SchoolIdentity.saveLocalCache(context, p)
                                    vm.saveProfile(p, exists)
                                },
                                onShowReleaseHistory = { showReleaseDialog = true },
                                onSignOut = {
                                    signOutGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                },
                                onNotify = vm::emitMessage,
                                onOpenJurnal = { currentTab = AppTab.JURNAL }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReleaseDialog) {
        ReleaseHistoryDialog(onDismiss = { showReleaseDialog = false })
    }

    if (showSearchSheet) {
        GlobalSearchSheet(
            devices = devices,
            journals = journals,
            students = students,
            assessments = assessments,
            onNavigate = { route ->
                route.grade?.let { vm.selectGrade(it) }
                when (route.targetTab) {
                    "perangkat" -> {
                        pendingPerangkatAction = route.openAction
                        currentTab = AppTab.PERANGKAT
                    }
                    "jurnal" -> currentTab = AppTab.JURNAL
                    "nilai" -> {
                        pendingNilaiSubTab = route.nilaiSubTab
                        pendingNilaiAction = route.openAction
                        currentTab = AppTab.NILAI
                    }
                    else -> currentTab = AppTab.HOME
                }
            },
            onDismiss = { showSearchSheet = false }
        )
    }
}
