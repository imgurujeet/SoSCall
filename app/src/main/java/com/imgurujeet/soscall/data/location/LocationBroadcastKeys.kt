package com.imgurujeet.soscall.data.location

/**
 * Centralized keys for sending/receiving location data
 * through local broadcast system.
 *
 * Avoids hardcoded strings and prevents typing mistakes.
 */
object LocationBroadcastKeys {

    /** Local broadcast action identifier for location updates */
    const val ACTION_LOCATION_UPDATE = "LOCATION_UPDATE"

    /** Latitude field sent as broadcast extra */
    const val EXTRA_LAT = "lat"

    /** Longitude field sent as broadcast extra */
    const val EXTRA_LON = "lon"
}
