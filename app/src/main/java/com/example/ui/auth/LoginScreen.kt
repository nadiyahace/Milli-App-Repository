package com.example.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UmCampusData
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
    val scope = rememberCoroutineScope()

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
    var isLoading by remember { mutableStateOf(false) }

    val saveInfo = {
        val cleanEmail = email.trim().lowercase()
        val name = fullName.trim().ifBlank { cleanEmail.substringBefore("@") }
        onPendingStudentInfoChanged(cleanEmail, name, selectedFaculty.name, selectedRole)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MiliDeepOcean, MiliTealPrimary, MiliTealGlow, MiliBlushBg)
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
                    modifier = Modifier.padding(14.dp).fillMaxSize()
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
                                text = if (selectedRole == "technician") "Use @staff.um.edu.my or @gmail.com" else "Use @siswa.um.edu.my",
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
                        modifier = Modifier.fillMaxWidth().testTag("login_name_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            validationError = null
                            if (UmCampusData.isValidUmEmail(it)) {
                                selectedFaculty = UmCampusData.inferFacultyFromEmail(it)
                            }
                        },
                        label = { Text(if (selectedRole == "technician") "Mili Admin Mail" else "UM Siswa Mail") },
                        placeholder = { Text(if (selectedRole == "technician") "carssav0404@gmail.com" else "24211204@siswa.um.edu.my") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = MiliTealPrimary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiliTealPrimary,
                            unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            validationError = null
                        },
                        label = { Text("Password") },
                        placeholder = { Text("At least 8 characters") },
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MiliTealPrimary,
                            unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input")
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

                    Button(
                        onClick = {
                            validationError = null
                            isLoading = true
                            saveInfo()
                            signInWithEmail(
                                email, password, selectedRole,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = {
                                    isLoading = false
                                    validationError = it
                                },
                                scope = scope
                            )
                        },
                        enabled = !isLoading,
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

                    OutlinedButton(
                        onClick = {
                            validationError = null
                            saveInfo()
                            registerWithEmail(email, password, selectedRole, { validationError = it }, scope)
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MiliDeepOcean),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Sign Up / New Account", style = MaterialTheme.typography.titleMedium)
                    }

                    TextButton(
                        onClick = { resetPassword(email, { validationError = it }, scope) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Forgot password?", color = MiliDeepOcean)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}