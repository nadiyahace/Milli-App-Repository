package com.example.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.UmCampusData
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.data.model.DemoStudentAccount
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    pendingSiswaEmail: String,
    pendingFullName: String,
    pendingFaculty: String,
    onPendingStudentInfoChanged: (email: String, fullName: String, faculty: String, role: String) -> Unit,
    onLocalStudentSignIn: (DemoStudentAccount) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var email by remember { mutableStateOf(pendingSiswaEmail) }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf(pendingFullName) }
    var selectedFaculty by remember {
        mutableStateOf(
            UmCampusData.faculties.firstOrNull { it.name == pendingFaculty }
                ?: UmCampusData.faculties.first()
        )
    }
    var selectedRole by remember { mutableStateOf("student") }
    var facultyExpanded by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showGooglePicker by remember { mutableStateOf(false) }
    var isDeviceGoogleLoading by remember { mutableStateOf(false) }

    val startDeviceGoogleSignIn = {
        isDeviceGoogleLoading = true
        validationError = null
        onPendingStudentInfoChanged(email.trim(), fullName.trim(), selectedFaculty.name, selectedRole)
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isDeviceGoogleLoading = false
                showGooglePicker = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isDeviceGoogleLoading = false
                showGooglePicker = false
                validationError = msg
            },
            scope = scope,
            onAuthCancelled = {
                isDeviceGoogleLoading = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MiliDeepOcean,
                        MiliTealPrimary,
                        MiliTealGlow,
                        MiliBlushBg
                    )
                )
            )
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                modifier = Modifier.size(104.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mili_lotus),
                    contentDescription = "Mili Lotus Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Welcome to Mili",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = "Universiti Malaya Smart Campus Water & Sanitation",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MiliBlushBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MiliRoseAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (selectedRole == "technician") "Mili Admin Mail Login" else "UM Siswa Mail Login",
                                style = MaterialTheme.typography.titleLarge,
                                color = MiliInkDark
                            )
                            Text(
                                text = if (selectedRole == "technician") "Use @staff.um.edu.my" else "Use @siswa.um.edu.my",
                                style = MaterialTheme.typography.bodySmall,
                                color = MiliInkMuted
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(if (selectedRole == "technician") "Mili Admin Name" else "Student Name") },
                        placeholder = { Text("e.g., Nadiyah Aqilah") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiliTealPrimary,
                            unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (validationError != null) validationError = null
                            if (UmCampusData.isValidUmEmail(it)) {
                                selectedFaculty = UmCampusData.inferFacultyFromEmail(it)
                            }
                        },
                        label = { Text(if (selectedRole == "technician") "Mili Admin Mail" else "UM Siswa Mail") },
                        placeholder = { Text(if (selectedRole == "technician") "StaffNumber@staff.um.edu.my" else "24211204@siswa.um.edu.my") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = MiliTealPrimary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        isError = email.isNotBlank() && !UmCampusData.isValidUmEmail(email),
                        supportingText = if (email.isNotBlank() && !UmCampusData.isValidUmEmail(email)) {
                            { Text(if (selectedRole == "technician") "Only @staff.um.edu.my emails are allowed" else "Only @siswa.um.edu.my emails are allowed") }
                        } else null,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiliTealPrimary,
                            unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            if (validationError != null) validationError = null
                        },
                        label = { Text(if (selectedRole == "technician") "Password" else "Siswa Password") },
                        placeholder = { Text("Enter any password") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MiliTealPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiliTealPrimary,
                            unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = facultyExpanded,
                        onExpandedChange = { facultyExpanded = !facultyExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${selectedFaculty.code} - ${selectedFaculty.name}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("UM Faculty") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = facultyExpanded)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MiliTealPrimary,
                                unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = facultyExpanded,
                            onDismissRequest = { facultyExpanded = false }
                        ) {
                            UmCampusData.faculties.forEach { faculty ->
                                DropdownMenuItem(
                                    text = { Text("${faculty.code} — ${faculty.name}") },
                                    onClick = {
                                        selectedFaculty = faculty
                                        facultyExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (validationError != null) {
                        Surface(
                            color = Color(0xFFFFE5EA),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA81E38),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Role selector (student / technician)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("student" to "Student", "technician" to "Mili Admin").forEach { (value, label) ->
                            val active = selectedRole == value
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) MiliTealPrimary else MiliTealGlow.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        // BARU: kosongkan isian saat ganti role supaya data tidak saling terbawa
                                        if (selectedRole != value) {
                                            selectedRole = value
                                            fullName = ""
                                            email = ""
                                            password = ""
                                            validationError = null
                                        }
                                    }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else MiliInkDark,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
                                )
                            }
                        }
                    }

                    // Siswa Mail form sign-in (accepts any non-empty password for demo testing)
                    Button(
                        onClick = {
                            val cleanEmail = email.trim().lowercase()
                            when {
                                !UmCampusData.isValidUmEmail(cleanEmail) -> {
                                    validationError = "Please enter a valid UM Mail ending in @siswa.um.edu.my or @staff.um.edu.my."
                                }
                                selectedRole == "student" && !cleanEmail.endsWith("@siswa.um.edu.my") -> {
                                    validationError = "Student login requires a Siswa Mail ending in @siswa.um.edu.my."
                                }
                                selectedRole == "technician" && !UmCampusData.isStaffEmail(cleanEmail) -> {
                                    validationError = "Mili Admin login requires a staff email ending in @staff.um.edu.my."
                                }
                                password.isBlank() -> {
                                    validationError = "Please enter your password to sign in."
                                }
                                else -> {
                                    validationError = null
                                    val matric = UmCampusData.inferMatricFromEmail(cleanEmail)
                                    val resolvedName = fullName.trim().ifBlank {
                                        cleanEmail.substringBefore("@")
                                            .replaceFirstChar { it.uppercase() }
                                            .let { if (it.all(Char::isDigit)) "UM Student ($it)" else it }
                                    }
                                    onPendingStudentInfoChanged(cleanEmail, resolvedName, selectedFaculty.name, selectedRole)
                                    onLocalStudentSignIn(
                                        DemoStudentAccount(
                                            id = "siswa_$matric",
                                            fullName = resolvedName,
                                            siswaEmail = cleanEmail,
                                            facultyName = selectedFaculty.name,
                                            matricNumber = matric,
                                            role = selectedRole
                                        )
                                    )
                                }
                            }
                        },
                        enabled = !isDeviceGoogleLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MiliPinkCard,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_siswa_button")
                    ) {
                        Text(
                            text = if (selectedRole == "technician") "Sign In with Mili Admin Mail" else "Sign In with Siswa Mail",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MiliInkMuted.copy(alpha = 0.2f))
                        Text(
                            text = "  OR  ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiliInkMuted
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MiliInkMuted.copy(alpha = 0.2f))
                    }

                    // Opens clean Google-style UM Siswa Mail account picker dialog
                    OutlinedButton(
                        onClick = {
                            validationError = null
                            showGooglePicker = true
                        },
                        enabled = !isDeviceGoogleLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MiliTealGlow.copy(alpha = 0.45f),
                            contentColor = MiliDeepOcean
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .border(1.5.dp, MiliTealPrimary, RoundedCornerShape(18.dp))
                            .testTag("login_google_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = MiliDeepOcean,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (selectedRole == "technician") "Continue with Google (Mili Admin Mail)" else "Continue with Google (Siswa Mail)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showGooglePicker) {
        val pickerAccounts = if (selectedRole == "technician") UmCampusData.sampleTechnicianAccounts else UmCampusData.sampleGoogleAccounts
        GoogleSiswaAccountPickerDialog(
            accounts = pickerAccounts,
            isLoadingDeviceAuth = isDeviceGoogleLoading,
            onSelectSampleAccount = { account ->
                val emailOk = if (selectedRole == "student") {
                    account.siswaEmail.trim().lowercase().endsWith("@siswa.um.edu.my")
                } else {
                    UmCampusData.isStaffEmail(account.siswaEmail)
                }
                if (!emailOk) {
                    validationError = if (selectedRole == "student") {
                        "Student login requires a Siswa Mail ending in @siswa.um.edu.my."
                    } else {
                        "Mili Admin login requires a staff email ending in @staff.um.edu.my."
                    }
                    showGooglePicker = false
                } else {
                    showGooglePicker = false
                    onPendingStudentInfoChanged(account.siswaEmail, account.fullName, account.facultyName, account.role)
                    // Sign in via Firebase Auth (anonymous) so Firestore rules (request.auth) apply.
                    // Sign out first so each demo login gets a fresh Firebase identity.
                    scope.launch {
                        try {
                            Firebase.auth.signOut()
                            Firebase.auth.signInAnonymously().await()
                            onAuthSuccess()
                        } catch (e: Exception) {
                            validationError = e.localizedMessage ?: "Demo sign-in failed."
                        }
                    }
                }
            },
            onUseDeviceGoogleAccount = {
                startDeviceGoogleSignIn()
            },
            onDismiss = {
                if (!isDeviceGoogleLoading) showGooglePicker = false
            }
        )
    }
}

