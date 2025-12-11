package com.imgurujeet.soscall.presentation.home

import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.imgurujeet.soscall.data.contacts.EmergencyContactsStorage
import com.imgurujeet.soscall.data.contacts.PhoneContact
import com.imgurujeet.soscall.data.contacts.PhoneContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.imgurujeet.soscall.data.location.LocationData

/**
 * Holds UI state related to live location.
 */
class HomeViewModel : ViewModel() {

    private val repo = PhoneContactRepository()
    var selectedContactIndex: Int? = null
    private val EMPTY_CONTACT = PhoneContact("", "")


    private val _locationState = MutableStateFlow<LocationData?>(null)
    val locationState = _locationState.asStateFlow()

    // Default 5 null slots
    private val _emergencyContactsState =
        MutableStateFlow<List<PhoneContact?>>(List(5) { null })

    val emergencyContactsState = _emergencyContactsState.asStateFlow()

    // ------------------ LOCATION -------------------- //

    fun updateLocation(lat: Double, lon: Double) {
        _locationState.value = LocationData(lat, lon)
    }

    // ------------------ CONTACTS STORAGE -------------------- //

    fun loadEmergencyContacts(context: Context) {
        val saved = repo.getEmergencyContacts(context)

        // Ensure always 5 slots
        val fixedSize = saved.toMutableList()
        while (fixedSize.size < 5) fixedSize.add(null)

        _emergencyContactsState.value = fixedSize
        println("DEBUG: Loaded contacts: $fixedSize")
    }

    fun getDeviceContacts(context: Context): List<PhoneContact> {
        return repo.getDeviceContacts(context).filterNotNull()
    }

    fun assignEmergencyContact(context: Context, phoneContact: PhoneContact) {
        val current = _emergencyContactsState.value.toMutableList()
        val index = selectedContactIndex ?: return

        if (index in current.indices) {
            current[index] = phoneContact
        }

        _emergencyContactsState.value = current
        repo.saveEmergencyContacts(context, current)

        println("DEBUG: Saved contacts: $current")
    }


    //delete saved contacts
    fun removeEmergencyContact(context: Context, index: Int) {
        val current = _emergencyContactsState.value.toMutableList()

        // Ensure the index is valid
        if (index !in current.indices) return

        // Remove the contact
        current[index] = EMPTY_CONTACT


        // Update state
        _emergencyContactsState.value = current

        // Persist to repository
        repo.saveEmergencyContacts(context, current)

        println("DEBUG: Removed contact at index $index. Updated list: $current")
    }



    // send SOS message

    fun sendSOS(context: Context) {
        val location = locationState.value
        val contacts = emergencyContactsState.value

        if (location == null) {
            println("DEBUG: Location not available yet")
            return
        }

        if (!checkSMSPermission(context)) {
            println("DEBUG: SMS permission missing")
            return
        }

        // Sub ID needed on Android 12+
        val subId = android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId()
        val smsManager = android.telephony.SmsManager.getSmsManagerForSubscriptionId(subId)

        val lat = location.latitude
        val lon = location.longitude

        val mapLink = "https://maps.google.com/?q=$lat,$lon"

        val message = """
        $mapLink
    """.trimIndent()

        println("DEBUG: Sending SOS to: $contacts")

        contacts.forEachIndexed { index, contact ->

            // ignore unused slots
            if (contact == null) return@forEachIndexed

            // clean number
            val sanitized = contact.phone
                .replace(" ", "")
                .replace("-", "")
                .trim()

            // validate number
            if (!sanitized.matches(Regex("^\\+?\\d{10,14}$"))) {
                println("DEBUG INVALID NUMBER: $sanitized")
                return@forEachIndexed
            }

            // staggered sending to avoid carrier spam block
            val delayMs = index * 4000L  // 4 seconds per number

            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    smsManager.sendTextMessage(
                        sanitized,
                        null,
                        message,
                        null,
                        null
                    )
                    println("SMS Sent → $sanitized")
                    Toast.makeText(context, "SMS Sent", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    println("SMS Failed → $sanitized")
                    e.printStackTrace()
                }
            }, delayMs)
        }
    }



    private fun checkSMSPermission(context: Context): Boolean {
        return androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }


}
