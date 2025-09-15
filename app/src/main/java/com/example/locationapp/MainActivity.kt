package com.example.locationapp

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locationapp.ui.theme.LocationAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val veiwModel : LocationViewModel = viewModel()
            LocationAppTheme {
                Surface (
                    modifier = Modifier.fillMaxSize() ,
                    color = MaterialTheme.colorScheme.background
                ) {
                    MyApp(veiwModel)
                }
            }
        }
    }
}

@Composable
fun MyApp(viewModel: LocationViewModel) {
    val context = LocalContext.current
    val LocalUtilis = LocationUtilities(context)
    locationDisplay(LocalUtilis , viewModel , context)
}

@Composable
fun locationDisplay (
    locationUtilitis : LocationUtilities,
    viewModel: LocationViewModel,
    context : Context
) {

    val location = viewModel.location.value

    val address = location?.let {
        LocationUtilities(context).reverseGeoCordinate(location)
    }

    val requestPermissionChecker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions() ,
        onResult = {
            permissions ->
            if(permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true &&
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {

                locationUtilitis.requestLocationUpdate(viewModel)
            } else {
                val rationaleRequired = ActivityCompat.shouldShowRequestPermissionRationale(
                    context as MainActivity ,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    context ,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
                if(rationaleRequired) {
                    Toast.makeText(context ,"Location permission is required to use this feature" , Toast.LENGTH_LONG)
                        .show()
                } else {
                    Toast.makeText(context , "Location permission is required ... Please enable it through your settings" , Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    )

    Column (
        modifier = Modifier.fillMaxSize() ,
        horizontalAlignment = Alignment.CenterHorizontally ,
        verticalArrangement = Arrangement.Center
    ) {
        if(location != null) {
            Text("Location : ${location.latitude} ${location.longtitude} \n ${address}")
        } else {
            Text("No location received")
        }

        Button(onClick = {
            if(locationUtilitis.hasLocationPermission(context)) {
                Toast.makeText(context, "Has permission, requesting location", Toast.LENGTH_SHORT).show()
                locationUtilitis.requestLocationUpdate(viewModel)
            } else {
                Toast.makeText(context, "Requesting permission...", Toast.LENGTH_SHORT).show()
                requestPermissionChecker.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION , Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }) {
            Text("Get Location")
        }

    }
}