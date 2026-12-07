package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CalculatorEngine
import com.example.data.model.FinanceCategories
import com.example.data.model.FinancialPlan
import com.example.data.model.MoneyTransaction
import com.example.data.model.ThaiDateUtils
import com.example.data.repository.FinanceRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class FeedbackDialogState(
    val title: String,
    val message: String,
    val isError: Boolean = false,
)

data class DashboardFormState(
    val transactionType: String = MoneyTransaction.TYPE_INCOME,
    val selectedCategory: String = FinanceCategories.defaultForType(MoneyTransaction.TYPE_INCOME),
    val calcExpression: String = "0",
    val noteInput: String = "",
    val chartTab: String = MoneyTransaction.TYPE_EXPENSE,
    val isSaving: Boolean = false,
)

data class PlannerFormState(
    val selectedDateIso: String = ThaiDateUtils.todayIso(),
    val displayMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val displayYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val titleInput: String = "",
    val calcExpression: String = "0",
    val isSaving: Boolean = false,
)

class FinanceViewModel(
    private val repository: FinanceRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String?,
    val userPhotoUrl: String?,
) : ViewModel() {

    val transactionsState: StateFlow<UiState<List<MoneyTransaction>>> =
        repository.observeTransactions(currentUserId)
            .map<List<MoneyTransaction>, UiState<List<MoneyTransaction>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing transactions", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "ไม่สามารถโหลดข้อมูลรายการได้"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val plansState: StateFlow<UiState<List<FinancialPlan>>> =
        repository.observePlans(currentUserId)
            .map<List<FinancialPlan>, UiState<List<FinancialPlan>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing plans", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "ไม่สามารถโหลดแผนการเงินได้"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _dashboardForm = MutableStateFlow(DashboardFormState())
    val dashboardForm: StateFlow<DashboardFormState> = _dashboardForm.asStateFlow()

    private val _plannerForm = MutableStateFlow(PlannerFormState())
    val plannerForm: StateFlow<PlannerFormState> = _plannerForm.asStateFlow()

    private val _feedback = MutableStateFlow<FeedbackDialogState?>(null)
    val feedback: StateFlow<FeedbackDialogState?> = _feedback.asStateFlow()

    init {
        viewModelScope.launch {
            repository.syncUserProfile(
                userId = currentUserId,
                email = userEmail,
                displayName = userDisplayName,
                photoUrl = userPhotoUrl,
            )
        }
    }

    fun dismissFeedback() {
        _feedback.value = null
    }

    // --- Dashboard Actions ---

    fun setTransactionType(type: String) {
        _dashboardForm.update {
            it.copy(
                transactionType = type,
                selectedCategory = FinanceCategories.defaultForType(type),
            )
        }
    }

    fun selectCategory(category: String) {
        _dashboardForm.update { it.copy(selectedCategory = category) }
    }

    fun updateNoteInput(note: String) {
        _dashboardForm.update { it.copy(noteInput = note.take(120)) }
    }

    fun setChartTab(type: String) {
        _dashboardForm.update { it.copy(chartTab = type) }
    }

    fun pressCalc(token: String) {
        _dashboardForm.update {
            it.copy(calcExpression = CalculatorEngine.appendInput(it.calcExpression, token))
        }
    }

    fun backspaceCalc() {
        _dashboardForm.update {
            it.copy(calcExpression = CalculatorEngine.backspace(it.calcExpression))
        }
    }

    fun clearCalc() {
        _dashboardForm.update { it.copy(calcExpression = "0") }
    }

    fun evaluateCalc() {
        val evaluated = CalculatorEngine.evaluate(_dashboardForm.value.calcExpression)
        if (evaluated == null) {
            _feedback.value = FeedbackDialogState(
                title = "รูปแบบตัวเลขไม่ถูกต้อง",
                message = "กรุณาตรวจสอบการกดปุ่มคำนวณอีกครั้ง",
                isError = true,
            )
        } else {
            _dashboardForm.update {
                it.copy(calcExpression = CalculatorEngine.formatEvaluated(evaluated))
            }
        }
    }

    fun saveTransaction() {
        val current = _dashboardForm.value
        val evaluated = CalculatorEngine.evaluate(current.calcExpression)
        if (evaluated == null) {
            _feedback.value = FeedbackDialogState(
                title = "รูปแบบตัวเลขไม่ถูกต้อง",
                message = "กรุณาตรวจสอบการกดปุ่มคำนวณอีกครั้ง",
                isError = true,
            )
            return
        }
        if (evaluated <= 0.0 || evaluated > 1_000_000_000.0) {
            _feedback.value = FeedbackDialogState(
                title = "จำนวนเงินไม่ถูกต้อง",
                message = "กรุณาระบุจำนวนเงินที่มากกว่า 0 บาท (ไม่เกิน 1,000,000,000)",
                isError = true,
            )
            return
        }

        val noteToSave = current.noteInput.trim().ifEmpty { current.selectedCategory }
        viewModelScope.launch {
            _dashboardForm.update { it.copy(isSaving = true) }
            val result = repository.addTransaction(
                userId = currentUserId,
                type = current.transactionType,
                category = current.selectedCategory,
                note = noteToSave,
                amount = evaluated,
                dateStr = ThaiDateUtils.todayIso(),
            )
            _dashboardForm.update {
                if (result.isSuccess) {
                    it.copy(isSaving = false, calcExpression = "0", noteInput = "")
                } else {
                    it.copy(isSaving = false)
                }
            }
            if (result.isSuccess) {
                _feedback.value = FeedbackDialogState(
                    title = "บันทึกสำเร็จ!",
                    message = "บันทึก $noteToSave จำนวน ฿${ThaiDateUtils.formatCurrency(evaluated)} เรียบร้อยแล้ว",
                    isError = false,
                )
            } else {
                _feedback.value = FeedbackDialogState(
                    title = "บันทึกไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาดในการบันทึกข้อมูล",
                    isError = true,
                )
            }
        }
    }

    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            val result = repository.deleteTransaction(currentUserId, transactionId)
            if (result.isFailure) {
                _feedback.value = FeedbackDialogState(
                    title = "ลบรายการไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาด",
                    isError = true,
                )
            }
        }
    }

    fun clearAllTransactions() {
        val currentList = (transactionsState.value as? UiState.Success)?.data ?: return
        if (currentList.isEmpty()) return
        viewModelScope.launch {
            val result = repository.clearAllTransactions(currentUserId, currentList.map { it.id })
            if (result.isSuccess) {
                _feedback.value = FeedbackDialogState(
                    title = "ลบข้อมูลแล้ว",
                    message = "ลบประวัติการบันทึกทั้งหมดเรียบร้อย",
                    isError = false,
                )
            } else {
                _feedback.value = FeedbackDialogState(
                    title = "ลบข้อมูลไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาด",
                    isError = true,
                )
            }
        }
    }

    // --- Planner Actions ---

    fun changeMonth(delta: Int) {
        _plannerForm.update { state ->
            var month = state.displayMonth + delta
            var year = state.displayYear
            if (month < 0) {
                month = 11
                year -= 1
            } else if (month > 11) {
                month = 0
                year += 1
            }
            state.copy(displayMonth = month, displayYear = year)
        }
    }

    fun selectPlanDate(dateIso: String) {
        _plannerForm.update { it.copy(selectedDateIso = dateIso) }
    }

    fun updatePlanTitleInput(title: String) {
        _plannerForm.update { it.copy(titleInput = title.take(120)) }
    }

    fun pressPlanCalc(token: String) {
        _plannerForm.update {
            it.copy(calcExpression = CalculatorEngine.appendInput(it.calcExpression, token))
        }
    }

    fun backspacePlanCalc() {
        _plannerForm.update {
            it.copy(calcExpression = CalculatorEngine.backspace(it.calcExpression))
        }
    }

    fun clearPlanCalc() {
        _plannerForm.update { it.copy(calcExpression = "0") }
    }

    fun evaluatePlanCalc() {
        val evaluated = CalculatorEngine.evaluate(_plannerForm.value.calcExpression)
        if (evaluated == null) {
            _feedback.value = FeedbackDialogState(
                title = "รูปแบบตัวเลขไม่ถูกต้อง",
                message = "กรุณาตรวจสอบการกดปุ่มคำนวณอีกครั้ง",
                isError = true,
            )
        } else {
            _plannerForm.update {
                it.copy(calcExpression = CalculatorEngine.formatEvaluated(evaluated))
            }
        }
    }

    fun savePlanItem() {
        val current = _plannerForm.value
        val title = current.titleInput.trim()
        if (title.isEmpty()) {
            _feedback.value = FeedbackDialogState(
                title = "กรุณาระบุชื่อรายการ",
                message = "ใส่รายการเป้าหมายทางการเงินของคุณ",
                isError = true,
            )
            return
        }
        val evaluated = CalculatorEngine.evaluate(current.calcExpression)
        if (evaluated == null || evaluated <= 0.0 || evaluated > 1_000_000_000.0) {
            _feedback.value = FeedbackDialogState(
                title = "ระบุยอดเงิน",
                message = "กรุณาระบุจำนวนเงินประมาณการที่มากกว่า 0 บาท",
                isError = true,
            )
            return
        }

        viewModelScope.launch {
            _plannerForm.update { it.copy(isSaving = true) }
            val result = repository.addPlan(
                userId = currentUserId,
                dateStr = current.selectedDateIso,
                title = title,
                amount = evaluated,
            )
            _plannerForm.update {
                if (result.isSuccess) {
                    it.copy(isSaving = false, titleInput = "", calcExpression = "0")
                } else {
                    it.copy(isSaving = false)
                }
            }
            if (result.isSuccess) {
                _feedback.value = FeedbackDialogState(
                    title = "วางแผนเรียบร้อย!",
                    message = "เพิ่มแผนงาน \"$title\" ในวันที่ ${ThaiDateUtils.formatFullThaiDate(current.selectedDateIso)} แล้ว",
                    isError = false,
                )
            } else {
                _feedback.value = FeedbackDialogState(
                    title = "บันทึกแผนงานไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาด",
                    isError = true,
                )
            }
        }
    }

    fun togglePlanCompleted(plan: FinancialPlan) {
        viewModelScope.launch {
            val result = repository.togglePlanCompleted(
                userId = currentUserId,
                planId = plan.id,
                completed = !plan.completed,
            )
            if (result.isFailure) {
                _feedback.value = FeedbackDialogState(
                    title = "อัปเดตสถานะไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาด",
                    isError = true,
                )
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            val result = repository.deletePlan(currentUserId, planId)
            if (result.isFailure) {
                _feedback.value = FeedbackDialogState(
                    title = "ลบแผนงานไม่สำเร็จ",
                    message = result.exceptionOrNull()?.localizedMessage ?: "เกิดข้อผิดพลาด",
                    isError = true,
                )
            }
        }
    }

    private companion object {
        const val TAG = "FinanceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
