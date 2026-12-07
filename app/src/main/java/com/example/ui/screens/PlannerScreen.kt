package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FinancialPlan
import com.example.data.model.ThaiDateUtils
import com.example.ui.components.CalculatorPad
import com.example.ui.theme.Brand100
import com.example.ui.theme.Brand200
import com.example.ui.theme.Brand500
import com.example.ui.theme.Brand700
import com.example.ui.theme.Brand800
import com.example.ui.theme.CardWhite
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose700
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.viewmodel.PlannerFormState
import com.example.ui.viewmodel.UiState
import java.util.Calendar

@Composable
fun PlannerScreen(
    userEmail: String,
    userDisplayName: String?,
    userPhotoUrl: String?,
    plansState: UiState<List<FinancialPlan>>,
    formState: PlannerFormState,
    onChangeMonth: (Int) -> Unit,
    onSelectDate: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onCalcKey: (String) -> Unit,
    onCalcBackspace: () -> Unit,
    onCalcClear: () -> Unit,
    onCalcEvaluate: () -> Unit,
    onSavePlan: () -> Unit,
    onTogglePlanCompleted: (FinancialPlan) -> Unit,
    onDeletePlan: (String) -> Unit,
    onSignOutRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allPlans = (plansState as? UiState.Success)?.data.orEmpty()
    val selectedDatePlans = allPlans.filter { it.dateStr == formState.selectedDateIso }
    val datesWithPlans = allPlans.map { it.dateStr }.toSet()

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

            if (plansState is UiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Rose50,
                        border = BorderStroke(1.dp, Rose100),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = plansState.message,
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
                        CalendarCard(
                            displayYear = formState.displayYear,
                            displayMonth = formState.displayMonth,
                            selectedDateIso = formState.selectedDateIso,
                            datesWithPlans = datesWithPlans,
                            onChangeMonth = onChangeMonth,
                            onSelectDate = onSelectDate,
                            modifier = Modifier.weight(0.55f),
                        )

                        Column(
                            modifier = Modifier.weight(0.45f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            AddPlanCard(
                                formState = formState,
                                onTitleChange = onTitleChange,
                                onCalcKey = onCalcKey,
                                onCalcBackspace = onCalcBackspace,
                                onCalcClear = onCalcClear,
                                onCalcEvaluate = onCalcEvaluate,
                                onSavePlan = onSavePlan,
                            )
                            SelectedDatePlansCard(
                                plansState = plansState,
                                plans = selectedDatePlans,
                                onTogglePlanCompleted = onTogglePlanCompleted,
                                onDeletePlan = onDeletePlan,
                            )
                        }
                    }
                }
            } else {
                item {
                    CalendarCard(
                        displayYear = formState.displayYear,
                        displayMonth = formState.displayMonth,
                        selectedDateIso = formState.selectedDateIso,
                        datesWithPlans = datesWithPlans,
                        onChangeMonth = onChangeMonth,
                        onSelectDate = onSelectDate,
                    )
                }

                item {
                    AddPlanCard(
                        formState = formState,
                        onTitleChange = onTitleChange,
                        onCalcKey = onCalcKey,
                        onCalcBackspace = onCalcBackspace,
                        onCalcClear = onCalcClear,
                        onCalcEvaluate = onCalcEvaluate,
                        onSavePlan = onSavePlan,
                    )
                }

                item {
                    SelectedDatePlansCard(
                        plansState = plansState,
                        plans = selectedDatePlans,
                        onTogglePlanCompleted = onTogglePlanCompleted,
                        onDeletePlan = onDeletePlan,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarCard(
    displayYear: Int,
    displayMonth: Int,
    selectedDateIso: String,
    datesWithPlans: Set<String>,
    onChangeMonth: (Int) -> Unit,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayIso = ThaiDateUtils.todayIso()
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, displayYear)
        set(Calendar.MONTH, displayMonth)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sunday .. 6 = Saturday
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val cells = buildList<Int?> {
        repeat(firstDayOfWeek) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = Brand500,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.planner_calendar_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = { onChangeMonth(-1) },
                        shape = RoundedCornerShape(12.dp),
                        color = Slate100,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calendar_prev_month"),
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "เดือนก่อนหน้า",
                                tint = Slate700,
                            )
                        }
                    }

                    Text(
                        text = ThaiDateUtils.monthYearThai(displayYear, displayMonth),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Slate700,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )

                    Surface(
                        onClick = { onChangeMonth(1) },
                        shape = RoundedCornerShape(12.dp),
                        color = Slate100,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calendar_next_month"),
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "เดือนถัดไป",
                                tint = Slate700,
                            )
                        }
                    }
                }
            }

            // Weekday Header
            val weekdays = listOf("อา", "จ", "อ", "พ", "พฤ", "ศ", "ส")
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when (idx) {
                            0 -> Rose400
                            6 -> Sky400
                            else -> Slate400
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Calendar Days Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                )
                            } else {
                                val dateIso = ThaiDateUtils.formatIso(displayYear, displayMonth, day)
                                val isSelected = dateIso == selectedDateIso
                                val isToday = dateIso == todayIso
                                val hasPlan = datesWithPlans.contains(dateIso)

                                Surface(
                                    onClick = { onSelectDate(dateIso) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isSelected -> Brand500
                                        isToday -> Brand100
                                        else -> Slate50
                                    },
                                    border = when {
                                        isSelected -> BorderStroke(2.dp, Brand200)
                                        isToday -> BorderStroke(1.dp, Brand500)
                                        else -> BorderStroke(1.dp, Slate100)
                                    },
                                    shadowElevation = if (isSelected) 4.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .testTag("calendar_day_$dateIso"),
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else Slate700,
                                        )
                                        if (hasPlan) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else Brand500),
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
    }
}

