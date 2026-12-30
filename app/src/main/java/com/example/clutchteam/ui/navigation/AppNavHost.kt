package com.example.clutchteam.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.clutchteam.AppContainer
import com.example.clutchteam.SessionState
import com.example.clutchteam.ui.auth.LoginScreen
import com.example.clutchteam.ui.auth.LoginViewModel
import com.example.clutchteam.ui.auth.RegisterScreen
import com.example.clutchteam.ui.auth.RegisterViewModel
import com.example.clutchteam.ui.common.LoadingScreen
import com.example.clutchteam.ui.home.HomeScreen
import com.example.clutchteam.ui.profile.ProfileScreen
import com.example.clutchteam.ui.profile.ProfileViewModel
import com.example.clutchteam.ui.scrim.HomeViewModel
import com.example.clutchteam.ui.scrim.NoteFormScreen
import com.example.clutchteam.ui.scrim.NoteFormViewModel
import com.example.clutchteam.ui.scrim.ResultFormScreen
import com.example.clutchteam.ui.scrim.ResultFormViewModel
import com.example.clutchteam.ui.scrim.ScrimDetailScreen
import com.example.clutchteam.ui.scrim.ScrimDetailViewModel
import com.example.clutchteam.ui.scrim.ScrimFormScreen
import com.example.clutchteam.ui.scrim.ScrimFormViewModel
import com.example.clutchteam.ui.scrim.ScrimListScreen
import com.example.clutchteam.ui.scrim.ScrimListViewModel
import com.example.clutchteam.ui.simpleFactory
import com.example.clutchteam.ui.team.MemberFormScreen
import com.example.clutchteam.ui.team.MemberFormViewModel
import com.example.clutchteam.ui.team.TeamDetailScreen
import com.example.clutchteam.ui.team.TeamDetailViewModel
import com.example.clutchteam.ui.team.TeamFormScreen
import com.example.clutchteam.ui.team.TeamFormViewModel
import com.example.clutchteam.ui.team.TeamListScreen
import com.example.clutchteam.ui.team.TeamListViewModel

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabItems = listOf(
    TabItem(Routes.BERANDA, "Beranda", Icons.Filled.Home),
    TabItem(Routes.TIM, "Tim", Icons.Filled.Group),
    TabItem(Routes.JADWAL, "Jadwal", Icons.Filled.DateRange),
    TabItem(Routes.PROFIL, "Profil", Icons.Filled.Person)
)

private fun NavBackStackEntry.longArg(name: String): Long = arguments?.getLong(name) ?: 0L

private fun longArgument(name: String) = navArgument(name) { type = NavType.LongType }

/** Titik masuk UI: menunggu status sesi dibaca, lalu menampilkan navigasi aplikasi */
@Composable
fun ClutchTeamRoot(container: AppContainer) {
    val state by container.sessionState.collectAsStateWithLifecycle()
    if (state is SessionState.Loading) {
        LoadingScreen()
    } else {
        AppContent(container = container, startLoggedIn = state is SessionState.LoggedIn)
    }
}

