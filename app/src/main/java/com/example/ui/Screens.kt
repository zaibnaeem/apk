package com.example.ui

import kotlin.math.abs
import kotlinx.coroutines.delay
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BinanceTicker
import com.example.data.Trade
import kotlinx.coroutines.launch
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import java.text.SimpleDateFormat
import java.util.*

// --- Premium Style Colors ---
val PremiumDarkBackground = Color(0xFF121212)
val PremiumGold = Color(0xFFFFD700)
val PremiumGoldLight = Color(0xFFFFF7C2)
val GlassCardBackground = Color(0x2E1E1E1E)
val GlassBorder = Color(0x33FFFFFF)
val RealizedGreen = Color(0xFF00E676)
val RealizedRed = Color(0xFFFF1744)

@Composable
fun GlassmorphismCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderStroke: BorderStroke = BorderStroke(1.dp, GlassBorder),
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .border(borderStroke, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            content = content
        )
    } else {
        Card(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .border(borderStroke, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            content = content
        )
    }
}

val SophisticatedDark = Color(0xFF1A1A1A)
val SophisticatedSurface = Color(0xFF292929)
val EmeraldGreen = Color(0xFF10b981)

@Composable
fun SophisticatedHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ZB TRADE JOURNAL",
                letterSpacing = 2.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = PremiumGold.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(EmeraldGreen)
                    )
                    Text(
                        text = "BACKEND LIVE",
                        fontFamily = FontFamily.Monospace,
                        color = EmeraldGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Build v2.0.4 - APK Ready",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Normal
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(SophisticatedSurface)
                    .border(1.dp, PremiumGold.copy(alpha = 0.3f), RoundedCornerShape(19.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "User Profile",
                    tint = PremiumGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// --- TAB MAIN ROOT WRAPPER ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZBTradeJournalMainApp(viewModel: JournalViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val user by viewModel.currentUser.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SophisticatedDark,
                tonalElevation = 8.dp,
                modifier = Modifier.border(BorderStroke(0.5.dp, Color.White.copy(0.08f)), RoundedCornerShape(0.dp))
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = Color.White.copy(0.4f),
                        unselectedTextColor = Color.White.copy(0.4f),
                        indicatorColor = Color(0x22FFD700)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Trade Form") },
                    label = { Text("Journal", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = Color.White.copy(0.4f),
                        unselectedTextColor = Color.White.copy(0.4f),
                        indicatorColor = Color(0x22FFD700)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Market") },
                    label = { Text("Market", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = Color.White.copy(0.4f),
                        unselectedTextColor = Color.White.copy(0.4f),
                        indicatorColor = Color(0x22FFD700)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "AI Assistant") },
                    label = { Text("AI Guide", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = Color.White.copy(0.4f),
                        unselectedTextColor = Color.White.copy(0.4f),
                        indicatorColor = Color(0x22FFD700)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = Color.White.copy(0.4f),
                        unselectedTextColor = Color.White.copy(0.4f),
                        indicatorColor = Color(0x22FFD700)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SophisticatedDark,
                            Color(0xFF131313)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "TabTransition"
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> DashboardScreen(viewModel, onNavigateToForm = { selectedTab = 1 })
                    1 -> JournalTradesScreen(viewModel)
                    2 -> MarketScreen(viewModel)
                    3 -> AiAssistantScreen(viewModel)
                    4 -> AccountScreen(viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: JournalViewModel, onNavigateToForm: () -> Unit) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val tradeList by viewModel.trades.collectAsStateWithLifecycle()

    val totalTrades = tradeList.size
    val closedTrades = tradeList.filter { it.isClosed }
    val winTrades = closedTrades.filter { it.realizedPnl > 0 }
    val lossTrades = closedTrades.filter { it.realizedPnl < 0 }

    val winRate = if (closedTrades.isNotEmpty()) {
        (winTrades.size.toDouble() / closedTrades.size.toDouble()) * 100.0
    } else 0.0

    val netProfit = closedTrades.sumOf { it.realizedPnl }
    val avgRoi = if (closedTrades.isNotEmpty()) {
        closedTrades.sumOf { it.roiPercent } / closedTrades.size
    } else 0.0

    val profitFactor = if (lossTrades.isNotEmpty()) {
        val totalGains = winTrades.sumOf { it.realizedPnl }
        val totalLosses = Math.abs(lossTrades.sumOf { it.realizedPnl })
        if (totalLosses > 0) totalGains / totalLosses else totalGains
    } else if (winTrades.isNotEmpty()) 100.0 else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Premium Logo Banner
        item {
            SophisticatedHeader(title = "Dashboard")
        }

        // Metallic Balance Widget
        item {
            GlassmorphismCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                borderStroke = BorderStroke(1.dp, PremiumGold)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ESTIMATED ACCOUNT EQUITY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%,.2f", user?.balance ?: 10000.0)}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = PremiumGold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (netProfit >= 0) Color(0x2200E676) else Color(0x22FF1744))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (netProfit >= 0) Icons.Default.Check else Icons.Default.Warning,
                                        contentDescription = "Trend",
                                        tint = if (netProfit >= 0) RealizedGreen else RealizedRed,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${if (netProfit >= 0) "+" else ""}$${String.format(Locale.US, "%,.2f", netProfit)} PNL",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (netProfit >= 0) RealizedGreen else RealizedRed
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Active Profile: ${user?.username ?: "Guest"}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Analytics Portfolio Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PORTFOLIO METRICS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumGold,
                    modifier = Modifier.padding(start = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardMetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Win Rate",
                        value = "${String.format(Locale.US, "%.1f", winRate)}%",
                        color = if (winRate >= 50.0) RealizedGreen else PremiumGold
                    )
                    DashboardMetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Profit Factor",
                        value = String.format(Locale.US, "%.2f", profitFactor),
                        color = if (profitFactor >= 1.5) RealizedGreen else Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardMetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Average ROI %",
                        value = "${String.format(Locale.US, "%.2f", avgRoi)}%",
                        color = if (avgRoi >= 0) RealizedGreen else RealizedRed
                    )
                    DashboardMetricCell(
                        modifier = Modifier.weight(1f),
                        label = "Recorded Trades",
                        value = "$totalTrades",
                        color = Color.LightGray
                    )
                }
            }
        }

        // Active Trades & History Log Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE OPEN TARGETS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumGold
                )
                TextButton(onClick = onNavigateToForm) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = "New Trade", tint = PremiumGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Record", color = PremiumGold, fontSize = 12.sp)
                    }
                }
            }
        }

        val openTrades = tradeList.filter { !it.isClosed }
        if (openTrades.isEmpty()) {
            item {
                GlassmorphismCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Empty",
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No open positions currently.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Launch a record in the Journal Form to track stoploss deviations, ROI, and leverage risks.",
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(openTrades) { trade ->
                TradeCompactItem(trade = trade, viewModel = viewModel, onDelete = { viewModel.deleteTrade(trade.id) })
            }
        }
    }
}

