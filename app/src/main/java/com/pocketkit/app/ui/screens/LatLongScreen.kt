package com.pocketkit.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pocketkit.app.logic.SensorMathEngine
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import com.pocketkit.app.ui.components.copyToClipboard

@SuppressLint("MissingPermission")
@Composable
fun LatLongScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasPermission = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    var location by remember { mutableStateOf<Location?>(null) }
    var statusText by remember { mutableStateOf("Waiting for GPS fix…") }

    DisposableEffect(hasPermission) {
        if (!hasPermission) {
            onDispose { }
        } else {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            // Grab best last-known location immediately
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            val lastKnown = providers.mapNotNull { provider ->
                runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
            }.maxByOrNull { it.time }
            if (lastKnown != null) {
                location = lastKnown
                statusText = "Last known fix (${lastKnown.provider}) — refining…"
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(loc: Location) {
                    location = loc
                    statusText = "Live fix via ${loc.provider ?: "GPS"}"
                }

                @Deprecated("Deprecated in Android API")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) {
                    statusText = "Location provider disabled — enable GPS in system settings"
                }
            }

            var registeredAny = false
            providers.forEach { provider ->
                runCatching {
                    if (locationManager.isProviderEnabled(provider)) {
                        locationManager.requestLocationUpdates(provider, 2000L, 0f, listener)
                        registeredAny = true
                    }
                }
            }
            if (!registeredAny && lastKnown == null) {
                statusText = "Location services appear to be off. Enable Location in Android Settings."
            }

            onDispose {
                runCatching { locationManager.removeUpdates(listener) }
            }
        }
    }

    ToolScaffold(title = "Lat / Long GPS", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!hasPermission) {
                SectionCard(title = "Location Permission Needed") {
                    Text(
                        text = "Grant location access to read your live latitude, longitude, altitude, and GPS accuracy.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text("Allow Location Access")
                    }
                }
            } else {
                SectionCard(title = "Status") {
                    Text(statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                val loc = location
                if (loc != null) {
                    val latStr = String.format("%.6f", loc.latitude)
                    val lonStr = String.format("%.6f", loc.longitude)
                    val pairStr = "$latStr, $lonStr"
                    val mapsUrl = "https://maps.google.com/?q=$latStr,$lonStr"

                    SectionCard(title = "Coordinates") {
                        CopyableValueRow("Latitude, Longitude", pairStr, monospace = true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CopyableValueRow("Latitude", latStr, monospace = true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CopyableValueRow("Longitude", lonStr, monospace = true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CopyableValueRow("DMS Latitude", SensorMathEngine.formatDms(loc.latitude, true), monospace = true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CopyableValueRow("DMS Longitude", SensorMathEngine.formatDms(loc.longitude, false), monospace = true)
                    }

                    SectionCard(title = "Telemetry") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Accuracy")
                            Text(String.format("±%.1f m", loc.accuracy), fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Altitude")
                            Text(
                                if (loc.hasAltitude()) String.format("%.1f m", loc.altitude) else "—",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Speed")
                            Text(
                                if (loc.hasSpeed()) String.format("%.1f km/h", loc.speed * 3.6f) else "—",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { copyToClipboard(context, "Maps Link", mapsUrl) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Copy Maps Link")
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$latStr,$lonStr?q=$latStr,$lonStr"))
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Map, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                            Text("Open Maps")
                        }
                    }
                }
            }
        }
    }
}
