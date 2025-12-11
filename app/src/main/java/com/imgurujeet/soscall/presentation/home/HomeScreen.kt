package com.imgurujeet.soscall.presentation.home

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.imgurujeet.soscall.MainActivity
import com.imgurujeet.soscall.data.contacts.PhoneContact
import com.imgurujeet.soscall.data.location.LocationBroadcastKeys
import com.imgurujeet.soscall.presentation.components.ContactBox
import com.imgurujeet.soscall.presentation.components.ContactPickerBottomSheet
import kotlinx.coroutines.delay


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(modifier: Modifier, viewModel: HomeViewModel) {


    // Context required for registering broadcast receiver
    val context = LocalContext.current
    val activity = context as MainActivity

    // Whether contact picker is visible
    var showContactPicker by remember { mutableStateOf(false) }
    var editable by rememberSaveable { mutableStateOf(false) }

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
        var isHolding by remember { mutableStateOf(false) }
        var countdown by remember { mutableStateOf(3) }
        // countdown logic
        LaunchedEffect(isHolding) {
            if (isHolding) {
                countdown = 3
                for (i in 3 downTo 1) {
                    countdown = i
                    delay(1000)
                }
                // still holding after 3 sec?
                if (isHolding) {
                    viewModel.sendSOS(context)
                    Toast.makeText(context, "Sending SOS...", Toast.LENGTH_SHORT).show()
                }
                // reset UI AFTER sending
                isHolding = false
            }
        }

        // Animate color change smoothly when holding
        val buttonColor by animateColorAsState(
            targetValue = if (isHolding) Color(0xFF480500) else Color(0xFFBE0B00),
            label = "HoldColor"
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(buttonColor)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isHolding = true
                            tryAwaitRelease()

                            // released early → reset
                            if (isHolding) {
                                isHolding = false
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    if (isHolding) "$countdown" else "SOS",
                    style = TextStyle(
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = if(isHolding) Color.White.copy(alpha = 0.8f) else Color.White
                    )
                )
                Text(
                    if (isHolding) "Keep Holding..." else "HOLD FOR HELP",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = if(isHolding) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.8f)
                    )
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
                    ,
                    modifier = Modifier.clickable {
                        editable = !editable
                    }

                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                contacts.value.forEachIndexed { index, contact ->
                    ContactBox(
                        contact = contact,
                        onClick = {
                            if(activity.hasContactPermission()){
                                showContactPicker = true
                                viewModel.selectedContactIndex = index
                            }
                            else {  activity.requestContactPermission()
                            }

                        },
                        onRemove = { viewModel.removeEmergencyContact(context, index) },
                        editable = editable

                    )
                }

            }
        }


    }
    if (showContactPicker ) {

        ContactPickerBottomSheet(
            context = context,
            viewModel = viewModel
        ) {
            showContactPicker = false
        }
    }

}
