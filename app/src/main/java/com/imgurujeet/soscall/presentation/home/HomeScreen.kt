package com.imgurujeet.soscall.presentation.home

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.imgurujeet.soscall.data.EmergencyContacts
import com.imgurujeet.soscall.data.contacts.PhoneContact
import com.imgurujeet.soscall.data.location.LocationBroadcastKeys


@Composable
fun HomeScreen(modifier: Modifier, viewModel: HomeViewModel) {



    // Context required for registering broadcast receiver
    val context = LocalContext.current

    // Whether contact picker is visible
    var showContactPicker by remember { mutableStateOf(false) }

    /**
     * BroadcastReceiver that listens for "LOCATION_UPDATE"
     * intent sent by LocationService.
     *
     * Each time a broadcast is received,
     * update ViewModel with new coordinates.
     */
    val receiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val lat = intent?.getDoubleExtra(LocationBroadcastKeys.EXTRA_LAT, 0.0) ?: 0.0
                val lon = intent?.getDoubleExtra(LocationBroadcastKeys.EXTRA_LON, 0.0) ?: 0.0
                viewModel.updateLocation(lat, lon)
            }
        }
    }

    /**
     * Register receiver ONLY while screen is active.
     * Automatically unregister when composable leaves UI.
     */
    DisposableEffect(Unit) {
        val filter = IntentFilter(LocationBroadcastKeys.ACTION_LOCATION_UPDATE)
        context.registerReceiver(
            receiver,
            filter,
            Context.RECEIVER_NOT_EXPORTED
        )


        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    /**
     * Collect current location from ViewModel.
     * Screen will recompose whenever value changes.
     */
    val location = viewModel.locationState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadEmergencyContacts(context)
    }

    val contacts = viewModel.emergencyContactsState.collectAsState()


    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    "Your Location",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)

                )
                Text(
                    location.value?.let {
                        "${it.latitude}, ${it.longitude}"
                    }?: "Fetching location...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground

                )
            }

        }
        Button(
            onClick = { viewModel.sendSOS(context)},
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .size(300.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFBE0B00),
                contentColor = Color.White,

            )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "SOS",
                    style = TextStyle(
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                )
                Text(
                    "TAP FOR HELP",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.8f)
                    ),
                )

            }
        }


        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Hold the button for 3 second to  alert your emergency contacts",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 250.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween

            ) {
                Text(
                    "Emergency Contacts",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    ),

                    )
                Text(
                    text = "Edit",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.primary
                    )

                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                contacts.value.forEachIndexed { index, contact ->
                    ContactBox(
                        contact = contact,
                        modifier = Modifier.clickable {
                            showContactPicker = true
                            viewModel.selectedContactIndex = index
                        }
                    )
                }

            }
        }


    }
    if (showContactPicker) {
        ContactPickerBottomSheet(
            context = context,
            viewModel = viewModel
        ) {
            showContactPicker = false
        }
    }

}


@Composable
fun ContactBox(
    contact: PhoneContact?,   // <-- nullable
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = CircleShape
                )
                .size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact?.name?.firstOrNull()?.uppercase() ?: "+",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                ),
            )
        }

        Text(
            text = contact?.name?.trim().ifNullOrBlank { "Add Contact" },
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            ),
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

// small extension helper if you want:
private inline fun String?.ifNullOrBlank(default: () -> String): String =
    if (this.isNullOrBlank()) default() else this



@Composable
fun ContactPickerBottomSheet(
    context: Context,
    viewModel: HomeViewModel,
    onDismiss: () -> Unit
) {
    val allContacts = remember { viewModel.getDeviceContacts(context) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 4.dp
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Select Contact",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(10.dp))

            LazyColumn {
                items(allContacts) { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.assignEmergencyContact(context, c)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = c.phone
                        )
                    }
                }
            }
        }
    }
}