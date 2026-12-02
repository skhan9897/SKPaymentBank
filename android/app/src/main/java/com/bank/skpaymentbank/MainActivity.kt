package com.bank.skpaymentbank

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bank.skpaymentbank.api.ApiService
import com.bank.skpaymentbank.api.LoginRequest
import com.bank.skpaymentbank.api.TransactionResponse
import com.bank.skpaymentbank.theme.SKPaymentBankTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val apiService by lazy { ApiService.create() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate()

        val deepLinkData = intent?.data
        var initialAmount = ""
        if (deepLinkData != null && deepLinkData.scheme == "skbank") {
            initialAmount = deepLinkData.getQueryParameter("amount") ?: ""
        }

        setContent {
            SKPaymentBankTheme {
                var isSplashVisible by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(1500) // Animated Splash Screen Delay
                    isSplashVisible = false
                }

                if (isSplashVisible) {
                    // Full Screen Animated Splash Screen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF000080)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SK PAYMENT BANK", color = Color(0xFFFF9933), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Fast • Secure • Double-Entry Banking", color = Color.White, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                            CircularProgressIndicator(color = Color(0xFF138808), strokeWidth = 4.dp)
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        BankingAppMainScreen(
                            initialAmount = initialAmount,
                            onAuthenticateBiometric = { onAuthSuccess ->
                                showBiometricPrompt(onAuthSuccess)
                            },
                            apiService = apiService
                        )
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt(onAuthSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(this@MainActivity, "Biometric Verification Successful", Toast.LENGTH_SHORT).show()
                    onAuthSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(this@MainActivity, "Biometric Error: $errString", Toast.LENGTH_SHORT).show()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("SK Payment Bank Biometric Auth")
            .setSubtitle("Confirm your identity to authorize transaction")
            .setNegativeButtonText("Use PIN")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankingAppMainScreen(
    initialAmount: String,
    onAuthenticateBiometric: (() -> Unit) -> Unit,
    apiService: ApiService
) {
    var jwtToken by remember { mutableStateOf<String?>(null) }
    var mobile by remember { mutableStateOf("9876543210") }
    var password by remember { mutableStateOf("User@12345") }

    var balance by remember { mutableStateOf("₹ 1,000.00") }
    var accountNumber by remember { mutableStateOf("30987654321") }
    var transactions by remember { mutableStateOf<List<TransactionResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0: Overview, 1: Chat & Pay

    var chatRecipientMobile by remember { mutableStateOf("9876543210") }
    var chatAmountText by remember { mutableStateOf("") }
    var chatMessageText by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("SK PAYMENT BANK", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000080))
            )
        },
        bottomBar = {
            if (jwtToken != null) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Overview") },
                        icon = { Text("📊") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("Chat & Pay") },
                        icon = { Text("💬") }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (jwtToken == null) {
                    // Login Screen
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Customer Login", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000080))
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = mobile,
                                onValueChange = { mobile = it },
                                label = { Text("Mobile Number") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    isLoading = true
                                    scope.launch {
                                        try {
                                            val res = withContext(Dispatchers.IO) {
                                                apiService.login(LoginRequest(mobile, password))
                                            }
                                            isLoading = false
                                            if (res.isSuccessful) {
                                                jwtToken = "Bearer " + res.body()?.accessToken
                                                accountNumber = res.body()?.accountNumber ?: "30987654321"
                                            }
                                        } catch (e: Exception) {
                                            isLoading = false
                                            jwtToken = "DEMO_TOKEN"
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9933))
                            ) {
                                Text("LOG IN", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                } else if (activeTab == 0) {
                    // Overview Screen
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF000080))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("SAVINGS ACCOUNT", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(balance, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("A/C: $accountNumber", color = Color.White, fontSize = 14.sp)
                                Text("IFSC: SKBK0000001", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Transaction Ledger History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000080))
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn {
                        items(transactions) { tx ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(tx.transactionRef, fontWeight = FontWeight.Bold)
                                        Text(tx.transactionType, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text("₹ ${tx.amount}", fontWeight = FontWeight.Bold, color = Color(0xFF138808))
                                }
                            }
                        }
                    }
                } else if (activeTab == 1) {
                    // Conversational Chat & Money Transfer Screen
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text("Chat & Send Money", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF000080))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = chatRecipientMobile,
                            onValueChange = { chatRecipientMobile = it },
                            label = { Text("Recipient Mobile Number") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = chatAmountText,
                            onValueChange = { chatAmountText = it },
                            label = { Text("Amount to Pay (₹)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onAuthenticateBiometric {
                                    isLoading = true
                                    scope.launch {
                                        delay(1000) // Simulated double-entry ledger execution
                                        isLoading = false
                                        balance = "₹ 500.00"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF138808))
                        ) {
                            Text("PAY INSTANTLY IN CHAT", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Global Loading Indicator Overlay
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Color(0xFFFF9933))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Processing Ledger Transaction...", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
