package com.example.raithabharosa.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.raithabharosa.R
import com.example.raithabharosa.data.model.FarmData
import com.example.raithabharosa.data.model.HistoryItem
import com.example.raithabharosa.ui.components.ExpandableInputCard
import com.example.raithabharosa.ui.viewmodel.FarmUiState
import com.example.raithabharosa.ui.viewmodel.FarmViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Composable
fun InputScreen(navController: NavController, farmViewModel: FarmViewModel = viewModel()) {

    val context = LocalContext.current
    val farmState by farmViewModel.farmState
    val sharedPreferences = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

    var crop by rememberSaveable { mutableStateOf("Ragi") }
    var landArea by rememberSaveable { mutableStateOf("2.5") }
    var soilType by rememberSaveable { mutableStateOf("Red Soil") }
    var irrigation by rememberSaveable { mutableStateOf("Canal Water") }
    var fertilizer by rememberSaveable { mutableStateOf("Organic") }

    var isInitialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(farmState) {
        if (!isInitialized && farmState is FarmUiState.Success) {
            val data = (farmState as FarmUiState.Success).data
            crop = data.crop
            landArea = data.landArea
            soilType = data.soilType
            irrigation = data.irrigationSource
            fertilizer = data.fertilizerType
            isInitialized = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {
        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFF1B5E20))
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Eco, null, tint = Color.White, modifier = Modifier.size(40.dp))
                Text("Select Your Farm Data", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            
            Text("Active Crop Selection", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // VISUAL CROP SELECTOR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CropSelectCard("Paddy", R.drawable.paddy, crop == "Paddy") { crop = "Paddy" }
                CropSelectCard("Ragi", R.drawable.ragi, crop == "Ragi") { crop = "Ragi" }
                CropSelectCard("Sugarcane", R.drawable.sugarcane, crop == "Sugarcane") { crop = "Sugarcane" }
                CropSelectCard("Wheat", R.drawable.wheat, crop == "Wheat") { crop = "Wheat" }
                CropSelectCard("Cotton", R.drawable.cotton, crop == "Cotton") { crop = "Cotton" }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FARM DETAILS
            Text("Farm Settings", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            ExpandableInputCard("Land Area (Acres)", landArea, Icons.Default.Landscape) { onClose ->
                OutlinedTextField(
                    value = landArea,
                    onValueChange = { landArea = it },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    trailingIcon = { IconButton(onClick = onClose) { Icon(Icons.Default.Check, null, tint = Color(0xFF1B5E20)) } }
                )
            }

            ExpandableInputCard("Soil Type", soilType, Icons.Default.Terrain) { onClose ->
                listOf("Red Soil", "Black Soil", "Sandy").forEach { item ->
                    Text(item, modifier = Modifier.fillMaxWidth().clickable { soilType = item; onClose() }.padding(14.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }

            ExpandableInputCard("Irrigation", irrigation, Icons.Default.WaterDrop) { onClose ->
                listOf("Canal Water", "Borewell", "Drip System").forEach { item ->
                    Text(item, modifier = Modifier.fillMaxWidth().clickable { irrigation = item; onClose() }.padding(14.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // SAVE ACTION
            Button(
                onClick = {
                    val farmData = FarmData(
                        crop = crop,
                        landArea = landArea,
                        soilType = soilType,
                        irrigationSource = irrigation,
                        fertilizerType = fertilizer,
                        moistureLevel = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.moistureLevel else "45%",
                        phLevel = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.phLevel else 6.8,
                        nitrogen = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.nitrogen else "Medium",
                        phosphorus = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.phosphorus else "Low",
                        potassium = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.potassium else "High"
                    )

                    farmViewModel.updateFarmData(farmData) {
                        val historyJson = sharedPreferences.getString("history_data", "[]")
                        val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
                        val historyList: MutableList<HistoryItem> = Gson().fromJson(historyJson, type) ?: mutableListOf()
                        
                        historyList.add(HistoryItem(
                            id = UUID.randomUUID().toString(),
                            type = "Update",
                            title = "Selected $crop",
                            date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM")),
                            description = "Land configured: $landArea Acres"
                        ))
                        sharedPreferences.edit().putString("history_data", Gson().toJson(historyList)).apply()
                        
                        Toast.makeText(context, "Farm Data Updated!", Toast.LENGTH_SHORT).show()
                        navController.navigate("calendar")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm Selection", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun CropSelectCard(name: String, imageRes: Int, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(110.dp)
            .height(130.dp)
            .clickable { onClick() }
            .border(
                width = 3.dp, 
                color = if (isSelected) Color(0xFF43A047) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier.size(60.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (isSelected) Color(0xFF1B5E20) else Color.Gray)
        }
    }
}
