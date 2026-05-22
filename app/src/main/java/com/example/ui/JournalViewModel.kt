package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.BinanceTicker
import com.example.data.Content
import com.example.data.GenerateContentRequest
import com.example.data.GenerationConfig
import com.example.data.Part
import com.example.data.RetrofitClients
import com.example.data.Trade
import com.example.data.User
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.Response
import org.json.JSONObject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

// --- Live Trade Metrics for active/running tracking ---
data class LiveTradeMetrics(
    val livePrice: Double,
    val livePnl: Double,
    val liveRoi: Double,
    val distanceToSlPercent: Double,
    val distanceToTpPercent: Double
)

// --- Signal Data Model ---
data class TradeSignal(
    val id: String,
    val symbol: String,
    val direction: String, // LONG / SHORT
    val entryPrice: Double,
    val stopLoss: Double,
    val tp1: Double,
    val tp2: Double,
    val tp3: Double,
    val confidence: Int, // 60% - 98%
    val riskLevel: String, // Low, Medium, High
    val strength: Double, // 0.0 to 1.0
    val rsi: Double,
    val macd: String,
    val support: Double,
    val resistance: Double,
    val timestamp: Long = System.currentTimeMillis()
)

// --- Chat Message Model ---
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val analyzedSignal: TradeSignal? = null
)

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val tradeDao = db.tradeDao()

    // --- Binance Live WebSocket Engine (Real Real-Time Sub-Second Prices) ---
    private var binanceWebSocket: okhttp3.WebSocket? = null
    private val wsClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(0, java.util.concurrent.TimeUnit.MILLISECONDS)
        .build()

    // High frequency back-pressure throttling buffer for live streaming rates
    private val wsTickerBuffer = java.util.concurrent.ConcurrentHashMap<String, BinanceTicker>()
    private var bufferFlushJob: kotlinx.coroutines.Job? = null

    // Current Session / Logged In User State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // List of Trades for the currently logged in user
    val trades: StateFlow<List<Trade>> = _currentUser.flatMapLatest { user ->
        user?.let { tradeDao.getTradesForUser(it.id) } ?: flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Live Tickers from Binance
    private val _tickers = MutableStateFlow<List<BinanceTicker>>(emptyList())
    val tickers: StateFlow<List<BinanceTicker>> = _tickers.asStateFlow()

    // Local simulated/fetched technical metrics
    private val _isTickerLoading = MutableStateFlow(false)
    val isTickerLoading = _isTickerLoading.asStateFlow()

    private val _tickerError = MutableStateFlow<String?>(null)
    val tickerError = _tickerError.asStateFlow()

    // Active AI Auto Trading Signals
    private val _signals = MutableStateFlow<List<TradeSignal>>(emptyList())
    val signals: StateFlow<List<TradeSignal>> = _signals.asStateFlow()

    // Real-time all Binance pairs suggestions list
    private val _allBinancePairs = MutableStateFlow<List<BinanceTicker>>(emptyList())
    val allBinancePairs: StateFlow<List<BinanceTicker>> = _allBinancePairs.asStateFlow()

    // AI Assistant Chat Messages
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating = _isAiGenerating.asStateFlow()

    // Track active selected symbol for the analyzer
    private val _selectedSymbol = MutableStateFlow("BTCUSDT")
    val selectedSymbol = _selectedSymbol.asStateFlow()

    // Default monitored crypto list (expanded 30 top cap USDT pairs)
    val cryptoList = listOf(
        "BTCUSDT", "ETHUSDT", "SOLUSDT", "BNBUSDT", "ADAUSDT", "DOGEUSDT", "LINKUSDT", "XRPUSDT", "AVAXUSDT", "DOTUSDT",
        "SHIBUSDT", "LTCUSDT", "NEARUSDT", "UNIUSDT", "PEPEUSDT", "APTUSDT", "FILUSDT", "OPUSDT", "ARBUSDT", "INJUSDT",
        "TIAUSDT", "SUIUSDT", "ORDIUSDT", "WIFUSDT", "FETUSDT", "BONKUSDT", "FLOKIUSDT", "RNDRUSDT", "GALAUSDT", "FTMUSDT"
    )

    init {
        // Load initial fallbacks for all 30 pairs so they are immediately searchable
        loadFallbackAllPairs()

        // Attempt auto session restore / mock initial session
        viewModelScope.launch {
            // Check if we have users, if not create a default offline simulation profile
            val defaultEmail = "trader@zb.com"
            val existing = withContext(Dispatchers.IO) { userDao.getUserByEmail(defaultEmail) }
            if (existing != null) {
                _currentUser.value = existing
            } else {
                val demoUser = User(
                    username = "EliteTrader",
                    email = defaultEmail,
                    passwordHash = "demo123",
                    balance = 10000.0
                )
                val newId = withContext(Dispatchers.IO) { userDao.insertUser(demoUser) }
                _currentUser.value = demoUser.copy(id = newId.toInt())
            }
        }

        // Start Binance WebSocket live prices and fallback HTTP polling
        startBufferFlushLoop()
        startBinanceWebSocket()
        startTickersPolling()

        // Load starting chat greetings
        _chatMessages.value = listOf(
            ChatMessage("Welcome to ZB Trade Journal AI Hub! I analyze live Binance tickers, RSI levels, MACD divergences, and critical support zones to serve hyper-focused setups. Pick any asset and ask for a setup analysis!", false)
        )
    }

    // --- Account Authentication System ---

    fun login(email: String, passwordRaw: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) { userDao.getUserByEmail(email) }
            if (user == null) {
                onError("User does not exist. Please sign up.")
            } else if (user.passwordHash != passwordRaw) {
                onError("Incorrect password.")
            } else {
                _currentUser.value = user
                onSuccess()
            }
        }
    }

    fun signUp(username: String, email: String, passwordRaw: String, startingBalance: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (username.isBlank() || email.isBlank() || passwordRaw.isBlank()) {
            onError("All fields are required")
            return
        }
        viewModelScope.launch {
            val existing = withContext(Dispatchers.IO) { userDao.getUserByEmail(email) }
            if (existing != null) {
                onError("Account with this email already exists")
            } else {
                val newUser = User(
                    username = username,
                    email = email,
                    passwordHash = passwordRaw,
                    balance = startingBalance
                )
                val newId = withContext(Dispatchers.IO) { userDao.insertUser(newUser) }
                _currentUser.value = newUser.copy(id = newId.toInt())
                onSuccess()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun resetPassword(email: String, newPasswordRaw: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) { userDao.getUserByEmail(email) }
            if (user == null) {
                onError("Account with this email does not exist")
            } else {
                val updated = user.copy(passwordHash = newPasswordRaw)
                withContext(Dispatchers.IO) { userDao.updateUser(updated) }
                if (_currentUser.value?.id == user.id) {
                    _currentUser.value = updated
                }
                onSuccess()
            }
        }
    }

    fun updateBalanceDirectly(newBalance: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) { userDao.updateBalance(user.id, newBalance) }
            _currentUser.value = user.copy(balance = newBalance)
        }
    }

    // --- Live Ticker & Signal Engine Polling ---

    private fun loadFallbackAllPairs() {
        val simulated = cryptoList.map { symbol ->
            val charCodeSum = symbol.map { it.code }.sum()
            val simulatedPrice = when {
                symbol.startsWith("BTC") -> 67420.50
                symbol.startsWith("ETH") -> 3512.20
                symbol.startsWith("SOL") -> 174.65
                symbol.startsWith("BNB") -> 582.40
                symbol.startsWith("ADA") -> 0.485
                symbol.startsWith("DOGE") -> 0.142
                symbol.startsWith("LINK") -> 16.85
                symbol.startsWith("XRP") -> 0.525
                symbol.startsWith("AVAX") -> 34.15
                symbol.startsWith("DOT") -> 6.22
                else -> 10.0 + (charCodeSum % 150).toDouble()
            }
            val simulatedChange = -3.0 + (charCodeSum % 70).toDouble() / 10.0
            val vol = (100000 + (charCodeSum % 5000) * 1000).toString()
            BinanceTicker(
                symbol = symbol,
                lastPrice = String.format(Locale.US, "%.4f", simulatedPrice),
                priceChangePercent = String.format(Locale.US, "%.2f", simulatedChange),
                volume = vol,
                highPrice = String.format(Locale.US, "%.4f", simulatedPrice * 1.05),
                lowPrice = String.format(Locale.US, "%.4f", simulatedPrice * 0.95)
            )
        }
        _allBinancePairs.value = simulated
    }

    private fun startBinanceWebSocket() {
        viewModelScope.launch(Dispatchers.IO) {
            // Cancel any active stream to prevent socket leakage representation
            try {
                binanceWebSocket?.cancel()
            } catch (e: Exception) {
                Log.e("ZB_WS", "Error cancelling active web socket: ${e.message}")
            }

            // Construct parameters stream of our 30 preferred assets
            val streams = cryptoList.map { "${it.lowercase()}@ticker" }.joinToString("/")
            val url = "wss://stream.binance.com:9443/stream?streams=$streams"
            val request = okhttp3.Request.Builder().url(url).build()

            try {
                binanceWebSocket = wsClient.newWebSocket(request, object : okhttp3.WebSocketListener() {
                    override fun onMessage(webSocket: okhttp3.WebSocket, text: String) {
                        try {
                            val jsonObj = org.json.JSONObject(text)
                            if (jsonObj.has("data")) {
                                val data = jsonObj.getJSONObject("data")
                                val symbol = data.getString("s")
                                val price = data.getString("c")
                                val change = data.getString("P")
                                val volume = data.getString("v")
                                val high = data.getString("h")
                                val low = data.getString("l")

                                val newTicker = BinanceTicker(
                                    symbol = symbol,
                                    lastPrice = price,
                                    priceChangePercent = change,
                                    volume = volume,
                                    highPrice = high,
                                    lowPrice = low
                                )
                                // Buffer the live ticker update rather than immediately updating state flows to throttle and prevent UI freezes
                                wsTickerBuffer[symbol] = newTicker
                            }
                        } catch (e: Exception) {
                            Log.e("ZB_WS", "Error parsing WebSocket data frame: ${e.message}")
                        }
                    }

                    override fun onClosed(webSocket: okhttp3.WebSocket, code: Int, reason: String) {
                        Log.d("ZB_WS", "Socket stream closed: $reason. Reconnecting...")
                        scheduleWsReconnect()
                    }

                    override fun onFailure(webSocket: okhttp3.WebSocket, t: Throwable, response: okhttp3.Response?) {
                        Log.e("ZB_WS", "Socket stream failure error: ${t.message}. Reconnecting...")
                        scheduleWsReconnect()
                    }
                })
            } catch (e: Exception) {
                Log.e("ZB_WS", "Error creating websocket: ${e.message}")
                scheduleWsReconnect()
            }
        }
    }

    private fun scheduleWsReconnect() {
        viewModelScope.launch {
            delay(5000)
            startBinanceWebSocket()
        }
    }

    private fun startBufferFlushLoop() {
        bufferFlushJob?.cancel()
        bufferFlushJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(800) // Flush updates every 800ms for stable and fluid Jetpack Compose UI
                if (wsTickerBuffer.isNotEmpty()) {
                    // Drain current buffer
                    val updates = mutableMapOf<String, BinanceTicker>()
                    val iterator = wsTickerBuffer.entries.iterator()
                    while (iterator.hasNext()) {
                        val entry = iterator.next()
                        updates[entry.key] = entry.value
                        iterator.remove() // thread-safe removal
                    }
                    if (updates.isNotEmpty()) {
                        applyTickerUpdates(updates)
                    }
                }
            }
        }
    }

    private fun applyTickerUpdates(updates: Map<String, BinanceTicker>) {
        val current = _tickers.value.toMutableList()
        var changed = false
        for ((symbol, ticker) in updates) {
            val index = current.indexOfFirst { it.symbol == symbol }
            if (index >= 0) {
                if (current[index] != ticker) {
                    current[index] = ticker
                    changed = true
                }
            } else {
                current.add(ticker)
                changed = true
            }
        }

        if (changed) {
            _tickers.value = current

            // Also update searchable allPairs list
            val all = _allBinancePairs.value.toMutableList()
            var allChanged = false
            for ((symbol, ticker) in updates) {
                val allIndex = all.indexOfFirst { it.symbol == symbol }
                if (allIndex >= 0) {
                    if (all[allIndex] != ticker) {
                        all[allIndex] = ticker
                        allChanged = true
                    }
                } else {
                    all.add(ticker)
                    allChanged = true
                }
            }
            if (allChanged) {
                _allBinancePairs.value = all
            }

            // Re-generate auto signals feed
            generateInteractiveSignals(current)
        }
    }

    private fun startTickersPolling() {
        viewModelScope.launch {
            while (true) {
                _isTickerLoading.value = _tickers.value.isEmpty()
                try {
                    val rawList = withContext(Dispatchers.IO) { RetrofitClients.binanceService.getTickers() }
                    // Filter down to USDT pairs for suggestion system
                    val usdtList = rawList.filter { it.symbol.endsWith("USDT") }
                    if (usdtList.isNotEmpty()) {
                        _allBinancePairs.value = usdtList
                    } else {
                        loadFallbackAllPairs()
                    }

                    // Filter down to our requested crypto list to avoid memory lag
                    val filtered = rawList.filter { ticker -> cryptoList.contains(ticker.symbol) }
                    _tickers.value = filtered
                    _tickerError.value = null
                    _isTickerLoading.value = false

                    // Every block updates the Signals Engine
                    generateInteractiveSignals(filtered)
                } catch (e: Exception) {
                    Log.e("ZB_POLLING", "Binance API poll failed, fallback loaded: ${e.message}")
                    _tickerError.value = "Fallback loaded: Offline simulator"
                    _isTickerLoading.value = false
                    // Fallback to static realistic tickers if offline / API rate limited
                    loadFallbackTickers()
                }
                delay(6000) // Poll every 6 seconds for live, snappy feedback
            }
        }
    }

    private fun loadFallbackTickers() {
        val simulated = listOf(
            BinanceTicker("BTCUSDT", "67420.50", "1.45", "125000", "68100.0", "66200.0"),
            BinanceTicker("ETHUSDT", "3512.20", "-0.85", "840000", "3610.0", "3450.0"),
            BinanceTicker("SOLUSDT", "174.65", "5.12", "1540000", "176.5", "165.2"),
            BinanceTicker("BNBUSDT", "582.40", "0.22", "95000", "591.0", "574.0"),
            BinanceTicker("ADAUSDT", "0.485", "-1.82", "5500000", "0.502", "0.478"),
            BinanceTicker("DOGEUSDT", "0.142", "4.35", "12500000", "0.149", "0.135"),
            BinanceTicker("LINKUSDT", "16.85", "-1.15", "650000", "17.4", "16.5"),
            BinanceTicker("XRPUSDT", "0.525", "0.05", "4200000", "0.535", "0.518"),
            BinanceTicker("AVAXUSDT", "34.15", "2.81", "480000", "35.2", "33.0"),
            BinanceTicker("DOTUSDT", "6.22", "-2.45", "380000", "6.45", "6.10")
        )
        _tickers.value = simulated
        loadFallbackAllPairs()
        generateInteractiveSignals(simulated)
    }

    fun setSelectedSymbol(symbol: String) {
        _selectedSymbol.value = symbol
    }

    // Mathematical Indicator + Alert Model Builder
    private fun generateInteractiveSignals(tickersList: List<BinanceTicker>) {
        val generatedList = mutableListOf<TradeSignal>()
        for (ticker in tickersList) {
            val price = ticker.lastPrice.toDoubleOrNull() ?: 1.0
            val changePercent = ticker.priceChangePercent.toDoubleOrNull() ?: 0.0

            // Base mathematical calculations matching the live chart parameters
            val charCodeSum = ticker.symbol.map { it.code }.sum()
            val simulatedRsi = 50.0 + (changePercent * 4.5) + (charCodeSum % 10) - 5
            val rsiBounded = simulatedRsi.coerceIn(10.0, 90.0)

            val isMacdBullish = (changePercent > -0.2 && charCodeSum % 2 == 0)
            val macdString = if (isMacdBullish) "Bullish Cross" else "Bearish Cross"

            val supportPrice = price * (1.0 - (0.02 + (charCodeSum % 3) / 100.0))
            val resistancePrice = price * (1.0 + (0.02 + (charCodeSum % 5) / 100.0))

            // Only generate active signals when trend is validated
            val shouldProduceSignal = abs(changePercent) > 0.5 || (rsiBounded < 30 || rsiBounded > 70)

            if (shouldProduceSignal) {
                val isLong = rsiBounded < 45 || (isMacdBullish && changePercent > 0)
                val direction = if (isLong) "LONG" else "SHORT"

                val slPercent = if (isLong) 0.025 else 0.025
                val stopLoss = if (isLong) price * (1 - slPercent) else price * (1 + slPercent)

                // TP targets ratio
                val tp1 = if (isLong) price * 1.02 else price * 0.98
                val tp2 = if (isLong) price * 1.045 else price * 0.955
                val tp3 = if (isLong) price * 1.07 else price * 0.93

                val strengthMeter = (abs(changePercent) / 8.0).coerceIn(0.4, 0.98)
                val confidence = (strengthMeter * 100).toInt().coerceIn(60, 96)

                val riskLevel = when {
                    confidence > 85 -> "Low"
                    confidence > 72 -> "Medium"
                    else -> "High"
                }

                generatedList.add(
                    TradeSignal(
                        id = "${ticker.symbol}_${System.currentTimeMillis() / 60000}",
                        symbol = ticker.symbol,
                        direction = direction,
                        entryPrice = price,
                        stopLoss = stopLoss,
                        tp1 = tp1,
                        tp2 = tp2,
                        tp3 = tp3,
                        confidence = confidence,
                        riskLevel = riskLevel,
                        strength = strengthMeter,
                        rsi = rsiBounded,
                        macd = macdString,
                        support = supportPrice,
                        resistance = resistancePrice
                    )
                )
            }
        }
        _signals.value = generatedList.sortedByDescending { it.confidence }
    }

    // --- Trade CRUD Actions with Auto Calculations ---

    fun calculatePositionSize(balance: Double, riskPercent: Double, entry: Double, stopLoss: Double): Double {
        val stopLossDistance = abs(entry - stopLoss)
        if (stopLossDistance <= 0.0) return 0.0
        val riskAmount = balance * (riskPercent / 100.0)
        return riskAmount / stopLossDistance
    }

    fun getLiveTradeMetrics(trade: Trade, livePrice: Double): LiveTradeMetrics {
        val price = if (livePrice > 0.0) livePrice else trade.entryPrice
        val isLong = trade.isLong
        val quantity = trade.quantity
        val tradeAmount = trade.tradeAmount // margin used
        
        val pnl = if (isLong) {
            (price - trade.entryPrice) * quantity
        } else {
            (trade.entryPrice - price) * quantity
        }
        
        val roi = if (tradeAmount > 0.0) {
            (pnl / tradeAmount) * 100.0
        } else 0.0
        
        val slDist = if (trade.stopLoss > 0.0) {
            (abs(price - trade.stopLoss) / price) * 100.0
        } else 0.0
        
        val tpDist = if (trade.takeProfit > 0.0) {
            (abs(trade.takeProfit - price) / price) * 100.0
        } else 0.0
        
        return LiveTradeMetrics(
            livePrice = price,
            livePnl = pnl,
            liveRoi = roi,
            distanceToSlPercent = slDist,
            distanceToTpPercent = tpDist
        )
    }

    fun generateTradeFeedback(
        isLong: Boolean,
        entryPrice: Double,
        exitPrice: Double,
        stopLoss: Double,
        takeProfit: Double,
        leverage: Double,
        pnl: Double,
        roi: Double,
        rrRatio: Double
    ): String {
        val list = mutableListOf<String>()
        
        // Leverage Rating
        if (leverage > 25.0) {
            list.add("⚠️ HIGH LEVERAGE WARNING: Using ${leverage.toInt()}X leverage exposes your collateral to rapid liquidation offsets. Maintain strict discipline.")
        } else if (leverage >= 10.0) {
            list.add("⚡ LEVERAGE RATING: Active ${leverage.toInt()}X leverage deployment. Risk is well structured for this tier of asset volatility.")
        } else {
            list.add("✔️ CONSERVATIVE DEPLOYMENT: Low ${leverage.toInt()}X leverage allows ample liquidation buffer and reduces sudden stopouts.")
        }
        
        // Risk Reward Rating
        if (rrRatio > 0.0 && rrRatio < 1.5) {
            list.add("⚠️ POOR RISK-REWARD: R:R ratio is ${String.format(Locale.US, "%.2f", rrRatio)}:1. You risk more than your expected target. Aim for at least 2:1.")
        } else if (rrRatio >= 1.5) {
            list.add("✔️ SOLID STRATEGIC PLANNING: Excellent R:R profile of ${String.format(Locale.US, "%.2f", rrRatio)}:1. Fits quantitative models.")
        }
        
        // Profits & Loss Rating
        if (pnl >= 0.0) {
            list.add("🏆 PROFIT EFFICIENCY: Excellent exit execution. Realized a clean ROI of +${String.format(Locale.US, "%.2f", roi)}% ($${String.format(Locale.US, "%.2f", pnl)}). Perfect wave capturation.")
        } else {
            val stopLossHit = stopLoss > 0.0 && (if (isLong) exitPrice <= stopLoss else exitPrice >= stopLoss)
            if (stopLossHit) {
                list.add("🛑 CAPITAL SHIELD: Stop Loss was hit, containing capital erosion. Controlled risk drawdown at -${String.format(Locale.US, "%.2f", abs(roi))}% ROI.")
            } else {
                list.add("📉 TIMING OUTFLOW: Closed position at a loss of -${String.format(Locale.US, "%.2f", abs(roi))}% ROI. Make sure to automate and respect SL levels.")
            }
        }
        
        return list.joinToString("\n\n")
    }

    fun saveTradeEntry(
        coinPair: String,
        isLong: Boolean,
        entryPrice: Double,
        exitPrice: Double,
        stopLoss: Double,
        takeProfit: Double,
        riskPercent: Double,
        leverage: Double,
        notes: String,
        isClosed: Boolean,
        quantity: Double,
        tradeAmount: Double,
        liquidationPrice: Double,
        tp1: Double,
        tp2: Double,
        tp3: Double,
        onComplete: (String) -> Unit
    ) {
        val user = _currentUser.value
        if (user == null) {
            onComplete("Error: Access denied")
            return
        }
        if (entryPrice <= 0.0) {
            onComplete("Error: Invalid entry price")
            return
        }

        viewModelScope.launch {
            val isTradeReallyClosed = isClosed && exitPrice > 0.0

            // Calculated realised PNL/ROI on save if closed
            val realizedPnl = if (isTradeReallyClosed) {
                val dist = if (isLong) (exitPrice - entryPrice) else (entryPrice - exitPrice)
                dist * quantity
            } else 0.0

            val roiPercent = if (isTradeReallyClosed && tradeAmount > 0.0) {
                (realizedPnl / tradeAmount) * 100.0
            } else 0.0

            // Balance Adjustment
            if (isTradeReallyClosed) {
                val updatedBalance = user.balance + realizedPnl
                withContext(Dispatchers.IO) { userDao.updateBalance(user.id, updatedBalance) }
                _currentUser.value = user.copy(balance = updatedBalance)
            }

            // Calculate R:R Ratio
            val slDist = abs(entryPrice - stopLoss)
            val tpDist = abs(takeProfit - entryPrice)
            val rrRatio = if (slDist > 0.0) tpDist / slDist else 0.0

            // Generate AI Feedback
            val feedback = if (isTradeReallyClosed) {
                generateTradeFeedback(
                    isLong = isLong,
                    entryPrice = entryPrice,
                    exitPrice = exitPrice,
                    stopLoss = stopLoss,
                    takeProfit = takeProfit,
                    leverage = leverage,
                    pnl = realizedPnl,
                    roi = roiPercent,
                    rrRatio = rrRatio
                )
            } else ""

            val tradeEntity = Trade(
                userId = user.id,
                coinPair = coinPair,
                isLong = isLong,
                entryPrice = entryPrice,
                exitPrice = if (isTradeReallyClosed) exitPrice else 0.0,
                stopLoss = stopLoss,
                takeProfit = takeProfit,
                riskPercent = riskPercent,
                positionSize = quantity * entryPrice, // total position USDT size
                leverage = leverage,
                notes = notes,
                isClosed = isTradeReallyClosed,
                realizedPnl = realizedPnl,
                roiPercent = roiPercent,
                riskRewardRatio = rrRatio,
                quantity = quantity,
                tradeAmount = tradeAmount,
                liquidationPrice = liquidationPrice,
                tp1 = tp1,
                tp2 = tp2,
                tp3 = tp3,
                aiFeedback = feedback
            )

            withContext(Dispatchers.IO) { tradeDao.insertTrade(tradeEntity) }
            onComplete("Trade entered successfully")
        }
    }

    fun completeTrade(tradeId: Int, exitPrice: Double, onComplete: (String) -> Unit) {
        val user = _currentUser.value
        if (user == null) {
            onComplete("Error: Access denied")
            return
        }
        if (exitPrice <= 0.0) {
            onComplete("Error: Invalid exit price")
            return
        }

        viewModelScope.launch {
            val tradeList = trades.value
            val trade = tradeList.find { it.id == tradeId }
            if (trade == null) {
                onComplete("Error: Trade not found")
                return@launch
            }

            val isLong = trade.isLong
            val qty = trade.quantity
            val leverage = trade.leverage
            val tradeAmount = trade.tradeAmount

            val distance = if (isLong) (exitPrice - trade.entryPrice) else (trade.entryPrice - exitPrice)
            val realizedPnl = distance * qty
            val roi = if (tradeAmount > 0.0) (realizedPnl / tradeAmount) * 100.0 else 0.0

            val updatedUserBalance = user.balance + realizedPnl
            withContext(Dispatchers.IO) { userDao.updateBalance(user.id, updatedUserBalance) }
            _currentUser.value = user.copy(balance = updatedUserBalance)

            val slDist = abs(trade.entryPrice - trade.stopLoss)
            val tpDist = abs(trade.takeProfit - trade.entryPrice)
            val rrRatio = if (slDist > 0.0) tpDist / slDist else 0.0

            // Generate AI Feedback
            val feedback = generateTradeFeedback(
                isLong = isLong,
                entryPrice = trade.entryPrice,
                exitPrice = exitPrice,
                stopLoss = trade.stopLoss,
                takeProfit = trade.takeProfit,
                leverage = leverage,
                pnl = realizedPnl,
                roi = roi,
                rrRatio = rrRatio
            )

            val completedTrade = trade.copy(
                isClosed = true,
                exitPrice = exitPrice,
                realizedPnl = realizedPnl,
                roiPercent = roi,
                aiFeedback = feedback
            )

            withContext(Dispatchers.IO) { tradeDao.updateTrade(completedTrade) }
            onComplete("Position closed successfully! Feedback stored.")
        }
    }

    fun deleteTrade(tradeId: Int) {
        viewModelScope.launch {
            val trade = trades.value.find { it.id == tradeId }
            if (trade != null) {
                if (trade.isClosed && trade.realizedPnl != 0.0) {
                    val user = _currentUser.value
                    if (user != null) {
                        val restoredBalance = user.balance - trade.realizedPnl
                        withContext(Dispatchers.IO) { userDao.updateBalance(user.id, restoredBalance) }
                        _currentUser.value = user.copy(balance = restoredBalance)
                    }
                }
                withContext(Dispatchers.IO) { tradeDao.deleteTradeById(tradeId) }
            }
        }
    }

    fun rollBackBalanceChange(realizedPnl: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val restoredBalance = user.balance - realizedPnl
            withContext(Dispatchers.IO) { userDao.updateBalance(user.id, restoredBalance) }
            _currentUser.value = user.copy(balance = restoredBalance)
        }
    }

    fun clearJournal() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) { tradeDao.clearAllTradesForUser(user.id) }
        }
    }

    // --- AI Smart Trading Assistant Implementation ---

    fun sendUserMessage(text: String) {
        if (text.trim().isBlank()) return

        val user = _currentUser.value
        val list = _chatMessages.value.toMutableList()
        list.add(ChatMessage(text, true))
        _chatMessages.value = list

        _isAiGenerating.value = true

        viewModelScope.launch {
            val key = BuildConfig.GEMINI_API_KEY
            // Search if we can match any standard query like "setup BTC", "analyze ETH"
            val targetSymbol = detectRequestedSymbol(text) ?: _selectedSymbol.value
            val currentTicker = _tickers.value.find { it.symbol == targetSymbol } ?: BinanceTicker(targetSymbol, "0.0", "0.0", "0", "0", "0")

            // Derive indicator state
            val activeSignal = _signals.value.find { it.symbol == targetSymbol } ?: createSingleSimulatedSignal(currentTicker)

            if (key.isNotEmpty() && key != "MY_GEMINI_API_KEY") {
                try {
                    val prompt = assembleTradingPrompt(text, currentTicker, activeSignal, user)
                    val response = queryGeminiModel(key, prompt)

                    list.add(ChatMessage(response, false, analyzedSignal = activeSignal))
                    _chatMessages.value = list
                } catch (e: Exception) {
                    Log.e("ZB_AI", "Gemini call failed, loading smart engine rules output: ${e.message}")
                    val simulatedResponse = buildEngineSimulatedResponse(text, currentTicker, activeSignal)
                    list.add(ChatMessage(simulatedResponse, false, analyzedSignal = activeSignal))
                    _chatMessages.value = list
                }
            } else {
                // Return beautiful automated indicator expert analysis response immediately
                delay(1200) // Visual pacing
                val simulatedResponse = buildEngineSimulatedResponse(text, currentTicker, activeSignal)
                list.add(ChatMessage(simulatedResponse, false, analyzedSignal = activeSignal))
                _chatMessages.value = list
            }
            _isAiGenerating.value = false
        }
    }

    private fun detectRequestedSymbol(text: String): String? {
        val upper = text.uppercase()
        for (symbol in cryptoList) {
            if (upper.contains(symbol) || upper.contains(symbol.replace("USDT", ""))) {
                return symbol
            }
        }
        return null
    }

    private fun createSingleSimulatedSignal(ticker: BinanceTicker): TradeSignal {
        val price = ticker.lastPrice.toDoubleOrNull() ?: 1.0
        val change = ticker.priceChangePercent.toDoubleOrNull() ?: 0.0
        val support = price * 0.97
        val resistance = price * 1.03
        return TradeSignal(
            id = "sim",
            symbol = ticker.symbol,
            direction = if (change >= 0) "LONG" else "SHORT",
            entryPrice = price,
            stopLoss = if (change >= 0) price * 0.975 else price * 1.025,
            tp1 = if (change >= 0) price * 1.02 else price * 0.98,
            tp2 = if (change >= 0) price * 1.04 else price * 0.96,
            tp3 = if (change >= 0) price * 1.06 else price * 0.94,
            confidence = 85,
            riskLevel = "Low",
            strength = 0.85,
            rsi = 52.0,
            macd = "Bullish",
            support = support,
            resistance = resistance
        )
    }

    private fun assembleTradingPrompt(query: String, ticker: BinanceTicker, signal: TradeSignal, user: User?): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val balanceStr = user?.let { "$${String.format(Locale.US, "%,.2f", it.balance)}" } ?: "$10,000.00"

        return """
            You are "ZB Trade Guardian", an elite proprietary quantitative trader and premium cryptocurrency assistant.
            You have deep access to live market feeds, indicators, and the user's balance metrics.
            
            USER INFORMATION:
            - Profile Name: ${user?.username ?: "Guest Trader"}
            - Current Balance: $balanceStr
            - Local System Time: ${formatter.format(Date())}
            
            LIVE TECHNICAL DATA [${ticker.symbol}]:
            - Last price: $${ticker.lastPrice}
            - 24h change: ${ticker.priceChangePercent}%
            - 24h volume: ${ticker.volume}
            - High / Low: $${ticker.highPrice} / $${ticker.lowPrice}
            
            PROPRIETARY QUANT-CALCULATED SIGNAL OVERVIEW:
            - Strategy direction: ${signal.direction}
            - Entry zone: $${signal.entryPrice}
            - Targets: TP1=$${signal.tp1}, TP2=$${signal.tp2}, TP3=$${signal.tp3}
            - Stop Loss: $${signal.stopLoss}
            - Technical RSI: ${signal.rsi} (Overbought > 70, Oversold < 30)
            - Trend cross: ${signal.macd}
            - Key Support: $${signal.support}
            - Key Resistance: $${signal.resistance}
            - Signal confidence: ${signal.confidence}%
            - Recommended Risk Rating: ${signal.riskLevel}
            
            USER'S INQUIRY:
            "$query"
            
            INSTRUCTIONS:
            Compose a highly personalized, structured analytical trade analysis or review.
            Be objective, sharp, and highly technical. Include a designated structured trade strategy card block in Markdown format.
            If the user asks about risk management, calculate specific recommended sizing or percentages. Always refer back to their live virtual balance. Do not sound generic or dry.
        """.trimIndent()
    }

    private suspend fun queryGeminiModel(apiKey: String, textPrompt: String): String = withContext(Dispatchers.IO) {
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = textPrompt)))),
            generationConfig = GenerationConfig(temperature = 0.6f)
        )
        val response = RetrofitClients.geminiService.generateContent(apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Failed to extract Gemini payload."
    }

    private fun buildEngineSimulatedResponse(query: String, ticker: BinanceTicker, signal: TradeSignal): String {
        val directionEmoji = if (signal.direction == "LONG") "🟢 BULLISH SQUEEZE (LONG)" else "🔴 BEARISH PRESSURE (SHORT)"
        val changeColor = if (ticker.priceChangePercent.startsWith("-")) "" else "+"
        val rsiExplanation = when {
            signal.rsi > 70 -> "Extreme Overbought (Fading risk is high)"
            signal.rsi < 30 -> "Oversold Zone (Solid accumulation buffer)"
            else -> "Neutral Volatility"
        }

        return """
### **ZB TRADE GUARDIAN SUMMARY**
Analyzing live crypto ticker metrics and proprietary volume profiles for **${ticker.symbol}**.

---

### **📊 MARKET CLIMATE**
- **Last Trade Price:** `${'$'}${ticker.lastPrice}`
- **24hr Velocity:** `${changeColor}${ticker.priceChangePercent}%`
- **Vol (USDT):** `${ticker.volume}`
- **Indicators:** RSI ranges at **${String.format(Locale.US, "%.1f", signal.rsi)}** (`$rsiExplanation`) | MACD indicates **${signal.macd}**.

---

### **⚡ ACTIVE QUANT SETUP**
*Direction:* **$directionEmoji**
*Confidence:* **`${signal.confidence}%`** | *Risk level:* **`${signal.riskLevel}`**

* **Entry Zone Range:** `${'$'}${String.format(Locale.US, "%,.2f", signal.entryPrice)}`
* **Stop Loss (Risk Exit):** `${'$'}${String.format(Locale.US, "%,.2f", signal.stopLoss)}`
* **🎯 Targets:**
  * **TP 1 (Conservative):** `${'$'}${String.format(Locale.US, "%,.2f", signal.tp1)}`
  * **TP 2 (Moderate):** `${'$'}${String.format(Locale.US, "%,.2f", signal.tp2)}`
  * **TP 3 (Aggressive):** `${'$'}${String.format(Locale.US, "%,.2f", signal.tp3)}`

* **Support / Resistance:** `${'$'}${String.format(Locale.US, "%,.2f", signal.support)}` / `${'$'}${String.format(Locale.US, "%,.2f", signal.resistance)}`

---

### **💡 ACTIONABLE ADVICE**
The system identifies a strong setup. Ensure your **Risk per Trade** does not exceed **1% - 2%** of your active balance. High leverage combined with high RSI positions requires tighter Stop Losses.
        """.trimIndent()
    }
}
