package com.example.raithabharosa.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.raithabharosa.ui.components.ExpandableInputCard
import com.example.raithabharosa.ui.components.SoilItem

@Composable
fun InputScreen(navController: NavController) {

    val context = LocalContext.current

    // ✅ STATES
    var crop by rememberSaveable { mutableStateOf("Ragi") }
    var landArea by rememberSaveable { mutableStateOf("2.5") }
    var soilType by rememberSaveable { mutableStateOf("Red Soil") }
    var irrigation by rememberSaveable { mutableStateOf("Canal Water") }
    var fertilizer by rememberSaveable { mutableStateOf("Organic") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {

        // 🔰 HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF1B5E20))
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Eco, null, tint = Color.White)
                Text("Raitha Bharosa", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Smart Farming", color = Color.White)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            Text("Input Details", fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            // 🌾 CROP
            ExpandableInputCard("Select Crop", crop, Icons.Default.Eco) {
                listOf("Ragi", "Paddy", "Sugarcane", "Wheat").forEach {
                    Text(
                        it,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { crop = it }
                            .padding(8.dp)
                    )
                }
            }

            // 🏡 LAND AREA
            ExpandableInputCard("Land Area", landArea, Icons.Default.Home) {
                OutlinedTextField(
                    value = landArea,
                    onValueChange = { landArea = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 🌱 SOIL TYPE
            ExpandableInputCard("Soil Type", soilType, Icons.Default.Science) {
                listOf("Red Soil", "Black Soil", "Sandy", "Clay").forEach {
                    Text(
                        it,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { soilType = it }
                            .padding(8.dp)
                    )
                }
            }

            // 🌊 IRRIGATION
            ExpandableInputCard("Irrigation Source", irrigation, Icons.Default.Opacity) {
                listOf(
                    "Canal Water",
                    "Borewell",
                    "Rain-fed",
                    "Tank / Pond",
                    "River Lift",
                    "Drip System",
                    "Mixed Source"
                ).forEach {
                    Text(
                        it,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { irrigation = it }
                            .padding(8.dp)
                    )
                }
            }

            // 🌿 FERTILIZER
            ExpandableInputCard("Fertilizer Type", fertilizer, Icons.Default.Science) {
                listOf("Organic", "Chemical", "Mixed", "None").forEach {
                    Text(
                        it,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { fertilizer = it }
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🌱 SOIL INFO
            Text("Soil Information", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SoilItem("pH", "6.8", Color.Green)
                SoilItem("N", "Medium", Color(0xFFFFA000))
                SoilItem("P", "Low", Color.Red)
                SoilItem("K", "High", Color.Green)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 💾 SAVE BUTTON
            Button(
                onClick = {

                    Toast.makeText(context, "Saved Successfully!", Toast.LENGTH_SHORT).show()

                    // ✅ SAVE DATA FIRST
                    navController.currentBackStackEntry?.savedStateHandle?.set("crop", crop)
                    navController.currentBackStackEntry?.savedStateHandle?.set("soil", soilType)
                    navController.currentBackStackEntry?.savedStateHandle?.set("irrigation", irrigation)
                    navController.currentBackStackEntry?.savedStateHandle?.set("fertilizer", fertilizer)

                    // ✅ NAVIGATE
                    navController.navigate("calendar") {
                        popUpTo("input") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Text("Save & Continue", color = Color.White)
            }
        }
    }
}