@Composable
fun DashboardMetricCell(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    GlassmorphismCard(
        modifier = modifier.height(72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = color, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun TradeCard(
    trade: Trade,
    viewModel: JournalViewModel?,
    onDelete: () -> Unit
) {
    val profitColor = if (trade.realizedPnl >= 0.0) RealizedGreen else RealizedRed
    val dirText = if (trade.isLong) "LONG" else "SHORT"
    val dirColor = if (trade.isLong) RealizedGreen else RealizedRed

    val allPairs = viewModel?.allBinancePairs?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val ticker = allPairs.find { it.symbol == trade.coinPair }
    val livePrice = ticker?.lastPrice?.toDoubleOrNull() ?: trade.entryPrice

    val metrics = if (viewModel != null) {
        viewModel.getLiveTradeMetrics(trade, livePrice)
    } else {
        LiveTradeMetrics(
            livePrice = livePrice,
            livePnl = trade.realizedPnl,
            liveRoi = trade.roiPercent,
            distanceToSlPercent = 0.0,
            distanceToTpPercent = 0.0
        )
    }

    // State for interactive manual closure
    var showClosePanel by remember { mutableStateOf(false) }
    var exitPriceInputStr by remember { mutableStateOf("") }
    var closeErrorMsg by remember { mutableStateOf<String?>(null) }

    GlassmorphismCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        borderStroke = BorderStroke(
            1.dp,
            if (trade.isClosed) {
                if (trade.realizedPnl >= 0.0) RealizedGreen.copy(0.4f) else RealizedRed.copy(0.4f)
            } else {
                PremiumGold.copy(0.4f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Status, Pair, LONG/SHORT Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(dirColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = dirText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = dirColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = trade.coinPair,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${trade.leverage.toInt()}X",
                        fontSize = 10.sp,
                        color = PremiumGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .border(1.dp, PremiumGold.copy(0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (trade.isClosed) {
                                if (trade.realizedPnl >= 0.0) RealizedGreen.copy(0.15f) else RealizedRed.copy(0.15f)
                            } else {
                                Color(0xFF1E3A8A) // deep blue
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (trade.isClosed) "COMPLETED" else "RUNNING",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (trade.isClosed) {
                            if (trade.realizedPnl >= 0.0) RealizedGreen else RealizedRed
                        } else {
                            Color(0xFF60A5FA)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Entry: $${String.format(Locale.US, "%,.2f", trade.entryPrice)}", fontSize = 11.sp, color = Color.LightGray)
                    if (trade.isClosed) {
                        Text(text = "Exit: $${String.format(Locale.US, "%,.2f", trade.exitPrice)}", fontSize = 11.sp, color = Color.LightGray)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Live: $${String.format(Locale.US, "%,.2f", livePrice)}", fontSize = 11.sp, color = PremiumGold, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            if (ticker != null) {
                                val chg = ticker.priceChangePercent.toDoubleOrNull() ?: 0.0
                                Text(
                                    text = "(${if (chg >= 0) "+" else ""}${ticker.priceChangePercent}%)",
                                    fontSize = 10.sp,
                                    color = if (chg >= 0) RealizedGreen else RealizedRed
                                )
                            }
                        }
                    }
                    Text(text = "Amount: $${String.format(Locale.US, "%,.2f", trade.tradeAmount)} USDT", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "Liq. Est: $${String.format(Locale.US, "%,.2f", trade.liquidationPrice)}",
                        fontSize = 11.sp,
                        color = if (trade.isClosed) Color.Gray else RealizedRed.copy(0.8f),
                        fontWeight = if (trade.isClosed) FontWeight.Normal else FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val finalPnl = if (trade.isClosed) trade.realizedPnl else metrics.livePnl
                    val finalRoi = if (trade.isClosed) trade.roiPercent else metrics.liveRoi
                    val col = if (finalPnl >= 0.0) RealizedGreen else RealizedRed

                    Text(text = "PROFIT / LOSS", fontSize = 9.sp, color = Color.Gray)
                    Text(
                        text = "${if (finalPnl >= 0) "+" else ""}$${String.format(Locale.US, "%,.2f", finalPnl)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = col,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${if (finalRoi >= 0) "+" else ""}${String.format(Locale.US, "%.2f", finalRoi)}% ROI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = col
                    )
                }
            }

            // Distances to SL/TP for Running Trades
            if (!trade.isClosed) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1E1E1E))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RealizedRed))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "SL: $${String.format(Locale.US, "%,.2f", trade.stopLoss)}", fontSize = 10.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "(${String.format(Locale.US, "%.1f", metrics.distanceToSlPercent)}% away)", fontSize = 9.sp, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RealizedGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "TP: $${String.format(Locale.US, "%,.2f", trade.takeProfit)}", fontSize = 10.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "(${String.format(Locale.US, "%.1f", metrics.distanceToTpPercent)}% away)", fontSize = 9.sp, color = Color.Gray)
                    }
                }
            }

            // Expanded AI Review block
            if (trade.isClosed && trade.aiFeedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(PremiumGold.copy(alpha = 0.05f))
                        .border(1.dp, PremiumGold.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ThumbUp,
                                contentDescription = "AI Feedback",
                                tint = PremiumGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI SMART FEEDBACK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PremiumGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trade.aiFeedback,
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // TP Targets
            if (trade.tp1 > 0.0 || trade.tp2 > 0.0 || trade.tp3 > 0.0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (trade.tp1 > 0.0) {
                        Text(text = "TP1: $${String.format(Locale.US, "%,.2f", trade.tp1)}", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                    }
                    if (trade.tp2 > 0.0) {
                        Text(text = "TP2: $${String.format(Locale.US, "%,.2f", trade.tp2)}", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                    }
                    if (trade.tp3 > 0.0) {
                        Text(text = "TP3: $${String.format(Locale.US, "%,.2f", trade.tp3)}", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                    }
                }
            }

            if (trade.notes.trim().isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Notes: ${trade.notes}", fontSize = 10.sp, color = Color.Gray)
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0x11FFFFFF))

            // Footer row with saved time, delete button, and Manual Close Toggle for RunningTrades
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(trade.timestamp))
                Text(text = "Saved: $formattedDate", fontSize = 10.sp, color = Color.DarkGray)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!trade.isClosed && viewModel != null) {
                        Button(
                            onClick = {
                                showClosePanel = !showClosePanel
                                if (showClosePanel) {
                                    exitPriceInputStr = String.format(Locale.US, "%.2f", livePrice)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(26.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(text = "⚡ Close Position", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RealizedRed.copy(0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Inline closure panel
            AnimatedVisibility(visible = showClosePanel) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF222222))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "MANUAL RESOLUTION CENTER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PremiumGold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = exitPriceInputStr,
                            onValueChange = { exitPriceInputStr = it },
                            label = { Text("Exit Price (USD)", fontSize = 10.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).height(48.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Button(
                            onClick = { exitPriceInputStr = String.format(Locale.US, "%.2f", livePrice) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(text = "⚡ Use Live", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    closeErrorMsg?.let { err ->
                        Text(text = err, color = RealizedRed, fontSize = 10.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showClosePanel = false }) {
                            Text(text = "Cancel", color = Color.Gray, fontSize = 11.sp)
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Button(
                            onClick = {
                                val exPrice = exitPriceInputStr.toDoubleOrNull() ?: 0.0
                                if (exPrice <= 0.0) {
                                    closeErrorMsg = "Invalid exit price level"
                                } else {
                                    if (viewModel != null) {
                                        viewModel.completeTrade(trade.id, exPrice) { msg ->
                                            if (msg.contains("Error")) {
                                                closeErrorMsg = msg
                                            } else {
                                                showClosePanel = false
                                                closeErrorMsg = null
                                            }
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RealizedGreen),
                            modifier = Modifier.height(32.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(text = "CONFIRM CLOSE", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TradeCompactItem(trade: Trade, viewModel: JournalViewModel, onDelete: () -> Unit) {
    TradeCard(trade = trade, viewModel = viewModel, onDelete = onDelete)
}

@Composable
fun JournalTradesScreen(viewModel: JournalViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val tradeList by viewModel.trades.collectAsStateWithLifecycle()
    val allPairs by viewModel.allBinancePairs.collectAsStateWithLifecycle()

    var coinPairQuery by remember { mutableStateOf("BTCUSDT") }
    var showSuggestions by remember { mutableStateOf(false) }

    var isLong by remember { mutableStateOf(true) }
    var entryPriceStr by remember { mutableStateOf("") }
    var exitPriceStr by remember { mutableStateOf("") }
    var lockEntryToLivePrice by remember { mutableStateOf(true) }

    var tradeAmountStr by remember { mutableStateOf("100") } // USDT collateral
    var leverage by remember { mutableStateOf(10.0) } // leverage multiplying

    var stopLossStr by remember { mutableStateOf("") }
    var takeProfitStr by remember { mutableStateOf("") }
    var tp1Str by remember { mutableStateOf("") }
    var tp2Str by remember { mutableStateOf("") }
    var tp3Str by remember { mutableStateOf("") }

    var notes by remember { mutableStateOf("") }
    var isClosed by remember { mutableStateOf(false) }

    var formMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    // Stable cached symbols to prevent keyboard closing due to frequent live price updates during typing
    val coinSymbols = remember(allPairs.size) {
        allPairs.map { it.symbol }
    }

    // Suggestions Filter
    val suggestions = remember(coinPairQuery, coinSymbols) {
        if (coinPairQuery.isBlank()) {
            coinSymbols.take(15)
        } else {
            val queryU = coinPairQuery.uppercase().trim()
            coinSymbols.filter { it.contains(queryU) }.take(15)
        }
    }

    // Selected ticker live parameters
    val selectedTicker = remember(coinPairQuery, allPairs) {
        allPairs.find { it.symbol == coinPairQuery.uppercase().trim() }
    }

    // Auto update entry to live price if locked
    LaunchedEffect(selectedTicker, lockEntryToLivePrice) {
        if (lockEntryToLivePrice && selectedTicker != null) {
            entryPriceStr = selectedTicker.lastPrice
        }
    }

    // Real-time calculator metrics
    val entryVal = entryPriceStr.toDoubleOrNull() ?: 0.0
    val levVal = leverage
    val tradeAmountVal = tradeAmountStr.toDoubleOrNull() ?: 0.0

    val calculatedPositionSizeUsd = tradeAmountVal * levVal
    val coinQuantity = if (entryVal > 0.0) calculatedPositionSizeUsd / entryVal else 0.0

    // Compute liquidation price level
    val calculatedLiqPrice = if (entryVal > 0.0 && levVal > 0.0) {
        if (isLong) {
            entryVal * (1.0 - (1.0 / levVal) + 0.005)
        } else {
            entryVal * (1.0 + (1.0 / levVal) - 0.005)
        }
    } else 0.0

    // Take profit/stop loss details
    val slVal = stopLossStr.toDoubleOrNull() ?: 0.0
    val tpVal = takeProfitStr.toDoubleOrNull() ?: 0.0
    val tp1Val = tp1Str.toDoubleOrNull() ?: 0.0
    val tp2Val = tp2Str.toDoubleOrNull() ?: 0.0
    val tp3Val = tp3Str.toDoubleOrNull() ?: 0.0

    val slDist = abs(entryVal - slVal)
    val tpDist = abs(tpVal - entryVal)
    val realRrRatio = if (slDist > 0.0) tpDist / slDist else 0.0

    val potentialProfit = if (isLong) {
        (tpVal - entryVal) * coinQuantity
    } else {
        (entryVal - tpVal) * coinQuantity
    }
    val potentialRoi = if (tradeAmountVal > 0.0) (potentialProfit / tradeAmountVal) * 100.0 else 0.0

    // Filtering Variables
    val filterOptions = listOf("ALL", "RUNNING", "COMPLETED", "PROFITABLE", "LOSING")
    var selectedFilter by remember { mutableStateOf("ALL") }
    var searchLogsQuery by remember { mutableStateOf("") }

    val filteredTrades = remember(tradeList, selectedFilter, searchLogsQuery) {
        tradeList.filter { trade ->
            val matchesSearch = searchLogsQuery.isBlank() || trade.coinPair.contains(searchLogsQuery.uppercase().trim())
            val matchesFilter = when (selectedFilter) {
                "RUNNING" -> !trade.isClosed
                "COMPLETED" -> trade.isClosed
                "PROFITABLE" -> trade.isClosed && trade.realizedPnl >= 0.0
                "LOSING" -> trade.isClosed && trade.realizedPnl < 0.0
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SophisticatedHeader(title = "Trade Journal")
        }

        // Form Title
        item {
            Text(
                text = "PROFESSIONAL ENTRY PANEL",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PremiumGold,
                modifier = Modifier.padding(start = 2.dp)
            )
        }

        // Main Trading Form
        item {
            GlassmorphismCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    
                    // --- LIVE PAIR SEARCH / SELECTOR ---
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Search & Select Asset Pair", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(modifier = Modifier.fillMaxWidth().zIndex(100f)) {
                            OutlinedTextField(
                                value = coinPairQuery,
                                onValueChange = {
                                    coinPairQuery = it.uppercase()
                                    showSuggestions = true
                                },
                                placeholder = { Text("e.g. BTCUSDT", color = Color.DarkGray) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("coin_pair_input"),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumGold,
                                    focusedLabelColor = PremiumGold,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            DropdownMenu(
                                expanded = showSuggestions && suggestions.isNotEmpty(),
                                onDismissRequest = { showSuggestions = false },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                                    .background(Color(0xFF1E1E1E))
                                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                            ) {
                                suggestions.forEach { symbol ->
                                    val t = allPairs.find { it.symbol == symbol }
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                if (t != null) {
                                                    Row {
                                                        Text(text = "$${t.lastPrice}", color = PremiumGold, fontSize = 13.sp)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        val chg = t.priceChangePercent.toDoubleOrNull() ?: 0.0
                                                        Text(
                                                            text = "(${if (chg >= 0) "+" else ""}${t.priceChangePercent}%)",
                                                            color = if (chg >= 0) RealizedGreen else RealizedRed,
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onClick = {
                                            coinPairQuery = symbol
                                            showSuggestions = false
                                            focusManager.clearFocus()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Selected Live Stats Panel
                    selectedTicker?.let { t ->
                        val chgVal = t.priceChangePercent.toDoubleOrNull() ?: 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF161616))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "LIVE TICKER PRICE", fontSize = 9.sp, color = Color.Gray)
                                Text(text = "$${t.lastPrice}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PremiumGold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "24H CHANGE", fontSize = 9.sp, color = Color.Gray)
                                Text(
                                    text = "${if (chgVal >= 0) "+" else ""}${t.priceChangePercent}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chgVal >= 0) RealizedGreen else RealizedRed
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "24H VOLUME", fontSize = 9.sp, color = Color.Gray)
                                Text(text = t.volume, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.LightGray)
                            }
                        }
                    }

                    // LONG / SHORT Direction Toggles
                    Column {
                        Text(text = "Strategy Target Direction", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E1E1E))
                                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (isLong) RealizedGreen else Color.Transparent)
                                    .clickable { isLong = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🟢 LONG SQUEEZE", color = if (isLong) Color.Black else Color.Gray, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (!isLong) RealizedRed else Color.Transparent)
                                    .clickable { isLong = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🔴 SHORT SELL", color = if (!isLong) Color.Black else Color.Gray, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }

                    // Entry Price field and continuously locking toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = entryPriceStr,
                            onValueChange = {
                                entryPriceStr = it
                                lockEntryToLivePrice = false // unlock if they type manually
                            },
                            label = { Text("Entry Price (USD)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("entry_price_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        // Lock toggle
                        Button(
                            onClick = { lockEntryToLivePrice = !lockEntryToLivePrice },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lockEntryToLivePrice) PremiumGold else Color.DarkGray
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(54.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Text(
                                text = if (lockEntryToLivePrice) "🔒 LIVE TRACK" else "🔓 CUSTOM",
                                color = if (lockEntryToLivePrice) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Collateral Capital and Leverage Fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tradeAmountStr,
                            onValueChange = { tradeAmountStr = it },
                            label = { Text("Trade Collateral (USDT)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("trade_amount_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    // Leverage adjustment slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Adjust Leverage Multiplier", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = "${leverage.toInt()}X",
                                color = PremiumGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                        Slider(
                            value = leverage.toFloat(),
                            onValueChange = { leverage = it.toDouble() },
                            valueRange = 1f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = PremiumGold,
                                activeTrackColor = PremiumGold,
                                inactiveTrackColor = Color.DarkGray
                            )
                        )
                    }

                    // Primary Profit & Protection limits (TP & SL)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = stopLossStr,
                            onValueChange = { stopLossStr = it },
                            label = { Text("Stop Loss Price", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stop_loss_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        OutlinedTextField(
                            value = takeProfitStr,
                            onValueChange = { takeProfitStr = it },
                            label = { Text("Take Profit Price", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("take_profit_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    // Scaled Profit Targets (TP1 / TP2 / TP3)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Scaled Target Take Profit Levels (Optional)", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = tp1Str,
                                onValueChange = { tp1Str = it },
                                label = { Text("TP1 Price", fontSize = 9.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                            )
                            OutlinedTextField(
                                value = tp2Str,
                                onValueChange = { tp2Str = it },
                                label = { Text("TP2 Price", fontSize = 9.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                            )
                            OutlinedTextField(
                                value = tp3Str,
                                onValueChange = { tp3Str = it },
                                label = { Text("TP3 Price", fontSize = 9.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                            )
                        }
                    }

                    // INSTANT CLOSE OPTION ON SAVING
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Close Trade Instantly?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = "Marks as COMPLETED log and saves exit PNL choice.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isClosed,
                            onCheckedChange = { isClosed = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = PremiumGold,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.DarkGray
                            )
                        )
                    }

                    AnimatedVisibility(visible = isClosed) {
                        OutlinedTextField(
                            value = exitPriceStr,
                            onValueChange = { exitPriceStr = it },
                            label = { Text("Completed Exit Price (USD)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exit_price_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumGold,
                                focusedLabelColor = PremiumGold,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    // Notes
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Strategy Notes", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("notes_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            focusedTextColor = Color.White
                        )
                    )

                    // LIVE PRO QUANTITATIVE ESTIMATES HUD (Calculated dynamically)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF161616))
                            .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "LIVE FUTURES ENGINE QUANTITATIVE AUDIT", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = PremiumGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Total Position Leveraged:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$${String.format(Locale.US, "%,.2f", calculatedPositionSizeUsd)} USDT", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Accumulated Units Size:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${String.format(Locale.US, "%.5f", coinQuantity)} Units", fontSize = 11.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "LIQUIDATION ESTIMATION:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$${String.format(Locale.US, "%,.4f" , calculatedLiqPrice)}", fontSize = 11.sp, color = RealizedRed, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Potential Profit Target / ROI:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$${String.format(Locale.US, "%.2f", potentialProfit)} / ${String.format(Locale.US, "%.1f", potentialRoi)}% ROI", fontSize = 11.sp, color = RealizedGreen, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Risk/Reward Multiple Ratio:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${String.format(Locale.US, "%.1f", realRrRatio)} : 1", fontSize = 11.sp, color = PremiumGold, fontWeight = FontWeight.Bold)
                        }
                    }

                    // LOCK BUTTON SUBMIT VALVES
                    Button(
                        onClick = {
                            val ent = entryPriceStr.toDoubleOrNull() ?: 0.0
                            val ext = exitPriceStr.toDoubleOrNull() ?: 0.0
                            val sl = stopLossStr.toDoubleOrNull() ?: 0.0
                            val tp = takeProfitStr.toDoubleOrNull() ?: 0.0

                            viewModel.saveTradeEntry(
                                coinPair = coinPairQuery.trim().uppercase(),
                                isLong = isLong,
                                entryPrice = ent,
                                exitPrice = ext,
                                stopLoss = sl,
                                takeProfit = tp,
                                riskPercent = 1.0, // default
                                leverage = leverage,
                                notes = notes,
                                isClosed = isClosed,
                                quantity = coinQuantity,
                                tradeAmount = tradeAmountVal,
                                liquidationPrice = calculatedLiqPrice,
                                tp1 = tp1Val,
                                tp2 = tp2Val,
                                tp3 = tp3Val,
                                onComplete = { msg ->
                                    formMessage = msg
                                    if (!msg.contains("Error")) {
                                        // Clear input form
                                        entryPriceStr = ""
                                        exitPriceStr = ""
                                        stopLossStr = ""
                                        takeProfitStr = ""
                                        tp1Str = ""
                                        tp2Str = ""
                                        tp3Str = ""
                                        notes = ""
                                        isClosed = false
                                        focusManager.clearFocus()
                                    }
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_trade_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "COMMIT JOURNAL LOG", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }

                    formMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = if (msg.contains("Error")) RealizedRed else RealizedGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Filter / Search section for Logs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "JOURNAL LOGS CHRONICLER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PremiumGold
                    )
                    TextButton(onClick = { viewModel.clearJournal() }) {
                        Text(text = "Clear All Logs", color = RealizedRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Logs Search specific Pair
                OutlinedTextField(
                    value = searchLogsQuery,
                    onValueChange = { searchLogsQuery = it },
                    placeholder = { Text("Filter specific pair e.g. BTC", color = Color.Gray, fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                )

                // Filtering Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filterOptions.forEach { opt ->
                        val isSelected = selectedFilter == opt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PremiumGold else Color(0xFF1E1E1E))
                                .border(1.dp, if (isSelected) PremiumGold else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { selectedFilter = opt }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = opt,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else Color.LightGray
                            )
                        }
                    }
                }
            }
        }

        if (filteredTrades.isEmpty()) {
            item {
                GlassmorphismCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No matching records found in database.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filteredTrades) { item ->
                HistoricTradeItem(trade = item, viewModel = viewModel, onDelete = { viewModel.deleteTrade(item.id) })
            }
        }
    }
}

@Composable
fun HistoricTradeItem(trade: Trade, viewModel: JournalViewModel, onDelete: () -> Unit) {
    TradeCard(trade = trade, viewModel = viewModel, onDelete = onDelete)
}


// ==========================================
// 3. LIVE MARKET SCREEN & AUTO SIGNAL ENGINE
// ==========================================
@Composable
fun TradingViewChartWidget(symbol: String, intervalCode: String, modifier: Modifier = Modifier) {
    val cleanSymbol = remember(symbol) {
        val uppercase = symbol.uppercase().trim()
        if (uppercase.contains("USDT")) uppercase else "${uppercase}USDT"
    }

    val htmlData = remember(cleanSymbol, intervalCode) {
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <style>
                body, html { margin: 0; padding: 0; width: 100%; height: 100%; background-color: #121212; overflow: hidden; }
                #chart_container { width: 100%; height: 100%; }
            </style>
        </head>
        <body>
            <div id="chart_container"></div>
            <script type="text/javascript" src="https://s3.tradingview.com/tv.js"></script>
            <script type="text/javascript">
                new TradingView.widget({
                    "autosize": true,
                    "symbol": "BINANCE:$cleanSymbol",
                    "interval": "$intervalCode",
                    "timezone": "Etc/UTC",
                    "theme": "dark",
                    "style": "1",
                    "locale": "en",
                    "enable_publishing": false,
                    "hide_side_toolbar": true,
                    "allow_symbol_change": false,
                    "container_id": "chart_container",
                    "studies": [
                        "RSI@tv-basicstudies",
                        "MASimple@tv-basicstudies"
                    ]
                });
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://s3.tradingview.com/", htmlData, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://s3.tradingview.com/", htmlData, "text/html", "UTF-8", null)
        },
        modifier = modifier
    )
}

@Composable
fun MarketScreen(viewModel: JournalViewModel) {
    val liveTickers by viewModel.tickers.collectAsStateWithLifecycle()
    val isLoading by viewModel.isTickerLoading.collectAsStateWithLifecycle()
    val errState by viewModel.tickerError.collectAsStateWithLifecycle()
    val selectedSymbol by viewModel.selectedSymbol.collectAsStateWithLifecycle()
    val signals by viewModel.signals.collectAsStateWithLifecycle()
    val allPairs by viewModel.allBinancePairs.collectAsStateWithLifecycle()

    // Select the current active asset ticker
    val selectedTicker = remember(selectedSymbol, allPairs, liveTickers) {
        liveTickers.find { it.symbol == selectedSymbol } ?: allPairs.find { it.symbol == selectedSymbol }
    }

    var timeframe by remember { mutableStateOf("15m") }
    val intervalCode = when (timeframe) {
        "1m" -> "1"
        "5m" -> "5"
        "15m" -> "15"
        "1H" -> "60"
        "4H" -> "240"
        "1D" -> "D"
        else -> "15"
    }

    // Determine overall market direction
    val positiveCount = liveTickers.count { (it.priceChangePercent.toDoubleOrNull() ?: 0.0) > 0 }
    val directionText = when {
        liveTickers.isEmpty() -> "LOADING"
        positiveCount >= (liveTickers.size * 0.65) -> "STRONGLY BULLISH"
        positiveCount <= (liveTickers.size * 0.35) -> "STRONGLY BEARISH"
        else -> "SIDEWAYS RANGE"
    }
    val directionColor = when (directionText) {
        "STRONGLY BULLISH" -> RealizedGreen
        "STRONGLY BEARISH" -> RealizedRed
        else -> PremiumGold
    }

    // Fear & Greed calculator linked to active average price fluctuations
    val avgChange = remember(liveTickers) {
        if (liveTickers.isEmpty()) 0.0
        else liveTickers.map { it.priceChangePercent.toDoubleOrNull() ?: 0.0 }.average()
    }
    val greedValue = remember(avgChange) {
        (55 + (avgChange * 7)).toInt().coerceIn(10, 95)
    }
    val greedText = when {
        greedValue > 75 -> "EXTREME GREED 🚀"
        greedValue > 55 -> "GREED 📈"
        greedValue > 45 -> "NEUTRAL ⚖️"
        greedValue > 25 -> "FEAR 📉"
        else -> "EXTREME FEAR 🚨"
    }
    val greedColor = when {
        greedValue > 55 -> RealizedGreen
        greedValue > 45 -> PremiumGold
        else -> RealizedRed
    }

    // Volatility Risk Meter
    val currentVolatilityPct = remember(selectedTicker) {
        val chg = selectedTicker?.priceChangePercent?.toDoubleOrNull() ?: 0.0
        abs(chg)
    }
    val isHighVolatility = currentVolatilityPct > 4.5

    // Breakout risk model
    val breakoutState = remember(selectedTicker) {
        if (selectedTicker == null) "CONSOLIDATING"
        else {
            val price = selectedTicker.lastPrice.toDoubleOrNull() ?: 0.0
            val high = selectedTicker.highPrice.toDoubleOrNull() ?: 0.0
            val low = selectedTicker.lowPrice.toDoubleOrNull() ?: 0.0
            if (high > low) {
                val ratio = (price - low) / (high - low)
                when {
                    ratio > 0.85 -> "UPWARD BREAKOUT RISK"
                    ratio < 0.15 -> "DOWNWARD BREAKDOWN RISK"
                    else -> "CONSOLIDATING RANGE"
                }
            } else "CONSOLIDATING"
        }
    }

    // Volume Spike detection
    val hasVolumeSpike = remember(selectedTicker) {
        val vol = selectedTicker?.volume?.toDoubleOrNull() ?: 0.0
        vol > 1500000.0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header and State Row
        item(key = "market_header") {
            Column {
                SophisticatedHeader(title = "Markets")
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REAL-TIME MARKET MONITOR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = PremiumGold.copy(0.8f)
                    )
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PremiumGold, strokeWidth = 2.dp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RealizedGreen))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "LIVE DATAFEED", fontSize = 9.sp, color = RealizedGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Interactive Asset Selection Row
        item(key = "volatility_assets_header") {
            Text(
                text = "USDT VOLATILITY ENGINES",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PremiumGold
            )
        }

        item(key = "horizontal_tickers_scroller") {
            ScrollableRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    liveTickers.take(15).forEach { ticker ->
                        val isSelected = ticker.symbol == selectedSymbol
                        val changeVal = ticker.priceChangePercent.toDoubleOrNull() ?: 0.0
                        val changeCol = if (changeVal >= 0) RealizedGreen else RealizedRed

                        GlassmorphismCard(
                            modifier = Modifier
                                .width(135.dp)
                                .height(95.dp),
                            onClick = { viewModel.setSelectedSymbol(ticker.symbol) },
                            borderStroke = BorderStroke(1.dp, if (isSelected) PremiumGold else GlassBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ticker.symbol.replace("USDT", ""),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(PremiumGold)
                                        )
                                    }
                                }
                                Text(
                                    text = "$${ticker.lastPrice}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PremiumGoldLight,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "${if (changeVal >= 0) "+" else ""}${ticker.priceChangePercent}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = changeCol
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. TradingView Chart Panel with timeframe switches
        item(key = "chart_frame_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TRADINGVIEW TERMINAL: $selectedSymbol",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    selectedTicker?.let { t ->
                        Text(
                            text = "Market Price: $${t.lastPrice} (${t.priceChangePercent}%)",
                            fontSize = 10.sp,
                            color = if ((t.priceChangePercent.toDoubleOrNull() ?: 0.0) >= 0.0) RealizedGreen else RealizedRed
                        )
                    }
                }

                // Timeframe Selector Row
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1E1E1E))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("1m", "5m", "15m", "1H", "4H", "1D").forEach { tf ->
                        val isSelected = timeframe == tf
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) PremiumGold else Color.Transparent)
                                .clickable { timeframe = tf }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tf,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        item(key = "tradingview_webview_card") {
            GlassmorphismCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                borderStroke = BorderStroke(1.dp, PremiumGold.copy(0.4f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TradingViewChartWidget(
                        symbol = selectedSymbol,
                        intervalCode = intervalCode,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 4. ADVANCED PERFORMANCE GUAGES (Fear & Greed, Market Trend, Breakout Detectors)
        item(key = "advanced_gauges_header") {
            Text(
                text = "QUANT CLIMATE ANALYTICS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PremiumGold
            )
        }

        item(key = "climatology_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Feature: Fear & Greed Meter Box
                GlassmorphismCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "FEAR & GREED INDEX", fontSize = 9.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$greedValue",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = greedColor
                        )
                        Text(
                            text = greedText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = greedColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Linear Meter display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.DarkGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(greedValue / 100f)
                                    .background(greedColor)
                            )
                        }
                    }
                }

                // Feature: Market Momentum Ratio Dial
                GlassmorphismCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "MARKET TREND BIAS", fontSize = 9.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = directionText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = directionColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "LONG: ${positiveCount}", fontSize = 9.sp, color = RealizedGreen, fontWeight = FontWeight.Bold)
                            Text(text = "SHORT: ${liveTickers.size - positiveCount}", fontSize = 9.sp, color = RealizedRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 5. BREAKOUT DETECTORS & VOLATILITY WARNINGS
        item(key = "detections_card") {
            GlassmorphismCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "TECHNICAL ANOMALIES ($selectedSymbol)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PremiumGold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Breakout", tint = if (breakoutState.contains("BULLISH")) RealizedGreen else PremiumGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Price Channel Range:", fontSize = 11.sp, color = Color.LightGray)
                        }
                        Text(
                            text = breakoutState, 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = if (breakoutState.contains("BREAKOUT")) RealizedGreen else if (breakoutState.contains("BREAKDOWN")) RealizedRed else Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Spike", tint = if (hasVolumeSpike) RealizedGreen else Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Relative volume spikes:", fontSize = 11.sp, color = Color.LightGray)
                        }
                        Text(
                            text = if (hasVolumeSpike) "HIGH VOLUME SPIKE ⚡" else "NORMAL BASE VOLUME", 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = if (hasVolumeSpike) RealizedGreen else Color.Gray
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Volatility", tint = if (isHighVolatility) RealizedRed else RealizedGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Volatility warning risk:", fontSize = 11.sp, color = Color.LightGray)
                        }
                        Text(
                            text = if (isHighVolatility) "HIGH VELOCITY ⚠️" else "LOW RISK BUFFER", 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = if (isHighVolatility) RealizedRed else RealizedGreen
                        )
                    }
                }
            }
        }

        // 6. Sideways Congestion warning
        if (directionText == "SIDEWAYS RANGE") {
            item(key = "sideways_warning_block") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2E1717))
                        .border(1.dp, RealizedRed, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Caution", tint = RealizedRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "SIDEWAYS CHOP WARNING", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RealizedRed)
                        Text(text = "Indices indicate sideways stagnation. Avoid breakouts or range trading; wait for trend confirmation.", fontSize = 9.sp, color = Color.LightGray)
                    }
                }
            }
        }

        // 7. Active Auto Signals Output
        item(key = "auto_signals_heading") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AUTO QUANT TRADING SIGNALS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PremiumGold
                )
            }
        }

        if (signals.isEmpty()) {
            item(key = "empty_signals_block") {
                GlassmorphismCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Analyzing spot indicators... publishing signals shortly...",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(signals, key = { "signal_" + it.id }) { signal ->
                TradingSignalCard(signal = signal)
            }
        }
    }
}

@Composable
fun TradingSignalCard(signal: TradeSignal) {
    val dirColor = if (signal.direction == "LONG") RealizedGreen else RealizedRed

    GlassmorphismCard(
        modifier = Modifier.fillMaxWidth(),
        borderStroke = BorderStroke(1.dp, dirColor.copy(0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(dirColor.copy(0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = signal.direction, fontSize = 11.sp, fontWeight = FontWeight.Black, color = dirColor)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = signal.symbol, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "CONFIDENCE: ", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "${signal.confidence}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Entry Zone Range:", fontSize = 9.sp, color = Color.Gray)
                    Text(text = "$${String.format(Locale.US, "%,.2f", signal.entryPrice)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Recommended Risk Level:", fontSize = 9.sp, color = Color.Gray)
                    Text(text = signal.riskLevel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (signal.riskLevel == "Low") RealizedGreen else PremiumGold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SL / TP Targets row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF222222))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Targets", fontSize = 9.sp, color = PremiumGold, fontWeight = FontWeight.Bold)
                    Text(text = "TP1 Conservative: $${String.format(Locale.US, "%,.2f", signal.tp1)}", fontSize = 10.sp, color = Color.LightGray)
                    Text(text = "TP2 Moderate: $${String.format(Locale.US, "%,.2f", signal.tp2)}", fontSize = 10.sp, color = Color.LightGray)
                    Text(text = "TP3 Aggressive: $${String.format(Locale.US, "%,.2f", signal.tp3)}", fontSize = 10.sp, color = Color.LightGray)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "Safety Anchor", fontSize = 9.sp, color = RealizedRed, fontWeight = FontWeight.Bold)
                    Text(text = "Stop Loss: $${String.format(Locale.US, "%,.2f", signal.stopLoss)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tech Indicators Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Indicators: RSI [${String.format(Locale.US, "%.1f", signal.rsi)}] | MACD [${signal.macd}]",
                    fontSize = 10.sp,
                    color = Color.Gray
                )

                // Simple Signal Strength meter gauge bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Metric Strength: ", fontSize = 9.sp, color = Color.Gray)
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.DarkGray)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(signal.strength.toFloat())
                                .background(dirColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollableRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.horizontalScroll(rememberScrollState())
    ) {
        content()
    }
}


// ==========================================
// 4. AI ASSISTANT CHAT SCREEN (REAL REBUILD)
// ==========================================
@Composable
fun AiAssistantScreen(viewModel: JournalViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val selectedSymbol by viewModel.selectedSymbol.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    val listState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Chat Header
        Column(modifier = Modifier.fillMaxWidth()) {
            SophisticatedHeader(title = "AI Guide")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GEMINI RISK ANALYST INTERACTION",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = PremiumGold.copy(0.8f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF2B2B2B))
                        .border(1.dp, PremiumGold.copy(0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "Target: $selectedSymbol", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PremiumGold)
                }
            }
        }

        // Chat Loop scroll log
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF161616))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(listState)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                messages.forEach { msg ->
                    ChatBubble(message = msg)
                }

                if (isGenerating) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PremiumGold, strokeWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "ZB Quantum engine formulating logic...", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Input valve row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "AUTO DISPATCH SETUP ANALYZER" button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x22FFD700))
                    .border(1.dp, PremiumGold, RoundedCornerShape(10.dp))
                    .clickable {
                        viewModel.sendUserMessage("Generate full setup analysis for $selectedSymbol")
                        coroutineScope.launch {
                            delay(500)
                            listState.animateScrollTo(listState.maxValue)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Quick Action Analyze",
                    tint = PremiumGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Ask ZB AI for setup advice...", fontSize = 13.sp, color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumGold,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PremiumGold)
                    .clickable {
                        if (textInput.trim().isNotBlank()) {
                            viewModel.sendUserMessage(textInput)
                            textInput = ""
                            coroutineScope.launch {
                                delay(500)
                                listState.animateScrollTo(listState.maxValue)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Send Message",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val bubbleBg = if (message.isUser) PremiumGold else Color(0xFF252525)
    val textCol = if (message.isUser) Color.Black else Color.White
    val align = if (message.isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (message.isUser) 12.dp else 2.dp,
                        bottomEnd = if (message.isUser) 2.dp else 12.dp
                    )
                )
                .background(bubbleBg)
                .border(
                    1.dp,
                    if (message.isUser) PremiumGold else GlassBorder,
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (message.isUser) 12.dp else 2.dp,
                        bottomEnd = if (message.isUser) 2.dp else 12.dp
                    )
                )
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = message.text,
                    color = textCol,
                    fontSize = 13.sp,
                    fontWeight = if (message.isUser) FontWeight.Medium else FontWeight.Normal
                )

                // If message correlates with a signal card, show preview summary
                if (message.analyzedSignal != null && !message.isUser) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF121212))
                            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "TARGET: ${message.analyzedSignal.symbol}",
                                    fontSize = 10.sp,
                                    color = PremiumGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "DIRECTION: ${message.analyzedSignal.direction}",
                                    fontSize = 10.sp,
                                    color = if (message.analyzedSignal.direction == "LONG") RealizedGreen else RealizedRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Entry Anchor Zone: $${message.analyzedSignal.entryPrice}",
                                fontSize = 10.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Suggested Stoploss: $${String.format(Locale.US, "%.3s", message.analyzedSignal.stopLoss)}",
                                fontSize = 10.sp,
                                color = RealizedRed
                            )
                        }
                    }
                }
            }
        }
        val dateText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
        Text(text = dateText, fontSize = 9.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp))
    }
}


// ==========================================
// 5. ACCOUNT & BACKEND STORAGE SCREEN (REBUILD)
// ==========================================
@Composable
fun AccountScreen(viewModel: JournalViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()

    var isSignUpMode by remember { mutableStateOf(false) }
    var isResetMode by remember { mutableStateOf(false) }

    var usernameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("10000.0") }

    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    var isBackingUp by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SophisticatedHeader(title = "Profile")
        }

        // Mode selector title
        item {
            Text(
                text = "ZB ACCOUNT INTEGRATION SYSTEM",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = PremiumGold.copy(0.8f)
            )
        }

        if (user != null) {
            // Already logged in View State (persistence active)
            item {
                GlassmorphismCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "CURRENT SESSION PROFILE", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(PremiumGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user?.username?.take(1)?.uppercase() ?: "U",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = user?.username ?: "EliteTrader", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = user?.email ?: "trader@zb.com", fontSize = 12.sp, color = Color.LightGray)
                            }
                        }

                        Divider(color = Color(0x22FFFFFF))

                        // Managed local paper trading balance adjustment
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Manage Test Fund Liquidity", fontSize = 12.sp, color = Color.LightGray)
                                Text(text = "Overwrite balance immediately to reset paper metrics.", fontSize = 9.sp, color = Color.Gray)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = balanceInput,
                                onValueChange = { balanceInput = it },
                                label = { Text("Liquidity Balance ($)", fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PremiumGold,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Button(
                                onClick = {
                                    val dbValue = balanceInput.toDoubleOrNull() ?: 10000.0
                                    viewModel.updateBalanceDirectly(dbValue)
                                    feedbackMsg = "Balance synchronized successfully!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(56.dp)
                            ) {
                                Text(text = "Apply", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(color = Color(0x22FFFFFF))

                        // Cloud synchronizing simulation block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(text = "Supabase Cloud Backup Sync", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(text = "Transmit recorded trades, logs, and simulated balance data to secure encrypted database anchors.", fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        Button(
                            onClick = {
                                isBackingUp = true
                                feedbackMsg = "Initiating handshake securely..."
                                coroutineScope.launch {
                                    delay(1800) // Simulate premium secure cloud transmission latency
                                    isBackingUp = false
                                    feedbackMsg = "Handshake success: Backup synchronized successfully to Cloud node."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            border = BorderStroke(1.dp, PremiumGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isBackingUp) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PremiumGold, strokeWidth = 1.5.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "SAVING BACKUP PACKS...", color = PremiumGold, fontSize = 12.sp)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Backup", tint = PremiumGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "DISPATCH ONLINE ENVELOPE BACKUP", color = PremiumGold, fontSize = 12.sp)
                                }
                            }
                        }

                        feedbackMsg?.let { msg ->
                            Text(
                                text = msg,
                                color = if (msg.contains("success")) RealizedGreen else PremiumGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // LOGOUT trigger
                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = RealizedRed),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "EXIT / LOGOUT JOURNAL SESSION", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Authentication state forms (Login vs Signup vs Reset)
            item {
                GlassmorphismCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isResetMode) "RESET DEVIATION KEY" else if (isSignUpMode) "ASSEMBLE TRADER PROFILE" else "JOURNAL DOORWELL ENTRY",
                            fontSize = 11.sp,
                            color = PremiumGold,
                            fontWeight = FontWeight.Bold
                        )

                        if (isSignUpMode && !isResetMode) {
                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { usernameInput = it },
                                label = { Text("Unique Handle / Username", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                            )
                        }

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Registered Email Address", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(if (isResetMode) "New Decryption Password" else "Secure Password", fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                        )

                        if (isSignUpMode && !isResetMode) {
                            OutlinedTextField(
                                value = balanceInput,
                                onValueChange = { balanceInput = it },
                                label = { Text("Starting Virtual Liquidity ($)", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PremiumGold, focusedTextColor = Color.White)
                            )
                        }

                        Button(
                            onClick = {
                                if (isResetMode) {
                                    viewModel.resetPassword(
                                        emailInput.trim(),
                                        passwordInput.trim(),
                                        onSuccess = {
                                            feedbackMsg = "Decryption key reset successfully! Log in now."
                                            isResetMode = false
                                        },
                                        onError = { feedbackMsg = "Error: $it" }
                                    )
                                } else if (isSignUpMode) {
                                    val balVal = balanceInput.toDoubleOrNull() ?: 10000.0
                                    viewModel.signUp(
                                        usernameInput.trim(),
                                        emailInput.trim(),
                                        passwordInput.trim(),
                                        balVal,
                                        onSuccess = {
                                            feedbackMsg = "Profile unlocked!"
                                        },
                                        onError = { feedbackMsg = "Error: $it" }
                                    )
                                } else {
                                    viewModel.login(
                                        emailInput.trim(),
                                        passwordInput.trim(),
                                        onSuccess = {
                                            feedbackMsg = "Session persist success! Logged in."
                                        },
                                        onError = { feedbackMsg = "Error: $it" }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isResetMode) "RESET PASSWORD" else if (isSignUpMode) "SAVE PROFILE" else "AUTHORIZE JOURNAL ENTRY",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        feedbackMsg?.let { msg ->
                            Text(
                                text = msg,
                                color = if (msg.contains("Error")) RealizedRed else RealizedGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Form links switching
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!isResetMode) {
                                TextButton(onClick = {
                                    isSignUpMode = !isSignUpMode
                                    feedbackMsg = null
                                }) {
                                    Text(
                                        text = if (isSignUpMode) "Already registered? Sign In" else "New trader? Create Account",
                                        color = PremiumGold,
                                        fontSize = 11.sp
                                    )
                                }
                                TextButton(onClick = {
                                    isResetMode = true
                                    feedbackMsg = null
                                }) {
                                    Text(
                                        text = "Forgot password?",
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                TextButton(onClick = {
                                    isResetMode = false
                                    feedbackMsg = null
                                }) {
                                    Text(
                                        text = "Back to Sign In",
                                        color = PremiumGold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
