package com.saavan.music.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.facebook.login.LoginManager
import com.saavan.music.R
import com.saavan.music.data.ApiClient
import com.saavan.music.data.Genre
import com.saavan.music.data.GenreSaveBody
import com.saavan.music.data.OtpRequestBody
import com.saavan.music.data.OtpRequest
import com.saavan.music.data.SessionStore
import com.saavan.music.ui.BackButton
import com.saavan.music.ui.BrandRow
import com.saavan.music.ui.Logo
import com.saavan.music.ui.PillTag
import com.saavan.music.ui.SaavanBackground
import com.saavan.music.ui.SaavanCard
import com.saavan.music.ui.theme.Blue
import com.saavan.music.ui.theme.Card
import com.saavan.music.ui.theme.CardBorder
import com.saavan.music.ui.theme.CardSoft
import com.saavan.music.ui.theme.Green
import com.saavan.music.ui.theme.Lavender
import com.saavan.music.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.saavan.music.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SaavanField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    label: String? = null,
) {
    Column(modifier) {
        if (label != null) {
            Text(label, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.7f), fontSize = 14.sp) },
            leadingIcon = leading?.let { { Icon(it, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp)) } },
            trailingIcon = trailing,
            singleLine = singleLine,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 15.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSoft,
                unfocusedContainerColor = CardSoft,
                focusedBorderColor = Blue.copy(alpha = 0.7f),
                unfocusedBorderColor = CardBorder,
                cursorColor = Blue,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            )
        )
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White, disabledContainerColor = Blue.copy(alpha = 0.4f)),
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Card, contentColor = TextPrimary, disabledContainerColor = Card.copy(alpha = 0.5f), disabledContentColor = TextSecondary),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SocialButton(label: String, icon: @Composable () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) Card else Card.copy(alpha = 0.5f))
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(Modifier.width(8.dp))
        Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SplashScreen(onStart: () -> Unit, onSignIn: () -> Unit) {
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible.value = true }
    val alpha by animateFloatAsState(targetValue = if (visible.value) 1f else 0f, animationSpec = tween(800), label = "splashAlpha")
    val scale by animateFloatAsState(targetValue = if (visible.value) 1f else 0.6f, animationSpec = tween(900, easing = FastOutSlowInEasing), label = "splashScale")
    val slideUp by animateFloatAsState(targetValue = if (visible.value) 0f else 40f, animationSpec = tween(800, easing = FastOutSlowInEasing), label = "splashSlide")
    val titleAlpha by animateFloatAsState(targetValue = if (visible.value) 1f else 0f, animationSpec = tween(700, delayMillis = 260, easing = FastOutSlowInEasing), label = "titleAlpha")
    val titleRise by animateFloatAsState(targetValue = if (visible.value) 0f else 24f, animationSpec = tween(700, delayMillis = 260, easing = FastOutSlowInEasing), label = "titleRise")

    val pulse = rememberInfiniteTransition(label = "splashPulse")
    val glow by pulse.animateFloat(0.9f, 1.12f, infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
    val orbit by pulse.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "orbit")
    val orbitBack by pulse.animateFloat(360f, 0f, infiniteRepeatable(tween(13000, easing = LinearEasing)), label = "orbitBack")
    val eq by pulse.animateFloat(0.35f, 1f, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "eq")

    SaavanBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).graphicsLayer { this.alpha = alpha; this.translationY = slideUp }) {
            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF141B2C)).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Blue))
                Spacer(Modifier.width(7.dp))
                Text(stringResource(R.string.splash_quality), color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                    // Rotating outer ring with an orbiting accent dot.
                    Box(Modifier.size(228.dp).graphicsLayer { rotationZ = orbit }) {
                        Box(Modifier.size(228.dp).clip(CircleShape).border(1.dp, Color(0xFF2A3350), CircleShape))
                        Box(Modifier.align(Alignment.TopCenter).size(9.dp).clip(CircleShape).background(Blue))
                    }
                    // Counter-rotating inner ring with a second accent dot.
                    Box(Modifier.size(198.dp).graphicsLayer { rotationZ = orbitBack }) {
                        Box(Modifier.size(198.dp).clip(CircleShape).border(1.dp, Color(0xFF23345E), CircleShape))
                        Box(Modifier.align(Alignment.BottomCenter).size(6.dp).clip(CircleShape).background(Lavender))
                    }
                    // Pulsing core glow behind the logo note.
                    Box(
                        Modifier.size(156.dp).graphicsLayer { scaleX = glow; scaleY = glow }.clip(CircleShape).background(
                            Brush.radialGradient(listOf(Color(0xFF342A78), Color(0xFF161A3A)))
                        ).border(1.dp, Color(0xFF3B3A8A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Green, modifier = Modifier.size(84.dp).graphicsLayer { scaleX = scale; scaleY = scale })
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().graphicsLayer { this.alpha = titleAlpha; this.translationY = titleRise }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.splash_title), color = TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    PillTag(stringResource(R.string.splash_tag), Blue)
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.splash_subtitle), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        // Live equalizer bars.
                        listOf(0.5f, 1f, 0.7f, 0.9f).forEach { f ->
                            Box(Modifier.padding(horizontal = 1.5.dp).width(3.dp).height((14 * f).dp).graphicsLayer { scaleY = eq }.clip(RoundedCornerShape(2.dp)).background(Blue))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.splash_spatial), color = TextPrimary, fontSize = 10.sp, letterSpacing = 1.2.sp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            PrimaryButton(stringResource(R.string.splash_start), onClick = onStart)
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.splash_signin),
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onSignIn).padding(bottom = 18.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun LoginScreen(onBack: () -> Unit, onSignUp: () -> Unit, onSuccess: (isNewUser: Boolean) -> Unit, onOpenPrivacy: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var googleMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val googleConfigured = context.getString(R.string.google_web_client_id) != "YOUR_GOOGLE_WEB_CLIENT_ID"
    val facebookConfigured = context.getString(R.string.facebook_app_id) != "YOUR_FACEBOOK_APP_ID"
    val fbCallbackManager = rememberFacebookLoginCallback { token, error ->
        if (token != null) {
            scope.launch {
                loading = true
                googleMessage = null
                try {
                    val tokens = ApiClient.api.facebookSignIn(mapOf("accessToken" to token))
                    SessionStore.saveTokens(tokens, null)
                    googleMessage = "Facebook sign-in successful."
                    onSuccess(false)
                } catch (e: Exception) {
                    googleMessage = context.getString(R.string.login_failed_fb, e.message ?: context.getString(R.string.login_waiting))
                } finally {
                    loading = false
                }
            }
        } else {
            googleMessage = context.getString(R.string.login_failed_fb, error ?: "unknown error")
        }
    }
    var tab by remember { mutableStateOf(0) }
    var phone by remember { mutableStateOf("+91") }
    var email by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var otp by remember { mutableStateOf("") }
    var requestId by remember { mutableStateOf<Long?>(null) }

    SaavanBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.weight(1f))
                var langExpanded by remember { mutableStateOf(false) }
                var selectedLang by remember { mutableStateOf(SessionStore.language) }
                Box {
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(50)).clickable { langExpanded = true }.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(selectedLang.take(2).uppercase(), color = TextPrimary, fontSize = 12.sp)
                    }
                    androidx.compose.material3.DropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }) {
                        worldLanguages.forEach { (code, name) ->
                            androidx.compose.material3.DropdownMenuItem(text = { Text(name) }, onClick = {
                                selectedLang = name
                                (context as? android.app.Activity)?.let { com.saavan.music.LocaleHelper.applyAndRecreate(it, name) }
                                langExpanded = false
                            })
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            SaavanCard(Modifier.fillMaxWidth(), color = Color(0xFF141726), borderColor = CardBorder, corner = 22.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1B1648)).border(1.dp, Color(0xFF3B3F7A), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Saavan", tint = Green, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(R.string.login_quality), color = Color(0xFF8FB0FF), fontSize = 10.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.login_title), color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.login_subtitle), color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFF121622)).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(4.dp)) {
                listOf(stringResource(R.string.login_tab_phone), stringResource(R.string.login_tab_email)).forEachIndexed { i, label ->
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (tab == i) Blue else Color.Transparent).clickable { tab = i; otpSent = false; message = null }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(label, color = if (tab == i) Color.White else TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                }
            }
            Spacer(Modifier.height(14.dp))
            if (tab == 0) {
                SaavanField(phone, { phone = it.filter { ch -> ch.isDigit() || ch == '+' } }, stringResource(R.string.login_phone_hint), leading = Icons.Rounded.Phone, keyboardType = KeyboardType.Phone)
            } else {
                SaavanField(email, { email = it }, stringResource(R.string.login_email_hint), leading = Icons.Rounded.Email, keyboardType = KeyboardType.Email)
            }
            if (otpSent) {
                Spacer(Modifier.height(12.dp))
                SaavanField(otp, { otp = it.filter { ch -> ch.isDigit() } }, stringResource(R.string.login_otp_hint), leading = Icons.Rounded.Lock, keyboardType = KeyboardType.Number)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onOpenPrivacy() }) {
                val accepted = SessionStore.privacyAccepted
                Box(Modifier.size(18.dp).clip(CircleShape).background(if (accepted) Blue else Color.Transparent).border(1.dp, if (accepted) Blue else TextSecondary, CircleShape), contentAlignment = Alignment.Center) {
                    if (accepted) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(if (accepted) stringResource(R.string.login_agree) else "Read the Privacy Policy fully to continue", color = Color(0xFFB9C5DB), fontSize = 11.sp)
            }
            message?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (it.startsWith("Error")) Color(0xFFFF8A8A) else Green, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = if (loading) stringResource(R.string.login_waiting) else if (otpSent) stringResource(R.string.login_verify) else stringResource(R.string.login_send_code),
                enabled = !loading && SessionStore.privacyAccepted,
            ) {
                scope.launch {
                    loading = true
                    message = null
                    try {
                        if (tab == 1) {
                            message = "Error: Email sign-in is coming soon. Please sign in with your phone number."
                        } else if (!otpSent) {
                            val res = ApiClient.api.requestOtp(OtpRequest(phone))
                            requestId = res.requestId
                            otpSent = true
                            if (res.otp != null) otp = res.otp
                            message = if (res.otp != null) context.getString(R.string.login_otp_shown, res.otp, res.requestId) else context.getString(R.string.login_otp_sent, res.requestId)
                        } else {
                            val tokens = ApiClient.api.verifyOtp(OtpRequestBody(phone, otp, requestId))
                            SessionStore.saveTokens(tokens, phone)
                            val isNewUser = !SessionStore.onboarded
                            onSuccess(isNewUser)
                        }
                    } catch (e: Exception) {
                        message = "Error: " + (e.message ?: "network problem, try again")
                    } finally {
                        loading = false
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(CardBorder))
                Text(stringResource(R.string.login_or), color = TextSecondary, fontSize = 10.sp)
                Box(Modifier.weight(1f).height(1.dp).background(CardBorder))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SocialButton(stringResource(R.string.login_google), icon = {
                    androidx.compose.material3.Icon(painter = androidx.compose.ui.res.painterResource(id = com.saavan.music.R.drawable.ic_google), contentDescription = "Google", tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                }, Modifier.weight(1f), enabled = googleConfigured) {
                    if (!SessionStore.privacyAccepted) { onOpenPrivacy(); return@SocialButton }
                    if (!googleConfigured) { googleMessage = context.getString(R.string.signup_not_configured_google); return@SocialButton }
                    scope.launch {
                        loading = true
                        googleMessage = null
                        try {
                            val result = signInWithGoogle(context, context.getString(R.string.google_web_client_id))
                            val tokens = ApiClient.api.googleSignIn(mapOf("idToken" to result.idToken))
                            SessionStore.saveTokens(tokens, result.email)
                            googleMessage = "Signed in as ${result.email}"
                            onSuccess(false)
                        } catch (e: Exception) {
                            val msg = e.message ?: ""
                            googleMessage = if (msg.contains("cancel", ignoreCase = true)) {
                                context.getString(R.string.login_failed_google_cancel)
                            } else {
                                context.getString(R.string.login_failed_google, msg.ifBlank { context.getString(R.string.login_waiting) })
                            }
                        } finally {
                            loading = false
                        }
                    }
                }
                SocialButton(stringResource(R.string.login_facebook), icon = {
                    androidx.compose.material3.Icon(painter = androidx.compose.ui.res.painterResource(id = com.saavan.music.R.drawable.ic_facebook), contentDescription = "Facebook", tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                }, Modifier.weight(1f), enabled = facebookConfigured) {
                    if (!SessionStore.privacyAccepted) { onOpenPrivacy(); return@SocialButton }
                    if (!facebookConfigured) { googleMessage = context.getString(R.string.signup_not_configured_fb); return@SocialButton }
                    ensureFacebookInitialized(context)
                    LoginManager.getInstance().logInWithReadPermissions(
                        context as android.app.Activity,
                        listOf("email", "public_profile")
                    )
                }
            }
            googleMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (it.contains("failed") || it.contains("Failed")) Color(0xFFFF8A8A) else Green, fontSize = 12.sp)
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.login_new_user).trim(), color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.login_create_account), color = Color(0xFF8FB0FF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onSignUp))
            }
            Spacer(Modifier.height(40.dp))
            Text(stringResource(R.string.login_terms), color = TextSecondary, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp))
        }
    }
}

