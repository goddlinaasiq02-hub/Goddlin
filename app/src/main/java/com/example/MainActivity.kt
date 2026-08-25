package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.BotScreen
import com.example.ui.screens.IntelligenceScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.theme.BotViolet
import com.example.ui.theme.BotVioletGlow
import com.example.ui.theme.BullGreen
import com.example.ui.theme.BullGreenGlow
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TradingViewModel

import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanText
import com.example.ui.theme.DeepPurple

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: TradingViewModel = viewModel()) {
    var selectedScreenIndex by rememberSaveable { mutableIntStateOf(0) }

    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val activeSignals by viewModel.activeSignals.collectAsStateWithLifecycle()
    val botStrategies by viewModel.botStrategies.collectAsStateWithLifecycle()
    val isBotRunning by viewModel.isBotRunning.collectAsStateWithLifecycle()
    val openPositions by viewModel.openPositions.collectAsStateWithLifecycle()
    val closedPositions by viewModel.closedPositions.collectAsStateWithLifecycle()
    val botLogs by viewModel.botLogs.collectAsStateWithLifecycle()
    val priceAlerts by viewModel.priceAlerts.collectAsStateWithLifecycle()
    val portfolioSummary by viewModel.portfolioSummary.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = CyanGlow
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.SmartToy,
                                    contentDescription = "Nexus AI",
                                    tint = CyanText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Nexus AI",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    letterSpacing = (-0.3).sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(modifier = Modifier.size(7.dp).background(BullGreenGlow, CircleShape))
                                Text(
                                    text = if (isBotRunning) "ACTIVE MONITORING" else "STANDBY READY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BullGreen,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }
                    }
                },
                actions = {
                    Surface(
                        modifier = Modifier.padding(end = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = DarkSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Wallet,
                                contentDescription = null,
                                tint = DeepPurple,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$${String.format("%,.0f", portfolioSummary.totalEquity)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, DarkBorder)
            ) {
                NavigationBarItem(
                    selected = selectedScreenIndex == 0,
                    onClick = { selectedScreenIndex = 0 },
                    icon = { Icon(Icons.Default.ShowChart, contentDescription = "Markets") },
                    label = { Text("Markets", fontSize = 11.sp, fontWeight = if (selectedScreenIndex == 0) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BotViolet,
                        selectedTextColor = BotViolet,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BotVioletGlow
                    ),
                    modifier = Modifier.testTag("nav_markets")
                )

                NavigationBarItem(
                    selected = selectedScreenIndex == 1,
                    onClick = { selectedScreenIndex = 1 },
                    icon = { Icon(Icons.Default.SmartToy, contentDescription = "AI Bot") },
                    label = { Text("AI Bot", fontSize = 11.sp, fontWeight = if (selectedScreenIndex == 1) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BotViolet,
                        selectedTextColor = BotViolet,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BotVioletGlow
                    ),
                    modifier = Modifier.testTag("nav_ai_bot")
                )

                NavigationBarItem(
                    selected = selectedScreenIndex == 2,
                    onClick = { selectedScreenIndex = 2 },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "Intelligence") },
                    label = { Text("Intelligence", fontSize = 11.sp, fontWeight = if (selectedScreenIndex == 2) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BotViolet,
                        selectedTextColor = BotViolet,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BotVioletGlow
                    ),
                    modifier = Modifier.testTag("nav_intelligence")
                )

                NavigationBarItem(
                    selected = selectedScreenIndex == 3,
                    onClick = { selectedScreenIndex = 3 },
                    icon = { Icon(Icons.Default.Wallet, contentDescription = "Portfolio") },
                    label = { Text("Portfolio", fontSize = 11.sp, fontWeight = if (selectedScreenIndex == 3) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BotViolet,
                        selectedTextColor = BotViolet,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BotVioletGlow
                    ),
                    modifier = Modifier.testTag("nav_portfolio")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedScreenIndex) {
                0 -> MarketScreen(
                    viewModel = viewModel,
                    assets = assets,
                    isBotRunning = isBotRunning
                )
                1 -> BotScreen(
                    viewModel = viewModel,
                    isBotRunning = isBotRunning,
                    strategies = botStrategies,
                    logs = botLogs,
                    portfolioSummary = portfolioSummary
                )
                2 -> IntelligenceScreen(
                    viewModel = viewModel,
                    signals = activeSignals,
                    chatMessages = chatMessages,
                    isChatLoading = isChatLoading,
                    priceAlerts = priceAlerts,
                    assets = assets
                )
                3 -> PortfolioScreen(
                    viewModel = viewModel,
                    portfolioSummary = portfolioSummary,
                    openPositions = openPositions,
                    closedPositions = closedPositions,
                    assets = assets
                )
            }
        }
    }
}
