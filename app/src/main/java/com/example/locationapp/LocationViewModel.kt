package com.example.locationapp

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class LocationViewModel : ViewModel() {
    private val _location = mutableStateOf<LocationDat?>(null)
    val location : State<LocationDat?> = _location

    fun updateLocation (location: LocationDat) {
        _location.value = location
    }

}