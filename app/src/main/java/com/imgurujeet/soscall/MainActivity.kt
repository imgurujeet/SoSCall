package com.imgurujeet.soscall

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import com.imgurujeet.soscall.data.contacts.PhoneContact
import com.imgurujeet.soscall.data.location.LocationService
import com.imgurujeet.soscall.presentation.home.HomeScreen
import com.imgurujeet.soscall.presentation.home.HomeViewModel
import com.imgurujeet.soscall.ui.theme.SoSCallTheme

class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels()


    //permission constant
    private val REQUEST_CONTACT_PERMISSION = 1001

    //contact permission
    private val CONTACT_PERMISSION = arrayOf(
        android.Manifest.permission.READ_CONTACTS
    )

    fun hasContactPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestContactPermission() {
        requestPermissions(CONTACT_PERMISSION, REQUEST_CONTACT_PERMISSION)
    }



    //  NOTIFICATION PERMISSION
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            // After notification permission -> ask location next
            askLocationPermission()
        }

    // LOCATION PERMISSION
    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->

            val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

            if (fine || coarse) {
                startService(Intent(this, LocationService::class.java))
            }

            // After location permission -> ask SMS next
            askSmsPermission()
        }

    //  SMS PERMISSION
    private val smsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Done. No more permissions after this.
        }




    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        enableEdgeToEdge()
        setContent {
            SoSCallTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(modifier = Modifier.padding(innerPadding), viewModel = homeViewModel)

                }
            }
        }

        // Start chain
        askNotificationPermission()


    }


    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            askLocationPermission() // Skip if < Android 13
        }
    }

    private fun askLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun askSmsPermission() {
        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
    }



}

