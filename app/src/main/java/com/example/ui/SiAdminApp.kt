package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import com.example.ui.components.ReleaseHistoryDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JurnalScreen
import com.example.ui.screens.LainnyaScreen
import com.example.ui.screens.NilaiScreen
import com.example.ui.screens.PerangkatScreen
import com.google.firebase.auth.FirebaseUser

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    PERANGKAT("Perangkat", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    JURNAL("Jurnal", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    NILAI("Nilai", Icons.Rounded.Grading, Icons.Outlined.Grading),
    LAINNYA("Lainnya", Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz)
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
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back gesture from secondary tabs returns to Home
    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    val profile = (profileState as? UiState.Success)?.data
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
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                    // Standar PAKETAPLIKASI.MD: Notifikasi Build (di atas footer) + Footer Aplikasi
                    BuildNotificationStrip(onClick = { showReleaseDialog = true })
                    AppFooterBar()
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(84.dp)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                                onNotify = { vm.emitMessage(it) }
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
                                onNotify = vm::emitMessage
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
                                onSaveAssessment = vm::saveAssessment,
                                onDeleteAssessment = vm::deleteAssessment,
                                onNotify = vm::emitMessage
                            )

                            AppTab.LAINNYA -> LainnyaScreen(
                                userEmail = currentUser.email,
                                userDisplayName = currentUser.displayName,
                                profile = profile,
                                devices = devices,
                                journals = journals,
                                assessments = assessments,
                                onSaveProfile = { p, exists -> vm.saveProfile(p, exists) },
                                onShowReleaseHistory = { showReleaseDialog = true },
                                onSignOut = {
                                    signOutGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                },
                                onNotify = vm::emitMessage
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
}
