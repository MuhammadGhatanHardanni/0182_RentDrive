package com.example.rentdrive.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentdrive.R
import com.example.rentdrive.ui.components.RentDrivePrimaryButton
import com.example.rentdrive.ui.components.RentDriveWordmark
import com.example.rentdrive.ui.theme.BorderSubtle
import com.example.rentdrive.ui.theme.BrandPrimary
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.ui.theme.InkPrimary
import com.example.rentdrive.ui.theme.InkSecondary
import com.example.rentdrive.ui.theme.InkTertiary
import com.example.rentdrive.ui.theme.SurfaceWhite
import com.example.rentdrive.utils.Validators
import com.example.rentdrive.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var noTelepon by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var phoneErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var confirmPassErr by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) {
            val msg = uiState.successMessage ?: "Registrasi berhasil. Silakan masuk."
            authViewModel.clearMessages()
            onRegisterSuccess(msg)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onNavigateBack,
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = InkPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                RentDriveWordmark(fontSize = 19.sp)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.register_title),
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.register_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = BrandPrimary,
                    unfocusedBorderColor = BorderSubtle,
                    cursorColor = BrandPrimary,
                    focusedLeadingIconColor = BrandPrimary,
                    unfocusedLeadingIconColor = InkSecondary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nama Lengkap", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    OutlinedTextField(
                        value = namaLengkap,
                        onValueChange = { namaLengkap = it; nameErr = null },
                        placeholder = { Text("Masukkan nama lengkap", color = InkTertiary) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        isError = nameErr != null,
                        supportingText = nameErr?.let { { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Alamat Email", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; emailErr = null },
                        placeholder = { Text("contoh@email.com", color = InkTertiary) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        isError = emailErr != null,
                        supportingText = emailErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nomor Telepon", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    OutlinedTextField(
                        value = noTelepon,
                        onValueChange = { noTelepon = it; phoneErr = null },
                        placeholder = { Text("08xxxxxxxxxx", color = InkTertiary) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        isError = phoneErr != null,
                        supportingText = phoneErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kata Sandi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passErr = null
                            if (confirmPassword.isNotEmpty()) confirmPassErr = null
                        },
                        placeholder = { Text("Minimal 6 karakter", color = InkTertiary) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Tampilkan sandi",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = passErr != null,
                        supportingText = passErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Konfirmasi Kata Sandi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmPassErr = null },
                        placeholder = { Text("Ulangi kata sandi", color = InkTertiary) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Tampilkan konfirmasi sandi",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = confirmPassErr != null,
                        supportingText = confirmPassErr?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                RentDrivePrimaryButton(
                    text = stringResource(R.string.register_button),
                    isLoading = uiState.isLoading,
                    showArrow = false,
                    onClick = {
                        nameErr = Validators.validateRequired(namaLengkap, "Nama lengkap")
                            ?: Validators.validateMaxLength(namaLengkap, "Nama lengkap", 100)
                        emailErr = Validators.validateEmail(email)
                        phoneErr = Validators.validatePhone(noTelepon)
                        passErr = Validators.validatePassword(password, required = true)
                        confirmPassErr = Validators.validatePasswordConfirmation(password, confirmPassword)
                        if (nameErr == null && emailErr == null && phoneErr == null && passErr == null && confirmPassErr == null) {
                            authViewModel.register(namaLengkap, email, noTelepon, password)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
