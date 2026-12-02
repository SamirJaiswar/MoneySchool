package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    hasSavedGame: Boolean,
    onContinueGame: () -> Unit,
    onNewGame: () -> Unit,
    onOpenAcademy: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070D1B),
                        Color(0xFF0F1A34),
                        Color(0xFF0B1325)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon Graphic
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(2.dp, GoldLight, RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.moneyschool_icon_1796222166940),
                    contentDescription = "MoneySchool Icon",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "MONEYSCHOOL",
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                color = GoldLight,
                letterSpacing = 3.sp
            )

            Text(
                text = "Build Your Life. Master Your Money.",
                fontSize = 14.sp,
                color = EmeraldLight,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Main Menu Buttons
            if (hasSavedGame) {
                Button(
                    onClick = onContinueGame,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue Simulation", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.Black)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = onNewGame,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasSavedGame) NavyCard else EmeraldPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = if (hasSavedGame) TextLight else Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (hasSavedGame) "New Game" else "Start Financial Journey",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (hasSavedGame) TextLight else Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenAcademy,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(NavyBorder)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = SkyAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Financial Academy", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenTutorial,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(GoldLight.copy(alpha = 0.8f))
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text("How to Play & Tutorial", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = GoldLight)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenChallenges,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(NavyBorder)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmeraldLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Missions & Health Score", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(30.dp))
            Text(
                "v1.0 • Educational Financial Simulation Game",
                fontSize = 11.sp,
                color = TextMuted
            )
        }
    }
}
