package com.imgurujeet.soscall

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
    private val CONTACT_PERMISSION = arrayOf(
        android.Manifest.permission.READ_CONTACTS
    )

    private val smsPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if(granted) {
                println("DEBUG: SMS Permission Granted")
            } else {
                println("DEBUG: SMS Permission Denied")
            }
        }



    private val REQUEST_CONTACT_PERMISSION = 1001

    private fun requestContactPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(CONTACT_PERMISSION, REQUEST_CONTACT_PERMISSION)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intent = Intent(this, LocationService::class.java)
        startService(intent)

        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)

        enableEdgeToEdge()
        setContent {
            SoSCallTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(modifier = Modifier.padding(innerPadding), viewModel = homeViewModel)

                }
            }
        }
    }
}

