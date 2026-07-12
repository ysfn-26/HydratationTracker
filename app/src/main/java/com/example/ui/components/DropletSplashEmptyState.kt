package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TextGray

@Composable
fun DropletSplashEmptyState(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val width = size.width
            val height = size.height

            // Draw a droplet splashing a surface:
            // 1. Surface ripples: concentric ellipses at the bottom
            drawOval(
                color = secondaryColor.copy(alpha = 0.3f),
                topLeft = androidx.compose.ui.geometry.Offset(width * 0.1f, height * 0.75f),
                size = androidx.compose.ui.geometry.Size(width * 0.8f, height * 0.15f),
                style = Stroke(width = 2.dp.toPx())
            )
            drawOval(
                color = primaryColor.copy(alpha = 0.5f),
                topLeft = androidx.compose.ui.geometry.Offset(width * 0.25f, height * 0.78f),
                size = androidx.compose.ui.geometry.Size(width * 0.5f, height * 0.08f),
                style = Stroke(width = 1.5f.dp.toPx())
            )

            // 2. Splashing crown / droplets shooting up
            // Draw splash drops: small circles/ovals flying out
            drawCircle(
                color = primaryColor,
                radius = 3.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(width * 0.15f, height * 0.55f)
            )
            drawCircle(
                color = secondaryColor,
                radius = 4.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(width * 0.3f, height * 0.45f)
            )
            drawCircle(
                color = primaryColor,
                radius = 4.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(width * 0.7f, height * 0.42f)
            )
            drawCircle(
                color = secondaryColor,
                radius = 3.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(width * 0.85f, height * 0.58f)
            )

            // 3. Main falling droplet right about to hit the surface (or bouncing up)
            val dropPath = Path().apply {
                // Top point of droplet
                moveTo(width * 0.5f, height * 0.15f)
                // Left curve
                cubicTo(
                    width * 0.35f, height * 0.4f,
                    width * 0.32f, height * 0.65f,
                    width * 0.5f, height * 0.7f
                )
                // Right curve
                cubicTo(
                    width * 0.68f, height * 0.65f,
                    width * 0.65f, height * 0.4f,
                    width * 0.5f, height * 0.15f
                )
            }
            drawPath(
                path = dropPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, secondaryColor),
                    startY = height * 0.15f,
                    endY = height * 0.7f
                )
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Aucune gorgée enregistrée",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "Ajoutez de l'eau pour commencer à suivre votre hydratation",
            fontSize = 13.sp,
            color = TextGray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
