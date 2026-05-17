package com.example.raithabharosa.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.raithabharosa.R
import com.example.raithabharosa.ui.components.CropCard
import com.example.raithabharosa.ui.viewmodel.FarmUiState
import com.example.raithabharosa.ui.viewmodel.FarmViewModel
import com.example.raithabharosa.ui.viewmodel.WeatherData
import com.example.raithabharosa.ui.viewmodel.WeatherUiState
import com.example.raithabharosa.ui.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController, 
    weatherViewModel: WeatherViewModel = viewModel(),
    farmViewModel: FarmViewModel = viewModel()
) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }
    
    val email = sharedPreferences.getString("current_user_email", "") ?: ""
    val name = sharedPreferences.getString("user_name_$email", "Farmer") ?: "Farmer"
    
    var notificationCount by remember { mutableIntStateOf(sharedPreferences.getInt("notification_count", 0)) }
    val lastNotification = sharedPreferences.getString("last_notification", "Welcome to Raitha Bharosa!")

    val weatherState by weatherViewModel.weatherState
    val farmState by farmViewModel.farmState
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showTipsDialog by remember { mutableStateOf(false) }
    var tipsTitle by remember { mutableStateOf("") }
    var tipsList by remember { mutableStateOf(listOf<String>()) }

    // Farmer Tips Cycling State
    val farmerTips = listOf(
        "Use certified seeds for better germination and disease resistance.",
        "Implement drip irrigation to save water and reduce weed growth.",
        "Practice Integrated Pest Management (IPM) for eco-friendly farming.",
        "Maintain farm records to track expenses and calculate profits.",
        "Keep farm machinery clean and serviced for long-lasting usage."
    )
    var currentTipIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        weatherViewModel.fetchWeatherData("Bengaluru")
        farmViewModel.fetchFarmData()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = Color.White
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFF1B5E20)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = email, color = Color.Gray, fontSize = 14.sp)
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                
                NavigationDrawerItem(
                    label = { Text("My Account") },
                    selected = false,
                    onClick = { 
                        scope.launch { drawerState.close() }
                        navController.navigate("account") 
                    },
                    icon = { Icon(Icons.Default.AccountCircle, null) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("History") },
                    selected = false,
                    onClick = { 
                        scope.launch { drawerState.close() }
                        navController.navigate("history") 
                    },
                    icon = { Icon(Icons.Default.History, null) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                NavigationDrawerItem(
                    label = { Text("Logout", color = Color.Red) },
                    selected = false,
                    onClick = { 
                        scope.launch { drawerState.close() }
                        sharedPreferences.edit().putBoolean("is_logged_in", false).apply()
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.Red) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 20.dp)
                )
            }
        }
    ) {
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

                TopSection(
                    notificationCount = notificationCount,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onNotificationsClick = { 
                        Toast.makeText(context, lastNotification, Toast.LENGTH_LONG).show()
                        sharedPreferences.edit().putInt("notification_count", 0).apply()
                        notificationCount = 0
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                when (weatherState) {
                    is WeatherUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF1B5E20))
                        }
                    }
                    is WeatherUiState.Success -> {
                        WeatherCardSection((weatherState as WeatherUiState.Success).data)
                    }
                    is WeatherUiState.Error -> {
                        Text("Weather unavailable", color = Color.Red, modifier = Modifier.padding(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val currentCrop = if (farmState is FarmUiState.Success) {
                    (farmState as FarmUiState.Success).data.crop
                } else "Ragi"

                Text("Your Active Crop", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CropCard("Ragi", R.drawable.ragi, currentCrop == "Ragi", modifier = Modifier.width(120.dp).clickable {
                        farmViewModel.updateCrop("Ragi") { navController.navigate("input") }
                    })
                    CropCard("Paddy", R.drawable.paddy, currentCrop == "Paddy", modifier = Modifier.width(120.dp).clickable {
                        farmViewModel.updateCrop("Paddy") { navController.navigate("input") }
                    })
                    CropCard("Sugarcane", R.drawable.sugarcane, currentCrop == "Sugarcane", modifier = Modifier.width(120.dp).clickable {
                        farmViewModel.updateCrop("Sugarcane") { navController.navigate("input") }
                    })
                    CropCard("Wheat", R.drawable.wheat, currentCrop == "Wheat", modifier = Modifier.width(120.dp).clickable {
                        farmViewModel.updateCrop("Wheat") { navController.navigate("input") }
                    })
                    CropCard("Cotton", R.drawable.cotton, currentCrop == "Cotton", modifier = Modifier.width(120.dp).clickable {
                        farmViewModel.updateCrop("Cotton") { navController.navigate("input") }
                    })
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureCard("Soil Health", R.drawable.soil_health, Modifier.weight(1f)) {
                        tipsTitle = "Soil Health Tips"
                        tipsList = listOf(
                            "Test your soil pH every season for optimal nutrient intake.",
                            "Add organic compost to improve soil structure and fertility.",
                            "Rotate crops to prevent soil-borne diseases and nutrient depletion.",
                            "Avoid excessive tilling to preserve beneficial soil organisms.",
                            "Monitor moisture levels to prevent waterlogging and root rot."
                        )
                        showTipsDialog = true
                    }
                    FeatureCard("Weather", R.drawable.weather, Modifier.weight(1f)) {
                        tipsTitle = "Weather Adaptation Tips"
                        tipsList = listOf(
                            "Check the local forecast daily before planning irrigation.",
                            "Prepare drainage systems before heavy rainfall to avoid flooding.",
                            "Use mulching to protect crops from extreme heat and evaporation.",
                            "Avoid spraying pesticides during windy conditions to prevent drift.",
                            "Use shade nets during high UV periods for sensitive young plants."
                        )
                        showTipsDialog = true
                    }
                    FeatureCard("Krishi Calendar", R.drawable.calendar, Modifier.weight(1f)) {
                        navController.navigate("calendar")
                    }
                    FeatureCard("Market Prices", R.drawable.market, Modifier.weight(1f)) {
                        tipsTitle = "Market Strategy Tips"
                        tipsList = listOf(
                            "Track daily price trends in nearby Mandis to time your sale.",
                            "Grade and sort your produce to fetch premium market prices.",
                            "Explore direct-to-consumer options like farmer markets.",
                            "Store non-perishables during price drops for later sales.",
                            "Join local farmer cooperatives for better collective bargaining."
                        )
                        showTipsDialog = true
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                FarmingTipsSection(tip = farmerTips[currentTipIndex]) {
                    currentTipIndex = (currentTipIndex + 1) % farmerTips.size
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showTipsDialog) {
        AlertDialog(
            onDismissRequest = { showTipsDialog = false },
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Eco, contentDescription = null, tint = Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tipsTitle, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    tipsList.forEachIndexed { index, tip ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                            modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${index + 1}.",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32),
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tip, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTipsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                ) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun TopSection(notificationCount: Int, onMenuClick: () -> Unit, onNotificationsClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Icon(
            Icons.Default.Menu,
            contentDescription = "Menu",
            modifier = Modifier.align(Alignment.TopEnd).size(28.dp).clickable { onMenuClick() }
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
            Text("Raitha Bharosa", color = Color(0xFF1B5E20), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Smart Farming, Better Tomorrow", color = Color.Gray, fontSize = 12.sp)
        }

        Box(modifier = Modifier.align(Alignment.TopStart).clickable { onNotificationsClick() }) {
            Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", modifier = Modifier.size(28.dp))
            if (notificationCount > 0) {
                Surface(
                    color = Color.Red,
                    shape = CircleShape,
                    modifier = Modifier.size(16.dp).align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp)
                ) {
                    Text(
                        text = notificationCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherCardSection(data: WeatherData) {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour in 0..11 -> "Good Morning"
        hour in 12..16 -> "Good Afternoon"
        hour in 17..20 -> "Good Evening"
        else -> "Good Night"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("$greeting, Farmer! 🌾", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bengaluru, Karnataka", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = data.temperature, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Text(text = data.condition, color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)
                }
                Image(painter = painterResource(id = R.drawable.weather), contentDescription = null, modifier = Modifier.size(100.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("Humidity", data.humidity)
                VerticalMetricDivider()
                WeatherMetric("Wind", data.windSpeed)
                VerticalMetricDivider()
                WeatherMetric("Rain Chance", "10%")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).background(Color.Red, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Live updates active", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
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
    Box(modifier = Modifier.height(30.dp).width(1.dp).background(Color.White.copy(alpha = 0.3f)))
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
            Image(painter = painterResource(id = iconRes), contentDescription = title, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 10.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, lineHeight = 12.sp, color = Color.Black)
        }
    }
}

@Composable
fun FarmingTipsSection(tip: String, onNextTip: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.framer), contentDescription = null, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Farming Tips", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 16.sp)
                AnimatedContent(targetState = tip, label = "TipAnimation") { currentTip ->
                    Text(currentTip, fontSize = 12.sp, color = Color.DarkGray, lineHeight = 16.sp)
                }
            }
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(36.dp).clickable { onNextTip() }) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.DarkGray)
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
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem("Home", Icons.Default.Home, true) { }
            BottomNavItem("Input", Icons.Default.Eco, false) { navController.navigate("input") }
            BottomNavItem("Calendar", Icons.Default.CalendarToday, false) { navController.navigate("calendar") }
        }
    }
}

@Composable
fun BottomNavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, contentDescription = label, tint = if (selected) Color(0xFF2E7D32) else Color.Gray, modifier = Modifier.size(26.dp))
        Text(label, color = if (selected) Color(0xFF2E7D32) else Color.Gray, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
