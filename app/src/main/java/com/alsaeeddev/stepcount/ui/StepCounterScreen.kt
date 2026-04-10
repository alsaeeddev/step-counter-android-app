package com.alsaeeddev.stepcount.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun StepCounterScreen(viewModel: StepViewModel, modifier: Modifier = Modifier) {
    val steps by viewModel.steps.collectAsState()
    val goal by viewModel.goal.collectAsState()

    val progress = if (goal > 0) steps.toFloat() / goal else 0f
    
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E1A)) // Deep space background
    ) {
        // Futuristic Mesh Background
        FuturisticBackground(angle)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AESTHETIC",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Cyan.copy(alpha = 0.8f),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Fitness",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
                
                IconButton(
                    onClick = { /* History */ },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Central Premium Progress Ring
            PremiumProgressRing(
                steps = steps,
                goal = goal,
                progress = progress,
                modifier = Modifier.size(320.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Glassmorphic Stats Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassStatCard(
                    label = "Distance",
                    value = String.format(Locale.getDefault(), "%.2f", viewModel.getDistance(steps)),
                    unit = "km",
                    icon = Icons.Default.LocationOn,
                    gradient = listOf(Color(0xFF00F2FE), Color(0xFF4FACFE)),
                    modifier = Modifier.weight(1f)
                )
                GlassStatCard(
                    label = "Calories",
                    value = String.format(Locale.getDefault(), "%.0f", viewModel.getCalories(steps)),
                    unit = "kcal",
                    icon = Icons.Default.LocalFireDepartment,
                    gradient = listOf(Color(0xFFFEB692), Color(0xFFEA5455)),
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Reset Button
            Box(
                modifier = Modifier
                    .padding(bottom = 40.dp)
                    .height(60.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFFA855F7)))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .clickable { viewModel.resetSteps() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "RESET DAILY SESSION",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FuturisticBackground(angle: Float) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Floating Neon Orb 1
        Box(
            modifier = Modifier
                .offset(x = (-50).dp, y = 100.dp)
                .size(300.dp)
                .rotate(angle)
                .blur(100.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF6366F1).copy(alpha = 0.15f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        // Floating Neon Orb 2
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = (-100).dp)
                .size(400.dp)
                .rotate(-angle)
                .blur(120.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFEC4899).copy(alpha = 0.12f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
    }
}

@Composable
fun PremiumProgressRing(
    steps: Int,
    goal: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1500, easing = FastOutSlowInEasing),
        label = "progress"
    )

    val stepPulse by animateFloatAsState(
        targetValue = if (steps > 0) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pulse"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.scale(stepPulse)) {
        // Outer Glow Effect using a Canvas draw Behind
        Box(
            modifier = Modifier
                .fillMaxSize(0.85f)
                .drawBehind {
                    drawCircle(
                        color = Color.Cyan.copy(alpha = 0.15f),
                        radius = size.minDimension / 2 + 20.dp.toPx(),
                        center = center
                    )
                }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val innerStrokeWidth = 4.dp.toPx()
            val center = Offset(size.width / 2, size.height / 2)
            val radius = (size.minDimension - strokeWidth) / 2

            // 1. Background Track
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            // 2. Neon Inner Guide
            drawCircle(
                color = Color.Cyan.copy(alpha = 0.1f),
                radius = radius - strokeWidth,
                style = Stroke(width = innerStrokeWidth)
            )

            // 3. Main Progress Arc
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to Color(0xFF00F2FE),
                    0.5f to Color(0xFF4FACFE),
                    1.0f to Color(0xFF00F2FE),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Central Content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.DirectionsWalk,
                contentDescription = null,
                tint = Color.Cyan.copy(alpha = 0.6f),
                modifier = Modifier.size(32.dp)
            )
            
            // Animated Step Count Text
            AnimatedContent(
                targetState = steps,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    } else {
                        (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                    }.using(SizeTransform(clip = false))
                },
                label = "stepsAnim"
            ) { targetSteps ->
                Text(
                    text = String.format(Locale.getDefault(), "%,d", targetSteps),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-2).sp,
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(Color.Cyan.copy(alpha = 0.5f), blurRadius = 30f)
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "GOAL: ",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.4f),
                    letterSpacing = 1.sp
                )
                Text(
                    text = goal.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Cyan
                )
            }
        }
    }
}

@Composable
fun GlassStatCard(
    label: String,
    value: String,
    unit: String,
    icon: ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradient))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.4f),
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
