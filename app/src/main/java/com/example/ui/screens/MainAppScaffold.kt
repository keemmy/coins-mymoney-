package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOut
import com.example.data.repository.FinanceRepository
import com.example.ui.theme.Brand100
import com.example.ui.theme.Brand200
import com.example.ui.theme.Brand300
import com.example.ui.theme.Brand500
import com.example.ui.theme.Brand600
import com.example.ui.theme.Brand800
import com.example.ui.theme.Brand900
import com.example.ui.theme.BrandDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MintBackground
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate500
import com.example.ui.viewmodel.FinanceViewModel
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab {
    DASHBOARD,
    PLANNER,
}

@Composable
fun MainAppScaffold(
    currentUser: FirebaseUser,
    sessionKey: String = currentUser.uid,
) {
    val uid = currentUser.uid
    val viewModel: FinanceViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FinanceViewModel(
                    repository = FinanceRepository(db),
                    currentUserId = uid,
                    userEmail = currentUser.email.orEmpty(),
                    userDisplayName = currentUser.displayName,
                    userPhotoUrl = currentUser.photoUrl?.toString(),
                )
            }
        },
    )

    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val plansState by viewModel.plansState.collectAsStateWithLifecycle()
    val dashboardForm by viewModel.dashboardForm.collectAsStateWithLifecycle()
    val plannerForm by viewModel.plannerForm.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable(uid) { mutableStateOf(MainTab.DASHBOARD) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    if (currentTab == MainTab.PLANNER) {
        BackHandler {
            currentTab = MainTab.DASHBOARD
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MintBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = CardWhite,
                        tonalElevation = 6.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        NavigationBarItem(
                            selected = currentTab == MainTab.DASHBOARD,
                            onClick = { currentTab = MainTab.DASHBOARD },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.DASHBOARD) {
                                        Icons.Rounded.AccountBalanceWallet
                                    } else {
                                        Icons.Outlined.Wallet
                                    },
                                    contentDescription = stringResource(R.string.nav_dashboard),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_dashboard),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Brand800,
                                selectedTextColor = Brand800,
                                indicatorColor = Brand100,
                                unselectedIconColor = Slate500,
                                unselectedTextColor = Slate500,
                            ),
                            modifier = Modifier.testTag("nav_dashboard"),
                        )
                        NavigationBarItem(
                            selected = currentTab == MainTab.PLANNER,
                            onClick = { currentTab = MainTab.PLANNER },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.PLANNER) {
                                        Icons.Rounded.CalendarMonth
                                    } else {
                                        Icons.Outlined.CalendarMonth
                                    },
                                    contentDescription = stringResource(R.string.nav_planner),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_planner),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Brand800,
                                selectedTextColor = Brand800,
                                indicatorColor = Brand100,
                                unselectedIconColor = Slate500,
                                unselectedTextColor = Slate500,
                            ),
                            modifier = Modifier.testTag("nav_planner"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = Brand900,
                        modifier = Modifier.fillMaxHeight(),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brand500),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Savings,
                                        contentDescription = stringResource(R.string.app_name),
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Brand300,
                                )
                            }
                        },
                    ) {
                        NavigationRailItem(
                            selected = currentTab == MainTab.DASHBOARD,
                            onClick = { currentTab = MainTab.DASHBOARD },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.DASHBOARD) {
                                        Icons.Rounded.AccountBalanceWallet
                                    } else {
                                        Icons.Outlined.Wallet
                                    },
                                    contentDescription = stringResource(R.string.nav_dashboard),
                                )
                            },
                            label = { Text("รายรับจ่าย") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Brand500,
                                unselectedIconColor = Brand200,
                                unselectedTextColor = Brand200,
                            ),
                            modifier = Modifier.testTag("rail_dashboard"),
                        )
                        NavigationRailItem(
                            selected = currentTab == MainTab.PLANNER,
                            onClick = { currentTab = MainTab.PLANNER },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.PLANNER) {
                                        Icons.Rounded.CalendarMonth
                                    } else {
                                        Icons.Outlined.CalendarMonth
                                    },
                                    contentDescription = stringResource(R.string.nav_planner),
                                )
                            },
                            label = { Text("วางแผน") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Brand500,
                                unselectedIconColor = Brand200,
                                unselectedTextColor = Brand200,
                            ),
                            modifier = Modifier.testTag("rail_planner"),
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        MainTab.DASHBOARD -> DashboardScreen(
                            userEmail = viewModel.userEmail,
                            userDisplayName = viewModel.userDisplayName,
                            userPhotoUrl = viewModel.userPhotoUrl,
                            transactionsState = transactionsState,
                            formState = dashboardForm,
                            onSetTransactionType = viewModel::setTransactionType,
                            onSelectCategory = viewModel::selectCategory,
                            onNoteChange = viewModel::updateNoteInput,
                            onCalcKey = viewModel::pressCalc,
                            onCalcBackspace = viewModel::backspaceCalc,
                            onCalcClear = viewModel::clearCalc,
                            onCalcEvaluate = viewModel::evaluateCalc,
                            onSaveTransaction = viewModel::saveTransaction,
                            onSelectChartTab = viewModel::setChartTab,
                            onDeleteTransaction = viewModel::deleteTransaction,
                            onClearAllTransactions = viewModel::clearAllTransactions,
                            onSignOutRequested = { showSignOutDialog = true },
                        )

                        MainTab.PLANNER -> PlannerScreen(
                            userEmail = viewModel.userEmail,
                            userDisplayName = viewModel.userDisplayName,
                            userPhotoUrl = viewModel.userPhotoUrl,
                            plansState = plansState,
                            formState = plannerForm,
                            onChangeMonth = viewModel::changeMonth,
                            onSelectDate = viewModel::selectPlanDate,
                            onTitleChange = viewModel::updatePlanTitleInput,
                            onCalcKey = viewModel::pressPlanCalc,
                            onCalcBackspace = viewModel::backspacePlanCalc,
                            onCalcClear = viewModel::clearPlanCalc,
                            onCalcEvaluate = viewModel::evaluatePlanCalc,
                            onSavePlan = viewModel::savePlanItem,
                            onTogglePlanCompleted = viewModel::togglePlanCompleted,
                            onDeletePlan = viewModel::deletePlan,
                            onSignOutRequested = { showSignOutDialog = true },
                        )
                    }
                }
            }
        }
    }

    // Feedback Dialog
    feedback?.let { fb ->
        AlertDialog(
            onDismissRequest = viewModel::dismissFeedback,
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (fb.isError) Rose100 else Brand100),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (fb.isError) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (fb.isError) Rose500 else Brand600,
                        modifier = Modifier.size(28.dp),
                    )
                }
            },
            title = { Text(fb.title, style = MaterialTheme.typography.titleMedium) },
            text = { Text(fb.message, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissFeedback) {
                    Text(stringResource(R.string.action_confirm), color = Brand600)
                }
            },
        )
    }

    // Sign Out Confirmation Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(R.string.sign_out_confirm_title)) },
            text = { Text(stringResource(R.string.sign_out_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOut(credentialManager = credentialManager, scope = scope)
                    },
                ) {
                    Text(stringResource(R.string.sign_out), color = Rose500)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
