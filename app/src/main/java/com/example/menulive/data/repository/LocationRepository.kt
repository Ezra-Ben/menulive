package com.example.menulive.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Task
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationRepository(context: Context, apiKey: String) {

    private val appContext = context.applicationContext
    private val geocoder = Geocoder(appContext, Locale.getDefault())

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val placesClient: PlacesClient = run {
        try {
            Places.initializeWithNewPlacesApiEnabled(appContext, apiKey)
            Log.d("LocationRepo", "Places SDK initialized with New API support (Key starts with ${apiKey.take(4)})")
        } catch (e: Exception) {
            if (!Places.isInitialized()) {
                Places.initialize(appContext, apiKey)
            }
        }
        Places.createClient(appContext)
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return withContext(Dispatchers.IO) {
            try {
                withTimeoutOrNull(10_000L) {
                    val precise = awaitTask(
                        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null),
                        "getCurrentLocation"
                    )
                    val location = precise ?: awaitTask(fusedLocationClient.lastLocation, "lastLocation")
                    location?.let { it.latitude to it.longitude }
                }
            } catch (e: Exception) {
                Log.e("LocationRepo", "Error getting location: ${e.message}")
                null
            }
        }
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            val result = addresses.firstOrNull()?.getAddressLine(0)
                            if (continuation.isActive) continuation.resume(result)
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    addresses?.firstOrNull()?.getAddressLine(0)
                }
            } catch (ex: Exception) {
                Log.e("LocationRepo", "Reverse geocode failed", ex)
                null
            }
        }
    }

    suspend fun fetchPredictions(query: String): List<PlaceSuggestion> {
        if (query.length < 3) return emptyList()

        val request = FindAutocompletePredictionsRequest.builder()
            .setQuery(query)
            .build()

        // Propagate error 9011 to ViewModel if it still occurs
        val response = awaitTask(placesClient.findAutocompletePredictions(request), "fetchPredictions")
        return response?.autocompletePredictions
            ?.map { PlaceSuggestion(it.placeId, it.getFullText(null).toString()) }
            .orEmpty()
    }

    suspend fun fetchPlace(placeId: String): PlaceDetails? {
        val request = FetchPlaceRequest.builder(
            placeId,
            listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS)
        ).build()

        return try {
            val response = awaitTask(placesClient.fetchPlace(request), "fetchPlace")
            val place = response?.place ?: return null
            val latLng = place.latLng ?: return null

            PlaceDetails(
                latitude = latLng.latitude,
                longitude = latLng.longitude,
                address = place.address.orEmpty()
            )
        } catch (e: Exception) {
            Log.e("LocationRepo", "FetchPlace failed: ${e.message}")
            null
        }
    }

    private suspend fun <T> awaitTask(task: Task<T>, label: String): T? {
        return suspendCancellableCoroutine { continuation ->
            task.addOnSuccessListener { 
                if (continuation.isActive) continuation.resume(it) 
            }.addOnFailureListener { exception ->
                Log.e("LocationRepo", "Task $label failed: ${exception.message}")
                if (continuation.isActive) continuation.resumeWithException(exception)
            }
        }
    }
}

data class PlaceSuggestion(val placeId: String, val description: String)
data class PlaceDetails(val latitude: Double, val longitude: Double, val address: String)
