package com.example.locationapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import java.util.Locale

class LocationUtilities(val context : Context) {

    private val _fusedLocationProvider : FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // 👇 Store callback as a property
    private var locationCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun requestLocationUpdate(viewModel: LocationViewModel) {
        // 👉 First, get last known location immediately
        _fusedLocationProvider.lastLocation.addOnSuccessListener { location ->
            location?.let {
                viewModel.updateLocation(LocationDat(it.latitude, it.longitude))
            }
        }

        // Then set up callback for future updates
        if (locationCallback == null) {
            locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    locationResult.lastLocation?.let {
                        val location = LocationDat(latitude = it.latitude, longtitude = it.longitude)
                        viewModel.updateLocation(location)
                    }
                }
            }
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 1000
        ).build()

        _fusedLocationProvider.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }


    fun stopLocationUpdates() {
        locationCallback?.let {
            _fusedLocationProvider.removeLocationUpdates(it)
        }
    }

    fun hasLocationPermission(context : Context) : Boolean {
        return ContextCompat.checkSelfPermission(context , Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(context , Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun reverseGeoCordinate(Location : LocationDat) : String {
        val geocoder = Geocoder(context , Locale.getDefault())
        val coordinate = LatLng(Location.latitude , Location.longtitude)
        val address : MutableList<Address>? =
            geocoder.getFromLocation(coordinate.latitude , coordinate.longitude , 1)
        return if(address?.isNotEmpty() == true) {
            address[0].getAddressLine(0)
        } else {
            "Address Not Found"
        }
    }
}
