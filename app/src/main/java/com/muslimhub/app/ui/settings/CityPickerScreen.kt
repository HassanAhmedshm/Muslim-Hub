@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.muslimhub.app.ui.settings

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.alarm.LocationHelper
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.AzkarRepository
import com.muslimhub.app.data.repository.WorldCities
import com.muslimhub.app.ui.components.ResponsiveScreenContainer

@Composable
fun CityPickerScreen(
    container: AppContainer,
    settings: UserSettings,
    onBack: () -> Unit
) {
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container))
    val isDetectingGps by vm.isDetectingGps.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    var query by remember { mutableStateOf("") }
    var showCustomCoordsDialog by remember { mutableStateOf(false) }

    val onGpsDone: (SettingsViewModel.GpsStatus) -> Unit = { status ->
        val msg = when (status) {
            SettingsViewModel.GpsStatus.SUCCESS -> strings.gpsSuccessToast
            SettingsViewModel.GpsStatus.DISABLED -> strings.gpsDisabledError
            SettingsViewModel.GpsStatus.FAILED -> strings.gpsFailedError
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        if (status == SettingsViewModel.GpsStatus.SUCCESS) onBack()
    }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            vm.detectGps(context, onGpsDone)
        }
    }

    val filteredCities = remember(query) {
        val q = AzkarRepository.normalizeArabicForSearch(query.trim())
        if (q.isEmpty()) WorldCities.all
        else WorldCities.all.filter { city ->
            city.nameEn.lowercase().contains(q) ||
                city.countryEn.lowercase().contains(q) ||
                AzkarRepository.normalizeArabicForSearch(city.nameAr).contains(q) ||
                AzkarRepository.normalizeArabicForSearch(city.countryAr).contains(q)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.cityPickerTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ResponsiveScreenContainer {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(strings.citySearchHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (LocationHelper.hasLocationPermission(context)) {
                                    vm.detectGps(context, onGpsDone)
                                } else {
                                    locLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !isDetectingGps,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            if (isDetectingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(AppIcons.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(strings.detectGpsButton)
                        }

                        OutlinedButton(
                            onClick = { showCustomCoordsDialog = true },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(strings.customCoordinatesTitle)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }

            items(filteredCities, key = { it.id }) { city ->
                val isCurrent = settings.isLocationConfigured &&
                    kotlin.math.abs(settings.latitude - city.latitude) < 0.05 &&
                    kotlin.math.abs(settings.longitude - city.longitude) < 0.05

                ResponsiveScreenContainer {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                vm.selectCity(context, city)
                                onBack()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.ARABIC) city.nameAr else city.nameEn,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (lang == AppLanguage.ARABIC) city.countryAr else city.countryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomCoordsDialog) {
        var name by remember { mutableStateOf("") }
        var latText by remember { mutableStateOf(settings.latitude.toString()) }
        var lonText by remember { mutableStateOf(settings.longitude.toString()) }
        val lat = latText.toDoubleOrNull()
        val lon = lonText.toDoubleOrNull()
        val valid = lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0

        AlertDialog(
            onDismissRequest = { showCustomCoordsDialog = false },
            title = { Text(strings.customCoordinatesTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.customCityNameHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = latText,
                        onValueChange = { latText = it },
                        label = { Text(strings.latitudeHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lonText,
                        onValueChange = { lonText = it },
                        label = { Text(strings.longitudeHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                            vm.setCustomCoordinates(context, name, lat, lon)
                            showCustomCoordsDialog = false
                            onBack()
                        }
                    },
                    enabled = valid
                ) {
                    Text(strings.applyCoordinates)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCoordsDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
