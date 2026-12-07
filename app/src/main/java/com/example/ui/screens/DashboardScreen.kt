package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowCircleDown
import androidx.compose.material.icons.rounded.ArrowCircleUp
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CategoryOption
import com.example.data.model.FinanceCategories
import com.example.data.model.MoneyTransaction
import com.example.data.model.ThaiDateUtils
import com.example.ui.components.CalculatorPad
import com.example.ui.components.DonutChartCard
import com.example.ui.theme.Brand100
import com.example.ui.theme.Brand200
import com.example.ui.theme.Brand300
import com.example.ui.theme.Brand50
import com.example.ui.theme.Brand500
import com.example.ui.theme.Brand600
import com.example.ui.theme.Brand700
import com.example.ui.theme.Brand800
import com.example.ui.theme.Brand900
import com.example.ui.theme.CardWhite
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose700
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.viewmodel.DashboardFormState
import com.example.ui.viewmodel.UiState

@Composable
fun DashboardScreen(
    userEmail: String,
    userDisplayName: String?,
    userPhotoUrl: String?,
    transactionsState: UiState<List<MoneyTransaction>>,
    formState: DashboardFormState,
    onSetTransactionType: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCalcKey: (String) -> Unit,
    onCalcBackspace: () -> Unit,
    onCalcClear: () -> Unit,
    onCalcEvaluate: () -> Unit,
    onSaveTransaction: () -> Unit,
    onSelectChartTab: (String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onClearAllTransactions: () -> Unit,
    onSignOutRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClearConfirm by remember { mutableStateOf(false) }

    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val totalIncome = transactions.filter { it.type == MoneyTransaction.TYPE_INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == MoneyTransaction.TYPE_EXPENSE }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 840.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AccountGreetingBanner(
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    userPhotoUrl = userPhotoUrl,
                    onSignOutRequested = onSignOutRequested,
                )
            }

            if (transactionsState is UiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Rose50,
                        border = BorderStroke(1.dp, Rose100),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = transactionsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose700,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            if (isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(0.45f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            TransactionEntryCard(
                                formState = formState,
                                onSetTransactionType = onSetTransactionType,
                                onSelectCategory = onSelectCategory,
                                onNoteChange = onNoteChange,
                                onCalcKey = onCalcKey,
                                onCalcBackspace = onCalcBackspace,
                                onCalcClear = onCalcClear,
                                onCalcEvaluate = onCalcEvaluate,
                                onSaveTransaction = onSaveTransaction,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.55f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            SummaryCardsRow(
                                totalIncome = totalIncome,
                                totalExpense = totalExpense,
                                netBalance = netBalance,
                            )
                            DonutChartCard(
                                transactions = transactions,
                                selectedChartTab = formState.chartTab,
                                onSelectChartTab = onSelectChartTab,
                            )
                            RecentTransactionsCard(
                                transactionsState = transactionsState,
                                transactions = transactions,
                                onDeleteTransaction = onDeleteTransaction,
                                onRequestClearAll = { showClearConfirm = true },
                            )
                        }
                    }
                }
            } else {
                item {
                    SummaryCardsRow(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        netBalance = netBalance,
                    )
                }

                item {
                    TransactionEntryCard(
                        formState = formState,
                        onSetTransactionType = onSetTransactionType,
                        onSelectCategory = onSelectCategory,
                        onNoteChange = onNoteChange,
                        onCalcKey = onCalcKey,
                        onCalcBackspace = onCalcBackspace,
                        onCalcClear = onCalcClear,
                        onCalcEvaluate = onCalcEvaluate,
                        onSaveTransaction = onSaveTransaction,
                    )
                }

                item {
                    DonutChartCard(
                        transactions = transactions,
                        selectedChartTab = formState.chartTab,
                        onSelectChartTab = onSelectChartTab,
                    )
                }

                item {
                    RecentTransactionsCard(
                        transactionsState = transactionsState,
                        transactions = transactions,
                        onDeleteTransaction = onDeleteTransaction,
                        onRequestClearAll = { showClearConfirm = true },
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(stringResource(R.string.clear_all_confirm_title)) },
            text = { Text(stringResource(R.string.clear_all_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAllTransactions()
                    },
                ) {
                    Text(stringResource(R.string.action_delete), color = Rose500)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
fun AccountGreetingBanner(
    userEmail: String,
    userDisplayName: String?,
    userPhotoUrl: String?,
    onSignOutRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.7f)),
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brand500),
            )

            if (!userPhotoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = userPhotoUrl,
                    contentDescription = userDisplayName ?: userEmail,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brand100),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brand100),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (userDisplayName?.firstOrNull() ?: userEmail.firstOrNull() ?: 'M')
                            .uppercaseChar()
                            .toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Brand800,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (!userDisplayName.isNullOrBlank()) "สวัสดี $userDisplayName" else stringResource(R.string.greeting_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Slate800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = Brand600,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = userEmail.ifBlank { stringResource(R.string.sync_status_ready) },
                        style = MaterialTheme.typography.bodySmall,
                        color = Brand700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("signed_in_email"),
                    )
                }
            }

            Surface(
                onClick = onSignOutRequested,
                shape = RoundedCornerShape(14.dp),
                color = Slate100,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = Slate700,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "ออก",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCardsRow(
    totalIncome: Double,
    totalExpense: Double,
    netBalance: Double,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SummaryMetricCard(
            label = stringResource(R.string.summary_income),
            amount = "฿${ThaiDateUtils.formatCurrency(totalIncome)}",
            icon = Icons.Rounded.ArrowDownward,
            bgGradient = listOf(Emerald50, Emerald100.copy(alpha = 0.6f)),
            borderColor = Emerald100,
            iconBg = Emerald500,
            amountColor = Emerald600,
            modifier = Modifier
                .weight(1f)
                .testTag("total_income_card"),
        )
        SummaryMetricCard(
            label = stringResource(R.string.summary_expense),
            amount = "฿${ThaiDateUtils.formatCurrency(totalExpense)}",
            icon = Icons.Rounded.ArrowUpward,
            bgGradient = listOf(Rose50, Rose100.copy(alpha = 0.6f)),
            borderColor = Rose100,
            iconBg = Rose500,
            amountColor = Rose500,
            modifier = Modifier
                .weight(1f)
                .testTag("total_expense_card"),
        )
        SummaryMetricCard(
            label = stringResource(R.string.summary_balance),
            amount = "฿${ThaiDateUtils.formatCurrency(netBalance)}",
            icon = Icons.Rounded.AccountBalanceWallet,
            bgGradient = listOf(Sky50, Sky100.copy(alpha = 0.6f)),
            borderColor = Sky100,
            iconBg = Sky500,
            amountColor = Sky600,
            modifier = Modifier
                .weight(1f)
                .testTag("net_balance_card"),
        )
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    amount: String,
    icon: ImageVector,
    bgGradient: List<Color>,
    borderColor: Color,
    iconBg: Color,
    amountColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        color = Color.Transparent,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(bgGradient))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionEntryCard(
    formState: DashboardFormState,
    onSetTransactionType: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCalcKey: (String) -> Unit,
    onCalcBackspace: () -> Unit,
    onCalcClear: () -> Unit,
    onCalcEvaluate: () -> Unit,
    onSaveTransaction: () -> Unit,
) {
    val isIncome = formState.transactionType == MoneyTransaction.TYPE_INCOME
    val categories = FinanceCategories.listForType(formState.transactionType)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Income / Expense Segmented Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate100)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TypeSwitchButton(
                    label = stringResource(R.string.type_income),
                    icon = Icons.Rounded.ArrowCircleDown,
                    selected = isIncome,
                    activeColor = Brand500,
                    onClick = { onSetTransactionType(MoneyTransaction.TYPE_INCOME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("type_income_btn"),
                )
                TypeSwitchButton(
                    label = stringResource(R.string.type_expense),
                    icon = Icons.Rounded.ArrowCircleUp,
                    selected = !isIncome,
                    activeColor = Rose500,
                    onClick = { onSetTransactionType(MoneyTransaction.TYPE_EXPENSE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("type_expense_btn"),
                )
            }

            // Type Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isIncome) Brand50 else Rose50,
                border = BorderStroke(1.dp, if (isIncome) Brand200 else Rose100),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isIncome) Brand500 else Rose500),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isIncome) Icons.Rounded.AccountBalanceWallet else Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(if (isIncome) R.string.banner_income_title else R.string.banner_expense_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isIncome) Brand900 else Rose700,
                        )
                        Text(
                            text = stringResource(if (isIncome) R.string.banner_income_desc else R.string.banner_expense_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isIncome) Brand700 else Rose500,
                        )
                    }
                }
            }

            // Amount Header + Integrated Calculator Keypad
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.amount_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Slate500,
                    )
                    Text(
                        text = stringResource(R.string.calc_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = Brand600,
                    )
                }

                CalculatorPad(
                    expression = formState.calcExpression,
                    onKeyPress = onCalcKey,
                    onBackspace = onCalcBackspace,
                    onClear = onCalcClear,
                    onEvaluate = onCalcEvaluate,
                    testTagPrefix = "dash_calc",
                )
            }

            // Note Field
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.note_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate500,
                )
                OutlinedTextField(
                    value = formState.noteInput,
                    onValueChange = onNoteChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.note_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate400,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Brand500,
                        unfocusedBorderColor = Slate200,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transaction_note_input"),
                )
            }

            // Category Selection Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.category_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate500,
                )
                CategoryGrid(
                    categories = categories,
                    selectedCategory = formState.selectedCategory,
                    onSelectCategory = onSelectCategory,
                )
            }

            // Save Record Button
            Button(
                onClick = onSaveTransaction,
                enabled = !formState.isSaving,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand500,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button"),
            ) {
                if (formState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.save_transaction),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeSwitchButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeColor else Color.Transparent,
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else Slate600,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color.White else Slate600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryGrid(
    categories: List<CategoryOption>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
) {
    val rows = categories.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { cat ->
                    val isSelected = selectedCategory == cat.name
                    Surface(
                        onClick = { onSelectCategory(cat.name) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) Brand500 else Slate50,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Brand300 else Slate200,
                        ),
                        shadowElevation = if (isSelected) 3.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("category_${cat.name}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = cat.name,
                                tint = if (isSelected) Color.White else cat.accentColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) Color.White else Slate700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    transactionsState: UiState<List<MoneyTransaction>>,
    transactions: List<MoneyTransaction>,
    onDeleteTransaction: (String) -> Unit,
    onRequestClearAll: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = Brand500,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.recent_transactions),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate800,
                    )
                }

                if (transactions.isNotEmpty()) {
                    TextButton(
                        onClick = onRequestClearAll,
                        modifier = Modifier.testTag("clear_all_transactions_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = Rose500,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.clear_all),
                            style = MaterialTheme.typography.labelMedium,
                            color = Rose500,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (transactionsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = Brand500, modifier = Modifier.size(28.dp))
                    }
                }
                else -> {
                    if (transactions.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Savings,
                                contentDescription = null,
                                tint = Brand300,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = stringResource(R.string.empty_transactions),
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        var showAll by remember { mutableStateOf(false) }
                        val displayed = if (showAll) transactions else transactions.take(15)
                        Column {
                            displayed.forEachIndexed { idx, tx ->
                                val isInc = tx.type == MoneyTransaction.TYPE_INCOME
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.note.ifBlank { tx.category },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = Slate800,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (isInc) Emerald100 else Rose100,
                                            ) {
                                                Text(
                                                    text = tx.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isInc) Emerald600 else Rose700,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                )
                                            }
                                            Text(
                                                text = ThaiDateUtils.formatShortThaiDate(tx.dateStr),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate400,
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${if (isInc) "+" else "-"}฿${ThaiDateUtils.formatCurrency(tx.amount)}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isInc) Emerald600 else Rose500,
                                    )

                                    IconButton(
                                        onClick = { if (tx.id.isNotBlank()) onDeleteTransaction(tx.id) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("delete_tx_${tx.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "ลบรายการ",
                                            tint = Slate400,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                if (idx < displayed.lastIndex) {
                                    HorizontalDivider(color = Slate100)
                                }
                            }

                            if (transactions.size > 15) {
                                TextButton(
                                    onClick = { showAll = !showAll },
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .testTag("toggle_show_all_tx"),
                                ) {
                                    Text(
                                        text = if (showAll) "แสดงน้อยลง" else "ดูทั้งหมด (${transactions.size} รายการ)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Brand600,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
