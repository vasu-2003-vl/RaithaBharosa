package com.example.raithabharosa.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.raithabharosa.data.model.FarmData
import com.example.raithabharosa.data.model.HistoryItem
import com.example.raithabharosa.ui.components.SoilItem
import com.example.raithabharosa.ui.viewmodel.CalendarUiState
import com.example.raithabharosa.ui.viewmodel.CalendarViewModel
import com.example.raithabharosa.ui.viewmodel.FarmUiState
import com.example.raithabharosa.ui.viewmodel.FarmViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@SuppressLint("NonObservableLocale")
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    navController: NavController, 
    calendarViewModel: CalendarViewModel = viewModel(),
    farmViewModel: FarmViewModel = viewModel()
) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    val calendarState by calendarViewModel.calendarState
    val farmState by farmViewModel.farmState

    val activeCrop = if (farmState is FarmUiState.Success) (farmState as FarmUiState.Success).data.crop else "Ragi"
    val cropIcon = when(activeCrop) {
        "Paddy" -> R.drawable.paddy
        "Sugarcane" -> R.drawable.sugarcane
        "Wheat" -> R.drawable.ragi // Fallback: wheat image missing
        else -> R.drawable.ragi
    }

    val tips = listOf(
        "Check soil moisture before starting irrigation.",
        "Morning is the best time for pesticide application.",
        "Ensure proper drainage in paddy fields during heavy rain.",
        "Apply fertilizers near the root zone for better absorption."
    )
    var currentTipIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedDate, activeCrop) {
        calendarViewModel.fetchTasksForDate(selectedDate, activeCrop)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Krishi Calendar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1B5E20))
            )
        },
        bottomBar = { CalendarBottomNav(navController) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 🌾 STATUS INFO ROW
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoCard(title = "Active Crop", value = activeCrop, imageRes = cropIcon)
                if (farmState is FarmUiState.Success) {
                    val data = (farmState as FarmUiState.Success).data
                    InfoCard(title = "Live Moisture", value = data.moistureLevel, icon = Icons.Default.WaterDrop)
                }
                InfoCard(title = "Season", value = "Kharif 2024", icon = Icons.Default.Cloud)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 📅 INTERACTIVE CALENDAR
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    CalendarHeaderSection(
                        currentMonth = currentMonth,
                        onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
                        onNextMonth = { currentMonth = currentMonth.plusMonths(1) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    CalendarGridSection(
                        currentMonth = currentMonth,
                        selectedDate = selectedDate,
                        onDateSelected = { selectedDate = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🌱 SOIL HEALTH DASHBOARD - IMPROVED UI
            if (farmState is FarmUiState.Success) {
                SoilHealthDashboardImproved((farmState as FarmUiState.Success).data, activeCrop)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 📋 SCHEDULE SECTION
            Text(
                text = "Tasks for ${selectedDate.dayOfMonth} ${
                    selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                }",
                modifier = Modifier.padding(horizontal = 18.dp),
                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    when (calendarState) {
                        is CalendarUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF1B5E20))
                            }
                        }
                        is CalendarUiState.Success -> {
                            val tasks = (calendarState as CalendarUiState.Success).tasks
                            if (tasks.isEmpty()) {
                                Text("No tasks scheduled", modifier = Modifier.padding(16.dp), color = Color.Gray)
                            } else {
                                tasks.forEachIndexed { index, task ->
                                    ScheduleRow(
                                        title = task.title,
                                        desc = task.description,
                                        time = task.time,
                                        icon = when (task.type) {
                                            "Irrigation" -> Icons.Default.WaterDrop
                                            "Fertilizing" -> Icons.Default.Spa
                                            "Pest" -> Icons.Default.Shield
                                            "Sowing" -> Icons.Default.Eco
                                            else -> Icons.Default.Agriculture
                                        },
                                        iconColor = when (task.type) {
                                            "Irrigation" -> Color(0xFF2196F3)
                                            "Fertilizing" -> Color(0xFF43A047)
                                            "Pest" -> Color(0xFF9C27B0)
                                            "Sowing" -> Color(0xFF43A047)
                                            else -> Color(0xFF795548)
                                        },
                                        iconBg = when (task.type) {
                                            "Irrigation" -> Color(0xFFE3F2FD)
                                            "Fertilizing" -> Color(0xFFE8F5E9)
                                            "Pest" -> Color(0xFFF3E5F5)
                                            "Sowing" -> Color(0xFFE8F5E9)
                                            else -> Color(0xFFEFEBE9)
                                        },
                                        onClick = {
                                            Toast.makeText(context, "Task logged!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    if (index < tasks.size - 1) HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                                }
                            }
                        }
                        is CalendarUiState.Error -> {
                            Text("Error loading tasks", modifier = Modifier.padding(16.dp), color = Color.Red)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 💡 TIP CARD
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFF43A047), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Farming Tip", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        AnimatedContent(targetState = tips[currentTipIndex], label = "TipAnim") { tip ->
                            Text(text = tip, fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                    IconButton(onClick = { currentTipIndex = (currentTipIndex + 1) % tips.size }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun SoilHealthDashboardImproved(data: FarmData, crop: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Soil Health Dashboard",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color(0xFF1B5E20),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 🌡️ MOISTURE & pH MAIN CARDS
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardVitalCard(
                title = "Soil Moisture",
                value = data.moistureLevel,
                status = if (data.moistureLevel.replace("%","").toInt() < 40) "Low" else "Optimal",
                icon = Icons.Default.WaterDrop,
                color = Color(0xFF2196F3),
                modifier = Modifier.weight(1f)
            )
            DashboardVitalCard(
                title = "Soil pH",
                value = data.phLevel.toString(),
                status = if (data.phLevel in 6.0..7.5) "Healthy" else "Caution",
                icon = Icons.Default.Science,
                color = if (data.phLevel in 6.0..7.5) Color(0xFF43A047) else Color(0xFFE53935),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🧪 NUTRIENT LEVELS (NPK)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nutrient Summary (NPK)", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    NutrientBarItem("Nitrogen", data.nitrogen, Color(0xFF1E88E5))
                    NutrientBarItem("Phosphorus", data.phosphorus, Color(0xFFE53935))
                    NutrientBarItem("Potassium", data.potassium, Color(0xFFFB8C00))
                }
            }
        }
    }
}

@Composable
fun DashboardVitalCard(title: String, value: String, status: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(modifier = Modifier.size(40.dp).background(color.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.Black)
            Surface(color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                Text(text = status, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NutrientBarItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.width(60.dp).height(80.dp), contentAlignment = Alignment.BottomCenter) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5), RoundedCornerShape(30.dp)))
            val heightFactor = when(value) { "High" -> 1f; "Medium" -> 0.6f; "Low" -> 0.3f; else -> 0.1f }
            Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(heightFactor).background(color, RoundedCornerShape(30.dp)))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label.first().toString(), fontWeight = FontWeight.Bold, color = Color.Black)
        Text(value, fontSize = 10.sp, color = Color.Gray)
    }
}

@SuppressLint("NonObservableLocale")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarHeaderSection(currentMonth: YearMonth, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit) {
    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPreviousMonth) { Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFF1B5E20)) }
        Text(text = "$monthName ${currentMonth.year}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        IconButton(onClick = onNextMonth) { Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF1B5E20)) }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarGridSection(currentMonth: YearMonth, selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val firstDay = currentMonth.atDay(1)
    val daysInMonth = currentMonth.lengthOfMonth()
    val startDay = firstDay.dayOfWeek.value % 7

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Text(text = day, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = if (day == "Sun") Color.Red else Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        var dayCounter = 1
        for (week in 0 until 6) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (day in 0 until 7) {
                    val cellIndex = week * 7 + day
                    if (cellIndex >= startDay && dayCounter <= daysInMonth) {
                        val date = currentMonth.atDay(dayCounter)
                        val isSelected = date == selectedDate
                        Box(modifier = Modifier.weight(1f).clickable { onDateSelected(date) }, contentAlignment = Alignment.Center) {
                            Surface(modifier = Modifier.size(34.dp), shape = CircleShape, color = if (isSelected) Color(0xFF1B5E20) else Color.Transparent) {
                                Box(contentAlignment = Alignment.Center) { Text(text = dayCounter.toString(), color = if (isSelected) Color.White else Color.Black) }
                            }
                        }
                        dayCounter++
                    } else { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun CalendarLegendRow() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        LegendItem("Sowing", Color(0xFF43A047))
        LegendItem("Fertilizing", Color(0xFFFFA000))
        LegendItem("Irrigation", Color(0xFF2196F3))
        LegendItem("Pest", Color(0xFF9C27B0))
    }
}

@Composable
fun LegendItem(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(5.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 9.sp, color = Color.Gray)
    }
}

@Composable
fun ScheduleRow(title: String, desc: String, time: String?, icon: ImageVector, iconColor: Color, iconBg: Color, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(50.dp).background(iconBg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(text = desc, color = Color.Gray, fontSize = 12.sp)
        }
        if (time != null) {
            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                Text(text = time, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InfoCard(title: String, value: String, icon: ImageVector? = null, imageRes: Int? = null) {
    Card(modifier = Modifier.width(140.dp).height(85.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.fillMaxSize().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (imageRes != null) { Image(painter = painterResource(id = imageRes), contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop) }
            else if (icon != null) { Box(modifier = Modifier.size(40.dp).background(Color(0xFFE8F5E9), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color(0xFF43A047)) } }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = title, color = Color.Gray, fontSize = 10.sp)
                Text(text = value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1B5E20))
            }
        }
    }
}

@Composable
fun CalendarBottomNav(navController: NavController) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(selected = false, onClick = { navController.navigate("home") }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
        NavigationBarItem(selected = false, onClick = { navController.navigate("input") }, icon = { Icon(Icons.Default.Eco, null) }, label = { Text("Input") })
        NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.CalendarToday, null) }, label = { Text("Calendar") })
    }
}
