package com.example.eventhostmodule.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.eventhostmodule.data.local.SharedPrefManager
import com.example.eventhostmodule.data.model.*
import com.example.eventhostmodule.network.RetrofitClient
import com.example.eventhostmodule.ui.components.LoginTextField
import com.example.eventhostmodule.ui.theme.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class FeedbackType {
    SUCCESS, ERROR
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUpSuccess: () -> Unit,
    defaultToPhone: Boolean = false
) {
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackType by remember { mutableStateOf(FeedbackType.SUCCESS) }
    var isLoginMode by remember { mutableStateOf(true) }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isButtonPressed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
    }
    val googleSignInClient = remember(context) { GoogleSignIn.getClient(context, gso) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val email = account.email
            val name = account.displayName

            if (email != null && name != null) {
                scope.launch {
                    isButtonPressed = true
                    feedbackMessage = null
                    try {
                        val response = RetrofitClient.buyerAuthService.googleLogin(
                            GoogleLoginRequest(email, name)
                        )
                        if (response.isSuccessful && response.body() != null) {
                            val authRes = response.body()!!
                            val prefManager = SharedPrefManager.getInstance(context)
                            prefManager.saveUser(
                                User(
                                    id = authRes.userId,
                                    name = authRes.email.substringBefore('@'),
                                    role = Role.PROMOTER
                                )
                            )
                            feedbackType = FeedbackType.SUCCESS
                            feedbackMessage = "Google Login successful!"
                            delay(1200)
                            feedbackMessage = null
                            onLoginSuccess()
                        } else {
                            feedbackType = FeedbackType.ERROR
                            feedbackMessage = "Google Login failed: Server error"
                        }
                    } catch (e: Exception) {
                        feedbackType = FeedbackType.ERROR
                        feedbackMessage = "Connection Error: ${e.localizedMessage}"
                    } finally {
                        isButtonPressed = false
                    }
                }
            }
        } catch (e: ApiException) {
            feedbackType = FeedbackType.ERROR
            feedbackMessage = "Google sign-in failed"
        }
    }

    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed) 0.98f else 1f,
        animationSpec = tween(100),
        label = "button_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp)) // Reduced from 48

            // Icon
            Box(
                modifier = Modifier
                    .size(56.dp) // Reduced from 64
                    .align(Alignment.CenterHorizontally)
                    .background(
                        LoginPrimary.copy(alpha = 0.1f),
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = LoginPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp)) // Reduced

            // Title
            Text(
                if (isLoginMode) "Log In" else "Sign Up",
                fontSize = 28.sp, // Slightly smaller
                fontWeight = FontWeight.Bold,
                color = LoginTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                "Let's get started by setting up your profile.",
                fontSize = 14.sp,
                color = LoginTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(LoginInputBg, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(
                                if (isLoginMode) White else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { isLoginMode = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Log In",
                            color = if (isLoginMode) LoginPrimary else LoginTextTertiary)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(
                                if (!isLoginMode) White else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { isLoginMode = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sign Up",
                            color = if (!isLoginMode) LoginPrimary else LoginTextTertiary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Inputs
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Column {
                    Text(
                        "Phone Number / Email",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoginTextPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LoginTextField(
                        value = emailOrPhone,
                        onValueChange = { emailOrPhone = it },
                        label = "",
                        placeholder = "Enter your phone or email",
                        leadingIcon = Icons.Default.Person,
                        keyboardType = KeyboardType.Email
                    )
                }

                Column {
                    Text(
                        "Password",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoginTextPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LoginTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "",
                        placeholder = "Password",
                        leadingIcon = Icons.Default.Lock,
                        trailingIcon = {
                            Icon(
                                imageVector = if (isPasswordVisible)
                                    Icons.Default.VisibilityOff
                                else Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.clickable {
                                    isPasswordVisible = !isPasswordVisible
                                }
                            )
                        },
                        isPassword = true,
                        isPasswordVisible = isPasswordVisible
                    )
                }
            }

            AnimatedVisibility(
                visible = feedbackMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                feedbackMessage?.let { msg ->
                    val bgColor = if (feedbackType == FeedbackType.SUCCESS) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    val textColor = if (feedbackType == FeedbackType.SUCCESS) Color(0xFF2E7D32) else Color(0xFFC62828)
                    val icon = if (feedbackType == FeedbackType.SUCCESS) Icons.Default.CheckCircle else Icons.Default.Error

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgColor, RoundedCornerShape(12.dp))
                            .border(1.dp, textColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = msg,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Action Button (Login/Sign Up)
            Button(
                onClick = {
                    if (emailOrPhone.isBlank() || password.isBlank()) {
                        feedbackMessage = "Please fill all fields"
                        feedbackType = FeedbackType.ERROR
                        return@Button
                    }
                    scope.launch {
                        isButtonPressed = true
                        feedbackMessage = null
                        try {
                            if (isLoginMode) {
                                val response = RetrofitClient.buyerAuthService.login(
                                    LoginRequest(emailOrPhone, password)
                                )
                                if (response.isSuccessful && response.body() != null) {
                                    val authRes = response.body()!!
                                    val prefManager = SharedPrefManager.getInstance(context)
                                    prefManager.saveUser(
                                        User(
                                            id = authRes.userId,
                                            name = authRes.email.substringBefore('@'),
                                            role = Role.PROMOTER
                                        )
                                    )
                                    feedbackType = FeedbackType.SUCCESS
                                    feedbackMessage = "Login successful!"
                                    delay(1200)
                                    feedbackMessage = null
                                    onLoginSuccess()
                                } else {
                                    feedbackType = FeedbackType.ERROR
                                    feedbackMessage = "Login failed: Invalid credentials"
                                }
                            } else {
                                val response = RetrofitClient.buyerAuthService.sendOtp(
                                    SendOtpRequest(emailOrPhone, password)
                                )
                                if (response.isSuccessful && response.body() != null) {
                                    val prefManager = SharedPrefManager.getInstance(context)
                                    prefManager.savePendingEmail(emailOrPhone)
                                    feedbackType = FeedbackType.SUCCESS
                                    feedbackMessage = "OTP code '123456' sent to email"
                                    delay(1200)
                                    feedbackMessage = null
                                    onSignUpSuccess()
                                } else {
                                    feedbackType = FeedbackType.ERROR
                                    feedbackMessage = "Signup failed: Email already registered"
                                }
                            }
                        } catch (e: Exception) {
                            feedbackType = FeedbackType.ERROR
                            feedbackMessage = "Connection Error: ${e.localizedMessage}"
                        } finally {
                            isButtonPressed = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .scale(buttonScale),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(LoginPrimary)
            ) {
                Text(
                    text = if (isLoginMode) "Login" else "Sign Up",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Divider "OR"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(LoginInputBg))
                Text(
                    text = "OR",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = LoginTextTertiary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(modifier = Modifier.weight(1f).height(1.dp).background(LoginInputBg))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google Sign In Button
            OutlinedButton(
                onClick = {
                    feedbackMessage = null
                    launcher.launch(googleSignInClient.signInIntent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LoginPrimary.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LoginPrimary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            style = androidx.compose.ui.text.TextStyle(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = LoginPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Continue with Google",
                        fontWeight = FontWeight.SemiBold,
                        color = LoginTextPrimary,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}