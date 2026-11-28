package com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techshastri.hvac.ductsizecalculator.constantsdata.BRITISH_UNITS
import com.techshastri.hvac.ductsizecalculator.constantsdata.EQUAL_FRICTION_METHOD
import com.techshastri.hvac.ductsizecalculator.constantsdata.SI_UNITS
import com.techshastri.hvac.ductsizecalculator.constantsdata.VELOCITY_METHOD
import kotlinx.coroutines.launch
import kotlin.math.pow

class SingleDuctViewModel : ViewModel() {

    private val _dia = MutableLiveData<Float>()
    private val _hintFirstPara = MutableLiveData<String>()
    private val _hintSecondPara = MutableLiveData<String>()

    val dia: LiveData<Float>
        get() = _dia

    val hintSecondPara: LiveData<String>
        get() = _hintSecondPara

    val hintFirstPara: LiveData<String>
        get() = _hintFirstPara

    fun onGoButtonClick(flowRate: Float, secondPara: Float, methodId: Int, unitId: Int) {
        updateDia(flowRate, secondPara, methodId, unitId)
    }


    fun onHintEditTextParameters(unitId: Int, methodId: Int) {

        var hint1: String
        when (unitId) {
            BRITISH_UNITS -> {
                var hint2: String = when (methodId) {
                    EQUAL_FRICTION_METHOD -> "Friction Head (inch wg / 100 ft pipe)"
                    VELOCITY_METHOD -> "Velocity in fpm"
                    else -> "Friction Head (inch wg / 100 ft pipe)"
                }
                _hintSecondPara.postValue(hint2)
                hint1 = "Flow rate in CFM"

            }
            SI_UNITS -> {
                var hint2: String = when (methodId) {
                    EQUAL_FRICTION_METHOD -> "Friction Head (mm wg / 100 m pipe)"
                    VELOCITY_METHOD -> "Velocity in m/s"
                    else -> "Friction Head (mm wg / 100 m pipe)"
                }
                _hintSecondPara.postValue(hint2)
                hint1 = "Flow rate in cubic meter per hour"
            }

            else -> {
                hint1 = "Flow rate in CFM"
            }
        }
        _hintFirstPara.postValue(hint1)
    }

    private fun updateDia(flowRate: Float, secondPara: Float, methodId: Int, unitId: Int) {
        viewModelScope.launch {

            val result = calculateDia(flowRate, secondPara, methodId, unitId)
            _dia.postValue(result)
        }
    }

    suspend fun calculateDia(
        flowRate: Float,
        secondPara: Float,
        methodId: Int, unitId: Int
    ): Float {
        // All input data is in imperial units and hence the return data
        if (methodId == VELOCITY_METHOD) {
            return ((144 * flowRate / secondPara) * (4 / 3.1416)).pow(0.5).toFloat()
        } else {
            return ((0.109136 * flowRate.pow(1.9F)) / secondPara).pow(1 / 5.02).toFloat()
        }
    }

}