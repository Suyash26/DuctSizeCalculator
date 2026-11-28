package com.techshastri.hvac.ductsizecalculator

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AdRemovalViewModel : ViewModel() {

    private val _hideTillTimeDelay = MutableLiveData<Long>()
    val hideTillTimeDelay: LiveData<Long>
        get() = _hideTillTimeDelay

    fun updateHideTillTimeDelay(timeDelay: Long) {
        _hideTillTimeDelay.postValue(timeDelay)
    }

}