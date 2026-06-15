package com.example.eventhostmodule.ui.screens.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventhostmodule.ui.components.OtpInputField
import com.example.eventhostmodule.ui.theme.OtpPrimary
import com.example.eventhostmodule.ui.theme.White
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.example.eventhostmodule.network.RetrofitClient
import com.example.eventhostmodule.data.model.*
import com.example.eventhostmodule.data.local.SharedPrefManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import kotlinx.coroutines.delay

enum class OtpFeedbackType {
    SUCCESS, ERROR
}

@Composable
fun OtpVerificationScreen(
    onBack: () -> Unit,
    onVerify: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackType by remember { mutableStateOf(OtpFeedbackType.SUCCESS) }
    var otp1 by remember { mutableStateOf("") }
    var otp2 by remember { mutableStateOf("") }
    var otp3 by remember { mutableStateOf("") }
    var otp4 by remember { mutableStateOf("") }
    var otp5 by remember { mutableStateOf("") }
    var otp6 by remember { mutableStateOf("") }
    var focusedIndex by remember { mutableIntStateOf(0) }
    var isButtonPressed by remember { mutableStateOf(false) }

    val focusRequesters = remember { List(6) { FocusRequester() } }

    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "button_scale"
    )

    val otpValues = listOf(otp1, otp2, otp3, otp4, otp5, otp6)
    val otpSetters = listOf(
        { value: String -> otp1 = value },
        { value: String -> otp2 = value },
        { value: String -> otp3 = value },
        { value: String -> otp4 = value },
        { value: String -> otp5 = value },
        { value: String -> otp6 = value }
    )

    val isOtpComplete = otp1.isNotEmpty() && otp2.isNotEmpty() && otp3.isNotEmpty() &&
            otp4.isNotEmpty() && otp5.isNotEmpty() && otp6.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onBack),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = OtpPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Back",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = OtpPrimary
                    )
                }
            }

            // Main Content - Centered
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Title
                Text(
                    text = "Enter Verification Code",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    letterSpacing = (-0.5).sp,
                    lineHeight = 38.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle
                Text(
                    text = "We sent a 6-digit code to your phone.",
                    fontSize = 17.sp,
                    color = Color.Gray,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                // OTP Input Fields
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(6) { index ->
                        Box(
                            modifier = Modifier.clickable {
                                focusedIndex = index
                                focusRequesters[index].requestFocus()
                            }
                        ) {
                            OtpInputField(
                                value = otpValues[index],
                                onValueChange = { value ->
                                    otpSetters[index](value)
                                    if (value.isNotEmpty() && index < 5) {
                                        focusedIndex = index + 1
                                        focusRequesters[index + 1].requestFocus()
                                    } else if (value.isEmpty() && index > 0) {
                                        focusedIndex = index - 1
                                        focusRequesters[index - 1].requestFocus()
                                    }
                                },
                                isFocused = focusedIndex == index,
                                focusRequester = focusRequesters[index]
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Resend OTP
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Didn't receive the code?",
                        fontSize = 15.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Resend OTP",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OtpPrimary,
                        modifier = Modifier.clickable { /* Handle resend */ }
                    )
                }
            }

            // Footer with Verify Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 32.dp)
            ) {
                AnimatedVisibility(
                    visible = feedbackMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    feedbackMessage?.let { msg ->
                        val bgColor = if (feedbackType == OtpFeedbackType.SUCCESS) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        val textColor = if (feedbackType == OtpFeedbackType.SUCCESS) Color(0xFF2E7D32) else Color(0xFFC62828)
                        val icon = if (feedbackType == OtpFeedbackType.SUCCESS) Icons.Default.CheckCircle else Icons.Default.Error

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

                Button(
                    onClick = {
                        if (isOtpComplete) {
                            scope.launch {
                                isButtonPressed = true
                                feedbackMessage = null // Clear any previous alerts
                                try {
                                    val prefManager = SharedPrefManager.getInstance(context)
                                    val pendingEmail = prefManager.getPendingEmail()
                                    if (pendingEmail == null) {
                                        feedbackType = OtpFeedbackType.ERROR
                                        feedbackMessage = "Registration session expired. Please sign up again."
                                        return@launch
                                    }

                                    val code = otp1 + otp2 + otp3 + otp4 + otp5 + otp6
                                    val response = RetrofitClient.buyerAuthService.verifyOtp(
                                        VerifyOtpRequest(pendingEmail, code)
                                    )

                                    if (response.isSuccessful && response.body() != null) {
                                        val authRes = response.body()!!
                                        prefManager.saveUser(
                                            User(
                                                id = authRes.userId,
                                                name = authRes.email.substringBefore('@'),
                                                role = Role.PROMOTER
                                            )
                                        )
                                        feedbackType = OtpFeedbackType.SUCCESS
                                        feedbackMessage = "Verification Successful!"
                                        delay(1200)
                                        feedbackMessage = null
                                        onVerify()
                                    } else {
                                        feedbackType = OtpFeedbackType.ERROR
                                        feedbackMessage = "Verification failed: Invalid OTP code"
                                    }
                                } catch (e: Exception) {
                                    feedbackType = OtpFeedbackType.ERROR
                                    feedbackMessage = "Connection Error: ${e.localizedMessage}"
                                } finally {
                                    isButtonPressed = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(buttonScale),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOtpComplete) OtpPrimary else Color.Gray.copy(alpha = 0.5f),
                        contentColor = White,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.5f),
                        disabledContentColor = White.copy(alpha = 0.7f)
                    ),
                    enabled = isOtpComplete
                ) {
                    Text(
                        text = "Verify",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