@Composable
fun SignUpScreen(onBack: () -> Unit, onSignIn: () -> Unit, onCreated: (String) -> Unit, onSuccess: (isNewUser: Boolean) -> Unit = {}, onOpenPrivacy: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var socialMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val googleConfigured = context.getString(R.string.google_web_client_id) != "YOUR_GOOGLE_WEB_CLIENT_ID"
    val facebookConfigured = context.getString(R.string.facebook_app_id) != "YOUR_FACEBOOK_APP_ID"
    val fbCallbackManager = rememberFacebookLoginCallback { token, error ->
        if (token != null) {
            scope.launch {
                loading = true
                socialMessage = null
                try {
                    val tokens = ApiClient.api.facebookSignIn(mapOf("accessToken" to token))
                    SessionStore.saveTokens(tokens, null)
                    socialMessage = "Facebook sign-up successful."
                    onSuccess(true)
                } catch (e: Exception) {
                    socialMessage = context.getString(R.string.signup_failed_fb, e.message ?: context.getString(R.string.signup_waiting))
                } finally {
                    loading = false
                }
            }
        } else {
            socialMessage = context.getString(R.string.signup_failed_fb, error ?: "unknown error")
        }
    }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    SaavanBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.weight(1f))
                Row(Modifier.clip(RoundedCornerShape(50)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("256-Bit Encrypted", color = TextPrimary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            SaavanCard(Modifier.fillMaxWidth(), color = Color(0xFF141726), borderColor = CardBorder, corner = 22.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1B1648)).border(1.dp, Color(0xFF3B3F7A), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Saavan", tint = Green, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(R.string.signup_quality), color = Color(0xFF8FB0FF), fontSize = 10.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.signup_title), color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.signup_subtitle), color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            SaavanField(name, { name = it }, stringResource(R.string.signup_name_hint), leading = Icons.Rounded.Person)
            Spacer(Modifier.height(10.dp))
            SaavanField(email, { email = it }, stringResource(R.string.signup_email_hint), leading = Icons.Rounded.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(10.dp))
            SaavanField(phone, { phone = it.filter { ch -> ch.isDigit() || ch == '+' } }, stringResource(R.string.signup_phone_hint), leading = Icons.Rounded.Phone, keyboardType = KeyboardType.Phone)
            Spacer(Modifier.height(10.dp))
            SaavanField(
                password, { password = it }, stringResource(R.string.signup_password_hint), leading = Icons.Rounded.Lock, keyboardType = KeyboardType.Password,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = "Show password", tint = TextSecondary)
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onOpenPrivacy() }) {
                val accepted = SessionStore.privacyAccepted
                Box(Modifier.size(18.dp).clip(CircleShape).background(if (accepted) Blue else Color.Transparent).border(1.dp, if (accepted) Blue else TextSecondary, CircleShape), contentAlignment = Alignment.Center) {
                    if (accepted) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(if (accepted) stringResource(R.string.login_agree) else "Read the Privacy Policy fully to continue", color = Color(0xFFB9C5DB), fontSize = 11.sp)
            }
            message?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (it.startsWith("Error")) Color(0xFFFF8A8A) else Green, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(if (loading) stringResource(R.string.signup_waiting) else stringResource(R.string.signup_create), enabled = !loading && SessionStore.privacyAccepted) {
                scope.launch {
                    loading = true
                    message = null
                    try {
                        if (name.isBlank()) {
                            message = context.getString(R.string.signup_err_name)
                        } else if (phone.length < 10) {
                            message = context.getString(R.string.signup_err_phone)
                        } else {
                            SessionStore.name = name
                            SessionStore.email = email
                            // Phone is verified with OTP on the sign-in screen, so no OTP request is
                            // started here (this avoids the 60s resend cooldown on the next screen).
                            onCreated(phone)
                        }
                    } catch (e: Exception) {
                        message = "Error: " + (e.message ?: "network problem, try again")
                    } finally {
                        loading = false
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(CardBorder))
                Text(stringResource(R.string.signup_or), color = TextSecondary, fontSize = 10.sp)
                Box(Modifier.weight(1f).height(1.dp).background(CardBorder))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SocialButton(stringResource(R.string.login_google), icon = {
                    androidx.compose.material3.Icon(painter = androidx.compose.ui.res.painterResource(id = com.saavan.music.R.drawable.ic_google), contentDescription = "Google", tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                }, Modifier.weight(1f), enabled = googleConfigured) {
                    if (!SessionStore.privacyAccepted) { onOpenPrivacy(); return@SocialButton }
                    if (!googleConfigured) { socialMessage = context.getString(R.string.signup_not_configured_google); return@SocialButton }
                    scope.launch {
                        loading = true
                        socialMessage = null
                        try {
                            val result = signInWithGoogle(context, context.getString(R.string.google_web_client_id))
                            val tokens = ApiClient.api.googleSignIn(mapOf("idToken" to result.idToken))
                            SessionStore.saveTokens(tokens, result.email)
                            socialMessage = "Signed up as ${result.email}"
                            onSuccess(true)
                        } catch (e: Exception) {
                            val msg = e.message ?: ""
                            socialMessage = if (msg.contains("cancel", ignoreCase = true)) {
                                context.getString(R.string.signup_failed_google_cancel)
                            } else {
                                context.getString(R.string.signup_failed_google, msg.ifBlank { context.getString(R.string.signup_waiting) })
                            }
                        } finally {
                            loading = false
                        }
                    }
                }
                SocialButton(stringResource(R.string.login_facebook), icon = {
                    androidx.compose.material3.Icon(painter = androidx.compose.ui.res.painterResource(id = com.saavan.music.R.drawable.ic_facebook), contentDescription = "Facebook", tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                }, Modifier.weight(1f), enabled = facebookConfigured) {
                    if (!SessionStore.privacyAccepted) { onOpenPrivacy(); return@SocialButton }
                    if (!facebookConfigured) { socialMessage = context.getString(R.string.signup_not_configured_fb); return@SocialButton }
                    ensureFacebookInitialized(context)
                    LoginManager.getInstance().logInWithReadPermissions(
                        context as android.app.Activity,
                        listOf("email", "public_profile")
                    )
                }
            }
            socialMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (it.contains("failed") || it.contains("Failed")) Color(0xFFFF8A8A) else Green, fontSize = 12.sp)
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.signup_have_account).trim(), color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.signup_signin), color = Color(0xFF8FB0FF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onSignIn))
            }
            Spacer(Modifier.height(30.dp))
            Text(stringResource(R.string.signup_terms), color = TextSecondary, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp))
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit, onAccept: () -> Unit, onSignUp: () -> Unit) {
    val scroll = rememberScrollState()
    val readAll by remember { derivedStateOf { scroll.maxValue > 0 && scroll.value >= scroll.maxValue - 60 } }
    SaavanBackground {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.weight(1f))
                Logo(28.dp)
                Spacer(Modifier.width(8.dp))
                Text("Privacy Policy", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            SaavanCard(Modifier.fillMaxWidth(), color = Color(0xFF241A58), borderColor = Color(0xFF3D3287)) {
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        PillTag("256-Bit Protected", Color(0xFF6D8BFF))
                        Spacer(Modifier.weight(1f))
                        Text("Updated Dec 2026", color = TextSecondary, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Your music & privacy, protected", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Saavan Music is built with 256-bit enhanced protection from the ground up. We collect only what is needed to stream 24-bit lossless audio, sync your library across devices, and keep your account secure. We never sell your personal data.", color = Color(0xFFC3CBE0), fontSize = 12.sp, lineHeight = 19.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            SaavanCard(Modifier.fillMaxWidth()) {
                Column {
                    Text("About Saavan Music", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Saavan is a next-generation music and podcast streaming app engineered for studio-grade sound without ads or interruptions.", color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillTag("24-Bit Lossless")
                        PillTag("Live Synced Lyrics")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillTag("Global Podcasts", Green)
                        PillTag("3D Sound Haptics", Lavender)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PrivacySection("1. 256-Bit Enhanced Protection", "Every sign-in, OTP verification, and library sync runs over 256-bit TLS 1.3 encryption. Your account credentials, saved playlists, and offline downloads are protected at rest with AES-256 encryption—with zero third-party ad tracking.")
            Spacer(Modifier.height(10.dp))
            PrivacySection("2. Information We Collect", "We collect your name, email address, and phone number when you create an account, along with your selected music genres, liked tracks, playlists, and playback diagnostics.")
            Spacer(Modifier.height(10.dp))
            PrivacySection("3. How We Use Your Data", "Your data powers personalized mixes, time-synced lyrics, offline downloads, and seamless handoff between your phone, web player, and desktop app.")
            Spacer(Modifier.height(10.dp))
            PrivacySection("4. Your Rights & Controls", "You can update your personal info, pause listening history, manage offline downloads, sign out of all devices, or permanently delete your account anytime from Profile & Settings.")
            Spacer(Modifier.height(14.dp))
            Text(
                if (readAll) "You have read the full Privacy Policy. You can continue now." else "Scroll to the end to unlock the Accept button.",
                color = if (readAll) Green else TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            PrimaryButton("I Understand & Accept", enabled = readAll, onClick = {
                SessionStore.privacyAccepted = true
                onAccept()
            })
            Spacer(Modifier.height(10.dp))
            OutlineButton("Continue to Sign Up", enabled = readAll, onClick = {
                SessionStore.privacyAccepted = true
                onSignUp()
            })
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PrivacySection(title: String, body: String) {
    SaavanCard(Modifier.fillMaxWidth(), corner = 18.dp) {
        Column {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private val worldLanguages = listOf(
    "af" to "Afrikaans", "sq" to "Albanian", "am" to "Amharic", "ar" to "Arabic", "hy" to "Armenian",
    "az" to "Azerbaijani", "eu" to "Basque", "be" to "Belarusian", "bn" to "Bengali", "bs" to "Bosnian",
    "bg" to "Bulgarian", "ca" to "Catalan", "ceb" to "Cebuano", "ny" to "Chichewa", "zh-CN" to "Chinese (Simplified)",
    "zh-TW" to "Chinese (Traditional)", "co" to "Corsican", "hr" to "Croatian", "cs" to "Czech", "da" to "Danish",
    "nl" to "Dutch", "en" to "English", "eo" to "Esperanto", "et" to "Estonian", "tl" to "Filipino", "fi" to "Finnish",
    "fr" to "French", "fy" to "Frisian", "gl" to "Galician", "ka" to "Georgian", "de" to "German", "el" to "Greek",
    "gu" to "Gujarati", "ht" to "Haitian Creole", "ha" to "Hausa", "haw" to "Hawaiian", "iw" to "Hebrew", "hi" to "Hindi",
    "hmn" to "Hmong", "hu" to "Hungarian", "is" to "Icelandic", "ig" to "Igbo", "id" to "Indonesian", "ga" to "Irish",
    "it" to "Italian", "ja" to "Japanese", "jw" to "Javanese", "kn" to "Kannada", "kk" to "Kazakh", "km" to "Khmer",
    "ko" to "Korean", "ku" to "Kurdish", "ky" to "Kyrgyz", "lo" to "Lao", "la" to "Latin", "lv" to "Latvian",
    "lt" to "Lithuanian", "lb" to "Luxembourgish", "mk" to "Macedonian", "mg" to "Malagasy", "ms" to "Malay",
    "ml" to "Malayalam", "mt" to "Maltese", "mi" to "Maori", "mr" to "Marathi", "mn" to "Mongolian", "my" to "Myanmar",
    "ne" to "Nepali", "no" to "Norwegian", "or" to "Odia", "ps" to "Pashto", "fa" to "Persian", "pl" to "Polish",
    "pt" to "Portuguese", "pa" to "Punjabi", "ro" to "Romanian", "ru" to "Russian", "sm" to "Samoan", "gd" to "Scots Gaelic",
    "sr" to "Serbian", "st" to "Sesotho", "sn" to "Shona", "sd" to "Sindhi", "si" to "Sinhala", "sk" to "Slovak",
    "sl" to "Slovenian", "so" to "Somali", "es" to "Spanish", "su" to "Sundanese", "sw" to "Swahili", "sv" to "Swedish",
    "tg" to "Tajik", "ta" to "Tamil", "te" to "Telugu", "th" to "Thai", "tr" to "Turkish", "uk" to "Ukrainian",
    "ur" to "Urdu", "ug" to "Uyghur", "uz" to "Uzbek", "vi" to "Vietnamese", "cy" to "Welsh", "xh" to "Xhosa",
    "yi" to "Yiddish", "yo" to "Yoruba", "zu" to "Zulu"
)

private val vibeChips = listOf(
    "Bollywood" to "♪", "Electronic" to "▮▮", "Jazz" to "▥", "Punjabi" to "ϟ",
    "Lo-Fi Beats" to "◉", "Hip-Hop" to "♩", "Indie India" to "◎", "Sufi & Ghazal" to "✦",
    "Deep Focus" to "◎", "Late Night" to "☾"
)

@Composable
fun CategoriesScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    val selected = remember { mutableStateListOf("Electronic", "Jazz", "Bollywood") }
    val platforms = remember { mutableStateListOf("Spotify", "YouTube", "Apple Music", "JioSaavn") }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var genres by remember { mutableStateOf(sampleGenres) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.catalogGenres() }.onSuccess { res ->
            if (res.genres.isNotEmpty()) genres = res.genres
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.width(10.dp))
                Logo(28.dp)
                Spacer(Modifier.width(8.dp))
                Text("Saavan", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                PillTag("${selected.size} picked", Blue)
                Spacer(Modifier.width(10.dp))
                Text("Skip", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onContinue))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(4.dp)).background(Blue))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(4.dp)).background(Blue))
                    Spacer(Modifier.width(10.dp))
                    Text("STEP 2 OF 2", color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
                }
                Spacer(Modifier.height(18.dp))
                Text("What moves you?", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Tap 3 or more vibes & genres to shape your daily mix.", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                SaavanField(query, { query = it }, "Search Bollywood, Electronic, Jazz, Lo-Fi...", leading = Icons.Rounded.Search)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("All", "Popular", "Indian", "Electronic", "Jazz & Acoustic").forEach { f ->
                        val active = filter == f
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable { filter = f }.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) { Text(f, color = if (active) Color.White else TextSecondary, fontSize = 12.sp) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Choose your music apps", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("Powered by Saavan", color = TextSecondary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text("Pick the apps you already use. Every song still comes from Saavan's own catalog.", color = TextSecondary, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("Spotify", "S", Color(0xFF1DB954)),
                        Triple("YouTube", "▶", Color(0xFFEF4444)),
                        Triple("Apple Music", "♪", Color(0xFFFA243C)),
                        Triple("JioSaavn", "J", Color(0xFF2BC5B4)),
                    ).forEach { (name, symbol, color) ->
                        val active = platforms.contains(name)
                        Row(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(if (active) color.copy(alpha = 0.25f) else Card)
                                .border(1.dp, if (active) color else CardBorder, RoundedCornerShape(50))
                                .clickable { if (active) platforms.remove(name) else platforms.add(name) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(symbol, color = if (active) Color.White else TextSecondary, fontSize = 11.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(name, color = if (active) Color.White else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Quick vibe picks", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("Tap to boost", color = TextSecondary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vibeChips.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (label, symbol) ->
                                val active = selected.contains(label)
                                Row(
                                    Modifier.clip(RoundedCornerShape(14.dp))
                                        .background(if (active) Color(0xFF5B3FD4) else Card)
                                        .border(1.dp, if (active) Color(0xFF7A63F0) else CardBorder, RoundedCornerShape(14.dp))
                                        .clickable { if (active) selected.remove(label) else selected.add(label) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(symbol, color = if (active) Color.White else TextSecondary, fontSize = 11.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(label, color = if (active) Color.White else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Explore genres", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${genres.size} genres", color = TextSecondary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                val shown = genres.filter { query.isBlank() || it.name.contains(query, true) || it.subtitle.contains(query, true) }
                shown.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { g ->
                            GenreCard(g, selected.contains(g.name), Modifier.weight(1f)) {
                                if (selected.contains(g.name)) selected.remove(g.name) else selected.add(g.name)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
            message?.let { Text(it, color = Color(0xFFFF8A8A), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 16.dp)) }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(24.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${selected.size} selected", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ready to tune your mix", color = TextSecondary, fontSize = 11.sp)
                }
                Button(
                    onClick = {
                        scope.launch {
                            runCatching { ApiClient.api.saveUserGenres(GenreSaveBody(selected.toList())) }
                                .onFailure { message = "Could not save genres right now. You can change them later in Preferences." }
                            SessionStore.onboarded = true
                            onContinue()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White),
                    modifier = Modifier.height(44.dp)
                ) { Text("Continue  →", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun GenreCard(genre: Genre, picked: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (picked) Brush.linearGradient(listOf(Color(0xFF2F4FA8), Color(0xFF3E2D8A)))
                else Brush.linearGradient(listOf(Color(0xFF1A2038), Color(0xFF201B42)))
            )
            .border(1.dp, if (picked) Color(0xFF4B82FF) else CardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(genre.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
                Box(
                    Modifier.size(20.dp).clip(CircleShape).background(if (picked) Color(0xFFDCE6FF) else Color.Transparent).border(1.dp, if (picked) Color.Transparent else TextSecondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (picked) "✓" else "+", color = if (picked) Color(0xFF1E3A8A) else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(genre.subtitle, color = if (picked) Color(0xFFD6E0FF) else TextSecondary, fontSize = 11.sp)
        }
    }
}

private val sampleGenres = listOf(
    Genre("Electronic", "EDM · Synth"), Genre("Jazz", "Nu-Jazz · Swing"), Genre("Bollywood", "Hindi Hits"),
    Genre("Hip-Hop & Rap", "Trap · Boom Bap"), Genre("Pop", "Global Charts"), Genre("Punjabi", "Bhangra · Urban"),
    Genre("R&B & Soul", "Neo-Soul"), Genre("Rock", "Alt · Classic"), Genre("Indie", "Alternative"),
    Genre("Lo-Fi Beats", "Study · Chill"), Genre("House & Techno", "Club · Deep"), Genre("Ambient", "Atmospheric"),
    Genre("K-Pop", "Seoul · Dance"), Genre("Indie India", "Desi Acoustic"), Genre("Sufi & Ghazal", "Soulful"),
    Genre("Hindustani", "Raga · Sitar"), Genre("Tamil & Telugu", "South Hits"), Genre("Synthwave", "Retro · 80s"),
    Genre("Classical", "Orchestral · Piano"), Genre("Acoustic & Folk", "Unplugged"), Genre("Deep Focus", "Work · Flow"),
    Genre("Workout", "High Energy"), Genre("Late Night Drive", "Midnight Vibes"), Genre("Party & Club", "Weekend Mix"),
)
