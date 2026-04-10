package com.alsaeeddev.stepcount.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alsaeeddev.stepcount.data.StepDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StepViewModel(private val stepDataStore: StepDataStore) : ViewModel() {

    private val _steps = MutableStateFlow(0)
    val steps: StateFlow<Int> = _steps.asStateFlow()

    private val _goal = MutableStateFlow(6000)
    val goal: StateFlow<Int> = _goal.asStateFlow()

    init {
        viewModelScope.launch {
            stepDataStore.checkDailyReset()
            stepDataStore.stepsFlow.collectLatest { 
                _steps.value = it
            }
        }
    }

    fun incrementSteps() {
        viewModelScope.launch {
            val newSteps = _steps.value + 1
            stepDataStore.saveSteps(newSteps)
        }
    }

    fun resetSteps() {
        viewModelScope.launch {
            stepDataStore.resetSteps()
        }
    }

    // Distance in KM (approx 0.762 meters per step)
    fun getDistance(steps: Int): Float = (steps * 0.762f) / 1000f

    // Calories (approx 0.04 kcal per step)
    fun getCalories(steps: Int): Float = steps * 0.04f
}