@Composable
private fun AddPlanCard(
    formState: PlannerFormState,
    onTitleChange: (String) -> Unit,
    onCalcKey: (String) -> Unit,
    onCalcBackspace: () -> Unit,
    onCalcClear: () -> Unit,
    onCalcEvaluate: () -> Unit,
    onSavePlan: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircle,
                        contentDescription = null,
                        tint = Brand500,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.planner_add_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate800,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Brand100,
                ) {
                    Text(
                        text = "${stringResource(R.string.planner_selected_date_prefix)} ${ThaiDateUtils.formatShortThaiDate(formState.selectedDateIso)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Brand800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.planner_title_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate500,
                )
                OutlinedTextField(
                    value = formState.titleInput,
                    onValueChange = onTitleChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.planner_title_placeholder),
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
                        .testTag("plan_title_input"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.planner_amount_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate500,
                )
                CalculatorPad(
                    expression = formState.calcExpression,
                    onKeyPress = onCalcKey,
                    onBackspace = onCalcBackspace,
                    onClear = onCalcClear,
                    onEvaluate = onCalcEvaluate,
                    compact = true,
                    testTagPrefix = "plan_calc",
                )
            }

            Button(
                onClick = onSavePlan,
                enabled = !formState.isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand500,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_plan_button"),
            ) {
                if (formState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.EventNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.planner_save_button),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDatePlansCard(
    plansState: UiState<List<FinancialPlan>>,
    plans: List<FinancialPlan>,
    onTogglePlanCompleted: (FinancialPlan) -> Unit,
    onDeletePlan: (String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.planner_items_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Slate800,
                    )
                    if (plans.isNotEmpty()) {
                        val dayTotal = plans.sumOf { it.amount }
                        Text(
                            text = "รวมประมาณการ ฿${ThaiDateUtils.formatCurrency(dayTotal)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Brand700,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Brand100,
                ) {
                    Text(
                        text = "${plans.size} รายการ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Brand800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            when (plansState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = Brand500, modifier = Modifier.size(24.dp))
                    }
                }
                else -> {
                    if (plans.isEmpty()) {
                        Text(
                            text = stringResource(R.string.planner_empty_items),
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            plans.forEach { plan ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (plan.completed) Emerald50.copy(alpha = 0.8f) else Slate50,
                                    border = BorderStroke(
                                        1.dp,
                                        if (plan.completed) Brand200 else Slate200,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Surface(
                                            onClick = { onTogglePlanCompleted(plan) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (plan.completed) Brand500 else Color.White,
                                            border = if (plan.completed) null else BorderStroke(2.dp, Slate300),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("toggle_plan_${plan.id}"),
                                        ) {
                                            Box(
                                                modifier = Modifier.size(28.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (plan.completed) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "เสร็จแล้ว",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = plan.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    textDecoration = if (plan.completed) TextDecoration.LineThrough else null,
                                                ),
                                                color = if (plan.completed) Slate400 else Slate800,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "฿${ThaiDateUtils.formatCurrency(plan.amount)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = Brand700,
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeletePlan(plan.id) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("delete_plan_${plan.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "ลบแผนงาน",
                                                tint = Slate400,
                                                modifier = Modifier.size(18.dp),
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
    }
}
