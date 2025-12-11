package com.imgurujeet.soscall.data.location

import android.Manifest.permission.*
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.imgurujeet.soscall.CHANNEL_ID
import com.imgurujeet.soscall.R

/**
 * Foreground service responsible for continuously retrieving
 * and broadcasting device location.
 *
 * This service:
 * 1. Starts in foreground (required for continuous GPS access)
 * 2. Requests regular location updates from FusedLocationProviderClient
 * 3. Updates a persistent notification with current lat/lon
 * 4. Broadcasts updated location to be consumed by UI/ViewModel
 */

object LocationServiceActions {
    const val STOP_SERVICE = "STOP_SERVICE"
}
class LocationService : Service() {

    /**
     * Fused provider instance to access Android Location API.
     * Lazily initialized to avoid unnecessary creation.
     */
    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    /**
     * Location request configuration:
     * - HIGH ACCURACY for reliable emergency tracking
     * - Updates every 10 seconds
     * - If available sooner, minimum 5 seconds
     */
    private val locationRequest by lazy {
        LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000 // request location every 2 seconds
        )
            .setWaitForAccurateLocation(true)            // Ensures GPS accuracy, not network fallback
            .setMinUpdateIntervalMillis(500)            // fastest 1s
            .setMinUpdateDistanceMeters(0f)              // update on 2 meters move
            .build()
    }


    /**
     * Receives location updates from GPS provider.
     * Whenever new location arrives:
     * - update notification text
     * - broadcast data for UI consumption
     */
    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {

            // If location is null, skip
            val lat = result.lastLocation?.latitude ?: return
            val lon = result.lastLocation?.longitude ?: return

            // Show updated coordinates in notification bar
            updateNotification(lat, lon)

            // Send location to UI layer via broadcast
            broadcastLocation(lat, lon)
        }
    }

    /**
     * On creation:
     * 1. Convert service to foreground
     * 2. Begin receiving live location updates
     */
    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        startLocationUpdates()
    }

    /**
     * Ensures service restarts automatically
     * if killed by system.
     */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // If user clicked Stop button
        if (intent?.action == LocationServiceActions.STOP_SERVICE) {
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    /**
     * Not used here because this service
     * is not designed to be bound.
     */
    override fun onBind(intent: Intent?): IBinder? = null

    /**
     * When service is destroyed:
     * stop further GPS updates to prevent:
     * - battery drain
     * - memory leaks
     */
    override fun onDestroy() {
        super.onDestroy()
        fusedClient.removeLocationUpdates(locationCallback)
    }

    // --------------------------------------------------------------------
    // LOCATION FLOW SETUP
    // --------------------------------------------------------------------

    /**
     * Connect to GPS provider ONLY if permissions are granted.
     * Starts continuous listening of location updates.
     */
    private fun startLocationUpdates() {

        // If both fine and coarse permissions missing → abort silently
        if (!hasLocationPermission()) return

        fusedClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            mainLooper
        )
    }

    /**
     * Check the app has any valid location permission
     * required for fused provider access.
     */
    private fun hasLocationPermission(): Boolean {
        val fine = ActivityCompat.checkSelfPermission(this, ACCESS_FINE_LOCATION)
        val coarse = ActivityCompat.checkSelfPermission(this, ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED ||
                coarse == PackageManager.PERMISSION_GRANTED
    }

    // --------------------------------------------------------------------
    // FOREGROUND SERVICE + NOTIFICATION
    // --------------------------------------------------------------------

    /**
     * Required by Android:
     * Location tracking MUST run as foreground service.
     *
     * Creates persistent notification that indicates
     * that the device location is being actively tracked.
     */
    private fun startForegroundNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                1,
                buildNotification(null, null),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(1, buildNotification(null, null))
        }
    }


    private fun updateNotification(lat: Double, lon: Double) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                1,
                buildNotification(lat, lon),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(1, buildNotification(lat, lon))
        }
    }


    private fun buildNotification(lat: Double?, lon: Double?): Notification {

        val stopIntent = Intent(this, LocationService::class.java).apply {
            action = LocationServiceActions.STOP_SERVICE
        }

        val pendingStopIntent = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = if (lat != null && lon != null) "$lat , $lon" else "Fetching location..."

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("SOS Tracking Active")
            .setContentText(text)

            .setOngoing(true)     // Sticky
            .setAutoCancel(false) // Cannot clear
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

            // always include STOP button
            .addAction(0, "Stop Tracking", pendingStopIntent)
            .build()

        // Prevent swipe removal
        notification.flags = notification.flags or Notification.FLAG_NO_CLEAR

        return notification
    }


    // --------------------------------------------------------------------
    // UI COMMUNICATION LAYER
    // --------------------------------------------------------------------

    /**
     * Sends location updates to the UI (HomeScreen)
     * via a local broadcast.
     *
     * Composable registers a receiver and passes values
     * to ViewModel, ensuring proper one-way state flow.
     */
    private fun broadcastLocation(lat: Double, lon: Double) {

        val intent = Intent(LocationBroadcastKeys.ACTION_LOCATION_UPDATE).apply {
            putExtra(LocationBroadcastKeys.EXTRA_LAT, lat)
            putExtra(LocationBroadcastKeys.EXTRA_LON, lon)

            //  FOR ANDROID 13/14
            setPackage(packageName)
        }

        // Local system dispatch to UI layers
        sendBroadcast(intent)


    }
}
