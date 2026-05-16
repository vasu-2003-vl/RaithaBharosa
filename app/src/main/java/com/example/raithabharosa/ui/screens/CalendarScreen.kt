package com.example.raithabharosa.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.raithabharosa.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@SuppressLint("NonObservableLocale")
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavController) {

    var currentMonth by remember {
        mutableStateOf(YearMonth.now())
    }

    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Krishi Calendar",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },

                actions = {

                    Box(
                        modifier = Modifier.padding(end = 8.dp)
                    ) {

                        IconButton(onClick = {}) {

                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.TopEnd),

                            color = Color.Red,
                            shape = CircleShape
                        ) {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = "3",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1B5E20)
                )
            )
        },

        bottomBar = {
            CalendarBottomNav(navController)
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(10.dp))

            // TOP INFO CARDS

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),

                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                InfoCard(
                    title = "Selected Crop",
                    value = "Ragi",
                    imageRes = R.drawable.ragi
                )

                InfoCard(
                    title = "Season",
                    value = "Kharif 2024",
                    icon = Icons.Default.CalendarToday
                )

                InfoCard(
                    title = "Location",
                    value = "Bengaluru",
                    icon = Icons.Default.LocationOn
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CALENDAR CARD

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    CalendarHeaderSection(

                        currentMonth = currentMonth,

                        onPreviousMonth = {
                            currentMonth = currentMonth.minusMonths(1)
                        },

                        onNextMonth = {
                            currentMonth = currentMonth.plusMonths(1)
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    CalendarGridSection(

                        currentMonth = currentMonth,

                        selectedDate = selectedDate,

                        onDateSelected = {
                            selectedDate = it
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    CalendarLegendRow()
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Schedule for ${selectedDate.dayOfMonth} ${
                    currentMonth.month.getDisplayName(
                        TextStyle.SHORT,
                        Locale.getDefault()
                    )
                } ${currentMonth.year}",

                modifier = Modifier.padding(horizontal = 16.dp),

                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // SCHEDULE CARD

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {

                    ScheduleRow(
                        title = "Fertilizer Application",
                        desc = "Apply FYM or compost manure",
                        time = "08:00 AM",
                        icon = Icons.Default.Spa,
                        iconColor = Color(0xFF43A047),
                        iconBg = Color(0xFFE8F5E9),
                        timeBg = Color(0xFFE8F5E9),
                        timeColor = Color(0xFF2E7D32)
                    )

                    HorizontalDivider()

                    ScheduleRow(
                        title = "Irrigation",
                        desc = "Light irrigation recommended",
                        time = "10:00 AM",
                        icon = Icons.Default.WaterDrop,
                        iconColor = Color(0xFF2196F3),
                        iconBg = Color(0xFFE3F2FD),
                        timeBg = Color(0xFFE3F2FD),
                        timeColor = Color(0xFF1565C0)
                    )

                    HorizontalDivider()

                    ScheduleRow(
                        title = "Pest Control",
                        desc = "Apply neem oil spray",
                        time = "04:00 PM",
                        icon = Icons.Default.Shield,
                        iconColor = Color(0xFF9C27B0),
                        iconBg = Color(0xFFF3E5F5),
                        timeBg = Color(0xFFF3E5F5),
                        timeColor = Color(0xFF7B1FA2)
                    )

                    HorizontalDivider()

                    ScheduleRow(
                        title = "Weeding",
                        desc = "Remove unwanted weeds",
                        time = "05:30 PM",
                        icon = Icons.Default.Grass,
                        iconColor = Color(0xFFFF9800),
                        iconBg = Color(0xFFFFF3E0),
                        timeBg = Color(0xFFFFF3E0),
                        timeColor = Color(0xFFF57C00)
                    )

                    HorizontalDivider()

                    ScheduleRow(
                        title = "Harvest Preparation",
                        desc = "Prepare harvesting tools",
                        time = "06:30 PM",
                        icon = Icons.Default.Agriculture,
                        iconColor = Color(0xFF795548),
                        iconBg = Color(0xFFEFEBE9),
                        timeBg = Color(0xFFEFEBE9),
                        timeColor = Color(0xFF5D4037)
                    )

                    HorizontalDivider()

                    ScheduleRow(
                        title = "General Advice",
                        desc = "Maintain field hygiene",
                        time = null,
                        icon = Icons.Default.Assignment,
                        iconColor = Color(0xFF43A047),
                        iconBg = Color(0xFFE8F5E9),
                        timeBg = Color.Transparent,
                        timeColor = Color.Transparent
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TIP CARD

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFF43A047),
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Tip of the Day",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Timely irrigation improves crop growth.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }

                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@SuppressLint("NonObservableLocale")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarHeaderSection(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {

    val monthName = currentMonth.month.getDisplayName(
        TextStyle.FULL,
        Locale.getDefault()
    )

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement = Arrangement.SpaceBetween,

        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(
            onClick = onPreviousMonth
        ) {

            Icon(
                Icons.Default.ChevronLeft,
                contentDescription = null,
                tint = Color(0xFF1B5E20)
            )
        }

        Text(
            text = "$monthName ${currentMonth.year}",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        IconButton(
            onClick = onNextMonth
        ) {

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF1B5E20)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarGridSection(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {

    val days = listOf(
        "Sun", "Mon", "Tue",
        "Wed", "Thu", "Fri", "Sat"
    )

    val firstDay = currentMonth.atDay(1)

    val daysInMonth = currentMonth.lengthOfMonth()

    val startDay = firstDay.dayOfWeek.value % 7

    Column {

        Row(modifier = Modifier.fillMaxWidth()) {

            days.forEach { day ->

                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = if (day == "Sun") Color.Red else Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        var dayCounter = 1

        for (week in 0 until 6) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {

                for (day in 0 until 7) {

                    val cellIndex = week * 7 + day

                    if (cellIndex >= startDay &&
                        dayCounter <= daysInMonth
                    ) {

                        val date = currentMonth.atDay(dayCounter)

                        val isSelected = date == selectedDate

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onDateSelected(date)
                                },

                            contentAlignment = Alignment.Center
                        ) {

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Surface(
                                    modifier = Modifier.size(34.dp),

                                    shape = CircleShape,

                                    color = if (isSelected)
                                        Color(0xFF1B5E20)
                                    else
                                        Color.Transparent
                                ) {

                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Text(
                                            text = dayCounter.toString(),

                                            color = if (isSelected)
                                                Color.White
                                            else
                                                Color.Black
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {

                                    if (dayCounter % 5 == 0)
                                        DotItem(Color(0xFFFFA000))

                                    if (dayCounter % 3 == 0)
                                        DotItem(Color(0xFF2196F3))

                                    if (dayCounter % 7 == 0)
                                        DotItem(Color(0xFF9C27B0))
                                }
                            }
                        }

                        dayCounter++

                    } else {

                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DotItem(color: Color) {

    Box(
        modifier = Modifier
            .size(5.dp)
            .background(color, CircleShape)
    )
}

@Composable
fun CalendarLegendRow() {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        LegendItem("Sowing", Color(0xFF43A047))
        LegendItem("Fertilizing", Color(0xFFFFA000))
        LegendItem("Irrigation", Color(0xFF2196F3))
        LegendItem("Pest", Color(0xFF9C27B0))
    }
}

@Composable
fun LegendItem(text: String, color: Color) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        DotItem(color)

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = text,
            fontSize = 9.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun ScheduleRow(
    title: String,
    desc: String,
    time: String?,
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    timeBg: Color,
    timeColor: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(50.dp)
                .background(iconBg, CircleShape),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = desc,
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        if (time != null) {

            Surface(
                color = timeBg,
                shape = RoundedCornerShape(8.dp)
            ) {

                Text(
                    text = time,

                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    ),

                    color = timeColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))
        }

        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    icon: ImageVector? = null,
    imageRes: Int? = null
) {

    Card(
        modifier = Modifier
            .width(170.dp)
            .height(85.dp),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            if (imageRes != null) {

                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,

                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),

                    contentScale = ContentScale.Crop
                )

            } else if (icon != null) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Color(0xFFE8F5E9),
                            CircleShape
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Color(0xFF43A047)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {

                Text(
                    text = title,
                    color = Color.Gray,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF1B5E20)
                )
            }
        }
    }
}

@Composable
fun CalendarBottomNav(navController: NavController) {

    NavigationBar(
        containerColor = Color.White
    ) {

        NavigationBarItem(
            selected = false,

            onClick = {
                navController.navigate("home")
            },

            icon = {
                Icon(Icons.Default.Home, contentDescription = null)
            },

            label = {
                Text("Home")
            }
        )

        NavigationBarItem(
            selected = false,

            onClick = {
                navController.navigate("input")
            },

            icon = {
                Icon(Icons.Default.Eco, contentDescription = null)
            },

            label = {
                Text("Input")
            }
        )

        NavigationBarItem(
            selected = true,

            onClick = {},

            icon = {
                Icon(Icons.Default.CalendarToday, contentDescription = null)
            },

            label = {
                Text("Calendar")
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF2E7D32),
                selectedTextColor = Color(0xFF2E7D32),
                indicatorColor = Color.Transparent
            )
        )
    }
}