@Composable
private fun AppContent(container: AppContainer, startLoggedIn: Boolean) {
    val navController = rememberNavController()
    val sessionState by container.sessionState.collectAsStateWithLifecycle()
    val loggedIn = sessionState is SessionState.LoggedIn
    val user = (sessionState as? SessionState.LoggedIn)?.session?.user
    val isKapten = user?.isKapten == true

    // Layar awal ditentukan sekali: sudah login langsung ke Beranda (SRS REQ-AUTH-09)
    val startRoute = remember { if (startLoggedIn) Routes.BERANDA else Routes.LOGIN }

    // Navigasi mengikuti status sesi: login berhasil -> Beranda, sesi berakhir/logout -> Login
    LaunchedEffect(loggedIn) {
        val route = navController.currentBackStackEntry?.destination?.route
        if (route != null) {
            if (!loggedIn && route !in Routes.AUTH) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            } else if (loggedIn && route in Routes.AUTH) {
                navController.navigate(Routes.BERANDA) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentRoute != null && currentRoute in Routes.TABS) {
                AppBottomBar(currentRoute = currentRoute, navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------------- Autentikasi
            composable(Routes.LOGIN) {
                val vm: LoginViewModel = viewModel(
                    factory = simpleFactory { LoginViewModel(container.authRepository) }
                )
                LoginScreen(
                    viewModel = vm,
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                val vm: RegisterViewModel = viewModel(
                    factory = simpleFactory { RegisterViewModel(container.authRepository) }
                )
                RegisterScreen(
                    viewModel = vm,
                    onRegistered = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            // ---------------- Tab utama
            composable(Routes.BERANDA) {
                val vm: HomeViewModel = viewModel(
                    factory = simpleFactory { HomeViewModel(container.teamRepository, container.scrimRepository) }
                )
                HomeScreen(
                    viewModel = vm,
                    userName = user?.nama.orEmpty(),
                    onOpenScrim = { navController.navigate(Routes.scrimDetail(it)) },
                    onGoToTeam = {
                        navController.navigate(Routes.TIM) {
                            popUpTo(Routes.BERANDA) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.TIM) {
                val vm: TeamListViewModel = viewModel(
                    factory = simpleFactory { TeamListViewModel(container.teamRepository) }
                )
                TeamListScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    onOpenTeam = { navController.navigate(Routes.teamDetail(it)) },
                    onCreateTeam = { navController.navigate(Routes.TEAM_CREATE) }
                )
            }
            composable(Routes.JADWAL) {
                val vm: ScrimListViewModel = viewModel(
                    factory = simpleFactory { ScrimListViewModel(container.scrimRepository) }
                )
                ScrimListScreen(
                    viewModel = vm,
                    isKapten = isKapten,
                    onOpenScrim = { navController.navigate(Routes.scrimDetail(it)) },
                    onCreateScrim = { navController.navigate(Routes.SCRIM_CREATE) }
                )
            }
            composable(Routes.PROFIL) {
                val vm: ProfileViewModel = viewModel(
                    factory = simpleFactory { ProfileViewModel(container.tokenStore, container.authRepository) }
                )
                ProfileScreen(viewModel = vm)
            }

            // ---------------- Tim dan anggota
            composable(Routes.TEAM_DETAIL, arguments = listOf(longArgument("teamId"))) { entry ->
                val teamId = entry.longArg("teamId")
                val vm: TeamDetailViewModel = viewModel(
                    factory = simpleFactory { TeamDetailViewModel(teamId, container.teamRepository, container.fileStore) }
                )
                TeamDetailScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    isKapten = isKapten,
                    onBack = { navController.popBackStack() },
                    onEditTeam = { navController.navigate(Routes.teamEdit(it)) },
                    onAddMember = { navController.navigate(Routes.memberAdd(it)) },
                    onEditMember = { tId, mId -> navController.navigate(Routes.memberEdit(tId, mId)) },
                    onTeamDeleted = { navController.popBackStack(Routes.TIM, inclusive = false) }
                )
            }
            composable(Routes.TEAM_CREATE) {
                val vm: TeamFormViewModel = viewModel(
                    factory = simpleFactory { TeamFormViewModel(null, container.teamRepository, container.fileStore) }
                )
                TeamFormScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.TEAM_EDIT, arguments = listOf(longArgument("teamId"))) { entry ->
                val teamId = entry.longArg("teamId")
                val vm: TeamFormViewModel = viewModel(
                    factory = simpleFactory { TeamFormViewModel(teamId, container.teamRepository, container.fileStore) }
                )
                TeamFormScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.MEMBER_ADD, arguments = listOf(longArgument("teamId"))) { entry ->
                val teamId = entry.longArg("teamId")
                val vm: MemberFormViewModel = viewModel(
                    factory = simpleFactory { MemberFormViewModel(teamId, null, container.teamRepository) }
                )
                MemberFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                Routes.MEMBER_EDIT,
                arguments = listOf(longArgument("teamId"), longArgument("memberId"))
            ) { entry ->
                val teamId = entry.longArg("teamId")
                val memberId = entry.longArg("memberId")
                val vm: MemberFormViewModel = viewModel(
                    factory = simpleFactory { MemberFormViewModel(teamId, memberId, container.teamRepository) }
                )
                MemberFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            // ---------------- Jadwal, hasil, dan catatan
            composable(Routes.SCRIM_DETAIL, arguments = listOf(longArgument("scrimId"))) { entry ->
                val scrimId = entry.longArg("scrimId")
                val vm: ScrimDetailViewModel = viewModel(
                    factory = simpleFactory { ScrimDetailViewModel(scrimId, container.scrimRepository, container.fileStore) }
                )
                ScrimDetailScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    isKapten = isKapten,
                    onBack = { navController.popBackStack() },
                    onEditScrim = { navController.navigate(Routes.scrimEdit(it)) },
                    onResultForm = { navController.navigate(Routes.resultForm(it)) },
                    onAddNote = { navController.navigate(Routes.noteAdd(it)) },
                    onEditNote = { sId, nId -> navController.navigate(Routes.noteEdit(sId, nId)) },
                    onScrimDeleted = { navController.popBackStack() }
                )
            }
            composable(Routes.SCRIM_CREATE) {
                val vm: ScrimFormViewModel = viewModel(
                    factory = simpleFactory { ScrimFormViewModel(null, container.scrimRepository) }
                )
                ScrimFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.SCRIM_EDIT, arguments = listOf(longArgument("scrimId"))) { entry ->
                val scrimId = entry.longArg("scrimId")
                val vm: ScrimFormViewModel = viewModel(
                    factory = simpleFactory { ScrimFormViewModel(scrimId, container.scrimRepository) }
                )
                ScrimFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.RESULT_FORM, arguments = listOf(longArgument("scrimId"))) { entry ->
                val scrimId = entry.longArg("scrimId")
                val vm: ResultFormViewModel = viewModel(
                    factory = simpleFactory { ResultFormViewModel(scrimId, container.scrimRepository, container.fileStore) }
                )
                ResultFormScreen(
                    viewModel = vm,
                    fileStore = container.fileStore,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.NOTE_ADD, arguments = listOf(longArgument("scrimId"))) { entry ->
                val scrimId = entry.longArg("scrimId")
                val vm: NoteFormViewModel = viewModel(
                    factory = simpleFactory { NoteFormViewModel(scrimId, null, container.scrimRepository) }
                )
                NoteFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                Routes.NOTE_EDIT,
                arguments = listOf(longArgument("scrimId"), longArgument("noteId"))
            ) { entry ->
                val scrimId = entry.longArg("scrimId")
                val noteId = entry.longArg("noteId")
                val vm: NoteFormViewModel = viewModel(
                    factory = simpleFactory { NoteFormViewModel(scrimId, noteId, container.scrimRepository) }
                )
                NoteFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(currentRoute: String, navController: NavHostController) {
    NavigationBar {
        tabItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(Routes.BERANDA) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
