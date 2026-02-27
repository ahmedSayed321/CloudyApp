package com.example.cloudyapp.utilites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloudyapp.R
import com.example.cloudyapp.presentation.view_model.settings.SettingsViewModel
import com.example.cloudyapp.ui.theme.Poppins
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalContext
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.presentation.map.fetchCurrentLocation
import com.example.cloudyapp.presentation.view.offline.OfflineScreen

private val CardBackground = Color(0xFF1E2A5E)
private val SelectedRadio  = Color(0xFF00C2FF)
private val TextPrimary    = Color.White
private val TextSecondary  = Color(0xFFB0BEC5)

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, onMapClick :() -> Unit ) {

    val viewModel: SettingsViewModel = viewModel()
    val context = LocalContext.current

    val networkMonitor = remember { NetworkMonitor(context) }
    val isConnected by networkMonitor.observeAsState(initial = true)

    if (!isConnected) {
        OfflineScreen()
        return
    }



    var languageIndex by remember {
        mutableStateOf(if (viewModel.language.value == "ar") 0 else 1)
    }

    var temperatureIndex by remember {
        mutableStateOf(
            if (viewModel.temperature.value == "metric"){0}
             else if(viewModel.temperature.value == "standard") {1}
             else 2
        ) }
    var locationIndex by remember { mutableStateOf(
        if(viewModel.location.value == "gps"){0}
               else 1) }

    var windIndex by remember {
        mutableStateOf(if (viewModel.wind.value == "metric") 0 else 1)
    }

    AnimatedBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Spacer(modifier = Modifier.height(45.dp))

            SettingCard(
                iconRes = R.drawable.globe,
                title = stringResource(R.string.language),
                options = listOf(
                    stringResource(R.string.arabic),
                    stringResource(R.string.english)
                ),
                selected = languageIndex,
                onSelect = {
                    languageIndex = it
                    val lang = if (it == 0) "ar" else "en"

                    viewModel.updateLanguage(lang)
                    //LocaleManager.setAppLanguage(lang)

                }
            )

            SettingCard(
                iconRes = R.drawable.thermometer,
                title = stringResource(R.string.temperature_unit),
                options = listOf(
                    stringResource(R.string.unit_celsius),
                    stringResource(R.string.unit_kelvin),
                    stringResource(R.string.unit_fahrenheit)),
                selected = temperatureIndex,
                onSelect = {
                    temperatureIndex = it
                    viewModel.updateTemperature(
                        if (it == 0){ "metric" }
                        else if(it == 1) {"standard"}
                        else "imperial")
                     //(context as Activity).recreate()
                }
            )

            SettingCard(
                iconRes = R.drawable.map,
                title = stringResource(R.string.location_determination),
                options = listOf(stringResource(R.string.gps), stringResource(R.string.map)),
                selected = locationIndex,
                onSelect = { locationIndex = it
                  if(it == 1){
                      onMapClick()
                      viewModel.updateLocationType("map")
                  }else{
                      fetchCurrentLocation(context, onLocationFetched = { latLng ->
                         LocalPrefsData.saveLocation(
                             context,
                             latLng.latitude,
                             latLng.longitude
                             )
                      })
                      viewModel.updateLocationType("gps")
                  }
                }
            )

        }
    }
}

@Composable
private fun SettingCard(
    iconRes: Int,
    title: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = CardBackground.copy(alpha = 0.75f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)        ) {
            options.forEachIndexed { index, label ->
                RadioOption(
                    label = label,
                    isSelected = index == selected,
                    onClick = { onSelect(index) }
                )
            }
        }
    }
}

@Composable
private fun RadioOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(end = 4.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onClick()
            }
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(
                    width = 2.dp,
                    color = if (isSelected) SelectedRadio else TextSecondary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = SelectedRadio,
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        Text(
            text = label,
            color = TextPrimary,
            fontFamily = Poppins,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

