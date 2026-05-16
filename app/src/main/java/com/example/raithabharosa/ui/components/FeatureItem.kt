package com.example.raithabharosa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun FeatureSection(navController: NavController) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            FeatureItem(
                title = "Soil Health",
                icon = Icons.Default.Spa
            )

            FeatureItem(
                title = "Weather",
                icon = Icons.Default.Cloud
            )

            FeatureItem(
                title = "Krishi Calendar",
                icon = Icons.Default.DateRange
            ) {
                navController.navigate("calendar")
            }

            FeatureItem(
                title = "Market",
                icon = Icons.Default.TrendingUp
            )
        }
    }
}

@Composable
fun FeatureItem(
    title: String,
    icon: ImageVector = Icons.Default.Info,
    onClick: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
            .background(
                color = Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF2E7D32)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall
        )
    }
}