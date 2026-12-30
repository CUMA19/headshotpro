package com.headshotpro.gaming

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.headshotpro.gaming.domain.*
import com.headshotpro.gaming.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val detectedDevice = "${Build.MANUFACTURER} ${Build.MODEL}"
        setContent {
            HeadshotProTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ObsidianBlack) {
                    HeadshotProQuickShell(detectedDevice = detectedDevice)
                }
            }
        }
    }
}

@Composable
fun HeadshotProQuickShell(detectedDevice: String) {
    val result = remember {
        SensitivityCalculator.compute(
            refreshRateHz = 120,
            screenSizeInches = 6.67,
            playstyle = Playstyle.ONE_TAP,
            hudFingers = 3,
            rangePref = RangePref.CLOSE,
            aimIssue = AimIssue.NONE
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = stringResource(R.string.app_tagline),
            color = VipGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = SmokedCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.detected_device), color = TextMuted, fontSize = 12.sp)
                Text(detectedDevice, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("General: ${result.general}  •  Red Dot: ${result.redDot}", color = CrimsonGlow)
                Text("2X: ${result.scope2x}  •  4X: ${result.scope4x}  •  Sniper: ${result.sniperScope}", color = TextPrimary)
            }
        }
    }
}