@Composable
private fun GoogleSiswaAccountPickerDialog(
    accounts: List<DemoStudentAccount>,
    isLoadingDeviceAuth: Boolean,
    onSelectSampleAccount: (DemoStudentAccount) -> Unit,
    onUseDeviceGoogleAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF1F6FB),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "G",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4285F4)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Choose a Siswa Mail",
                                style = MaterialTheme.typography.titleMedium,
                                color = MiliInkDark
                            )
                            Text(
                                text = "to continue to Mili",
                                style = MaterialTheme.typography.bodySmall,
                                color = MiliInkMuted
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close account picker")
                    }
                }

                HorizontalDivider(color = MiliInkMuted.copy(alpha = 0.16f))

                accounts.forEachIndexed { idx, account ->
                    val initials = account.fullName.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                    val avatarColor = when (idx) {
                        0 -> MiliTealPrimary
                        1 -> MiliPinkCard
                        else -> MiliDeepOcean
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MiliTealGlow.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !isLoadingDeviceAuth) {
                                onSelectSampleAccount(account)
                            }
                            .testTag("google_picker_account_${account.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = avatarColor,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MiliInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = account.siswaEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MiliDeepOcean,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = account.facultyName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MiliInkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MiliInkMuted.copy(alpha = 0.16f))

                TextButton(
                    onClick = onUseDeviceGoogleAccount,
                    enabled = !isLoadingDeviceAuth,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoadingDeviceAuth) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MiliTealPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Opening Google Sign-In...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = MiliDeepOcean,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Use another Google account on device",
                            color = MiliDeepOcean
                        )
                    }
                }
            }
        }
    }
}