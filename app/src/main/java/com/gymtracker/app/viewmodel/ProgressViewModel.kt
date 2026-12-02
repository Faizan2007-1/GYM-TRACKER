package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.entities.WeightRecordEntity
import com.gymtracker.app.data.repository.GymRepository
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.WeightValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A history row: the record plus the change compared with the previous (older) entry. */
data class WeightRow(val record: WeightRecordEntity, val deltaKg: Double?)

data class ProgressState(
    val rows: List<WeightRow> = emptyList(),
    /** (date, kg) pairs from oldest to newest, at most [MAX_CHART_POINTS]. */
    val chartPoints: List<Pair<Long, Double>> = emptyList(),
    val currentKg: Double? = null,
    val startKg: Double? = null
) {
    val changeKg: Double? get() = if (currentKg != null && startKg != null) currentKg - startKg else null

    companion object {
        const val MAX_CHART_POINTS = 30
    }
}

sealed interface ProgressEvent {
    data class InvalidWeight(val error: WeightValidator.Error) : ProgressEvent
    data object FutureDate : ProgressEvent
    data object Saved : ProgressEvent
    data object SaveFailed : ProgressEvent
}

class ProgressViewModel(private val repository: GymRepository) : ViewModel() {

    val state: StateFlow<ProgressState> = repository.observeWeights()
        .map { newestFirst -> buildState(newestFirst) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressState())

    private val _selectedDate = MutableStateFlow(DateUtils.todayAsUtcMidnight())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    private val eventChannel = Channel<ProgressEvent>(Channel.BUFFERED)
    val events: Flow<ProgressEvent> = eventChannel.receiveAsFlow()

    fun setDate(utcMillis: Long) {
        _selectedDate.value = utcMillis
    }

    /** Validates the text, then saves it. Invalid input never reaches the database. */
    fun saveWeight(rawText: String?) {
        val date = _selectedDate.value
        if (date > DateUtils.todayAsUtcMidnight()) {
            eventChannel.trySend(ProgressEvent.FutureDate)
            return
        }
        when (val result = WeightValidator.validateBodyWeight(rawText)) {
            is WeightValidator.Result.Invalid -> eventChannel.trySend(ProgressEvent.InvalidWeight(result.error))
            is WeightValidator.Result.Valid -> {
                val kg = result.value ?: return
                viewModelScope.launch {
                    try {
                        repository.saveWeight(kg, date)
                        eventChannel.send(ProgressEvent.Saved)
                    } catch (e: Exception) {
                        eventChannel.send(ProgressEvent.SaveFailed)
                    }
                }
            }
        }
    }

    fun deleteWeight(id: Long) {
        viewModelScope.launch { repository.deleteWeight(id) }
    }

    private fun buildState(newestFirst: List<WeightRecordEntity>): ProgressState {
        if (newestFirst.isEmpty()) return ProgressState()
        val rows = newestFirst.mapIndexed { index, record ->
            val older = newestFirst.getOrNull(index + 1)
            WeightRow(record, older?.let { record.weightKg - it.weightKg })
        }
        val chart = newestFirst.take(ProgressState.MAX_CHART_POINTS)
            .reversed()
            .map { it.recordDate to it.weightKg }
        return ProgressState(
            rows = rows,
            chartPoints = chart,
            currentKg = newestFirst.first().weightKg,
            startKg = newestFirst.last().weightKg
        )
    }
}
