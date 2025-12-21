package `in`.theplantsprouts.plantspace.data.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import java.util.Locale

/**
 * Helper class to manage location services
 */
class LocationManager(private val context: Context) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    /**
     * Get the current location of the device.
     * Requires ACCESS_FINE_LOCATION or ACCESS_COARSE_LOCATION permission.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        return try {
            // Try to get the last known location first as it's faster
            var location = fusedLocationClient.lastLocation.await()
            
            // If last known location is null, try to get a fresh update
            if (location == null) {
                location = fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY, 
                    null
                ).await()
            }
            
            location
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get address from coordinates using Geocoder
     */
    @Suppress("DEPRECATION")
    fun getAddressFromLocation(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                // Format: "City, State" or "City, Country"
                val city = address.locality ?: address.subAdminArea ?: ""
                val state = address.adminArea ?: ""
                val country = address.countryName ?: ""
                
                if (city.isNotBlank() && state.isNotBlank()) {
                    "$city, $state"
                } else if (city.isNotBlank()) {
                    "$city, $country"
                } else {
                    country
                }
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Unknown Location"
        }
    }
}
