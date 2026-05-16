package com.example.raithabharosa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.raithabharosa.R
import com.example.raithabharosa.data.model.WeatherData
import com.example.raithabharosa.ui.components.CropCard
import com.example.raithabharosa.ui.viewmodel.WeatherUiState
import com.example.raithabharosa.ui.viewmodel.WeatherViewModel

@Composable
fun HomeScreen(navController: NavController, weatherViewModel: WeatherViewModel = viewModel()) {
    val weatherState by weatherViewModel.weatherState

    Scaffold(
        bottomBar = { CustomBottomNav(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFA))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 🔝 TOP HEADER
            TopSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 🌤 WEATHER CARD
            when (weatherState) {
                is WeatherUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF1B5E20))
                    }
                }
                is WeatherUiState.Success -> {
                    WeatherCardSection((weatherState as WeatherUiState.Success).data)
                }
                is WeatherUiState.Error -> {
                    Text(
                        text = "Error: ${(weatherState as WeatherUiState.Error).message}",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                    // Optionally show a retry button
                    Button(onClick = { weatherViewModel.fetchWeatherData() }) {
                        Text("Retry")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🌾 SELECT CROP SECTION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Crop", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "View All",
                    color = Color(0xFF2E7D32),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { 
                        navController.navigate("select_crop")
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CropCard("Ragi", R.drawable.ragi, true, modifier = Modifier.weight(1f))
                CropCard("Paddy", R.drawable.paddy, false, modifier = Modifier.weight(1f))
                CropCard("Sugarcane", R.drawable.sugarcane, false, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🧩 FEATURES GRID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureCard("Soil Health", R.drawable.soil_health, Modifier.weight(1f))
                FeatureCard("Weather", R.drawable.weather, Modifier.weight(1f))
                FeatureCard("Krishi Calendar", R.drawable.calendar, Modifier.weight(1f)) {
                    navController.navigate("calendar")
                }
                FeatureCard("Market Prices", R.drawable.market, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 💡 FARMING TIPS
            FarmingTipsSection()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TopSection() {
    Box(modifier = Modifier.fillMaxWidth()) {
        Icon(
            Icons.Default.Menu,
            contentDescription = "Menu",
            modifier = Modifier.align(Alignment.TopStart).size(28.dp).clickable { }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(60.dp)
            )
            Text(
                "Raitha Bharosa",
                color = Color(0xFF1B5E20),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Smart Farming, Better Tomorrow",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            Icon(
                Icons.Default.NotificationsNone,
                contentDescription = "Notifications",
                modifier = Modifier.size(28.dp)
            )
            Surface(
                color = Color.Red,
                shape = CircleShape,
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
            ) {
                Text(
                    "3",
                    color = Color.White,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(1.dp)
                )
            }
        }
    }
}

@Composable
fun WeatherCardSection(data: WeatherData) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Good Morning, Farmer! 🌾",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Bengaluru, Karnataka",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = data.temperature,
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = data.condition,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 16.sp
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.weather),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f), thickness = 1.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetric("Humidity", data.humidity)
                VerticalMetricDivider()
                WeatherMetric("Soil Moisture", data.soilMoisture)
                VerticalMetricDivider()
                WeatherMetric("Wind", data.windSpeed)
            }
        }
    }
}

@Composable
fun WeatherMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun VerticalMetricDivider() {
    Box(
        modifier = Modifier
            .height(30.dp)
            .width(1.dp)
            .background(Color.White.copy(alpha = 0.3f))
    )
}

@Composable
fun FeatureCard(title: String, iconRes: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                title,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                lineHeight = 12.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
fun FarmingTipsSection() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.framer),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Farming Tips",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20),
                    fontSize = 16.sp
                )
                Text(
                    "Get best practices and expert advice for better yield.",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    lineHeight = 16.sp
                )
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(36.dp).clickable { }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun CustomBottomNav(navController: NavController) {
    Surface(
        color = Color.White,
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            BottomNavItem("Home", Icons.Default.Home, true) {
                // already home
            }

            BottomNavItem("Input", Icons.Default.Eco, false) {
                navController.navigate("input")
            }

            BottomNavItem("Calendar", Icons.Default.CalendarToday, false) {
                navController.navigate("calendar")
            }
        }
    }
}
@Composable
fun BottomNavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) Color(0xFF2E7D32) else Color.Gray,
            modifier = Modifier.size(26.dp)
        )
        Text(
            label,
            color = if (selected) Color(0xFF2E7D32) else Color.Gray,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
