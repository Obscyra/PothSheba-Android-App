package com.example.pothsheba.ui.screens.auth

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pothsheba.data.model.AreaDto
import com.example.pothsheba.ui.components.SolidTextField
import com.example.pothsheba.ui.theme.PothShebaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (name: String, identifier: String, phone: String, password: String, areaId: Int?) -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings

    var name by rememberSaveable { mutableStateOf("") }
    var identifier by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var selectedArea by remember { mutableStateOf<AreaDto?>(null) }
    var areaMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onBack),
                    color = colors.surfaceCard,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            tint = colors.textPrimary
                        )
                    }
                }
                Text(
                    text = strings.citizenRegistration,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceCard
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.createCitizenAccount,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = strings.registerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    if (!uiState.errorMessage.isNullOrBlank()) {
                        Surface(
                            color = colors.severityCriticalContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.statusRejected
                            )
                        }
                    }

                    SolidTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            onClearError()
                        },
                        label = strings.fullName,
                        placeholder = "Tanvir Ahmed",
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.textSecondary)
                        },
                        isError = uiState.fieldErrors.containsKey("name"),
                        errorMessage = uiState.fieldErrors["name"],
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    SolidTextField(
                        value = identifier,
                        onValueChange = {
                            identifier = it
                            onClearError()
                        },
                        label = strings.emailOrLoginId,
                        placeholder = "tanvir@example.com",
                        leadingIcon = {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = colors.textSecondary)
                        },
                        isError = uiState.fieldErrors.containsKey("loginIdentifier"),
                        errorMessage = uiState.fieldErrors["loginIdentifier"],
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    SolidTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = strings.phoneOptional,
                        placeholder = "+8801712345678",
                        leadingIcon = {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = colors.textSecondary)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                    )

                    if (uiState.areas.isNotEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ExposedDropdownMenuBox(
                                expanded = areaMenuExpanded,
                                onExpandedChange = { areaMenuExpanded = !areaMenuExpanded }
                            ) {
                                TextField(
                                    value = selectedArea?.areaName ?: strings.selectDhakaZoneOptional,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                    label = { Text(strings.homeZone) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.LocationCity, contentDescription = null, tint = colors.textSecondary)
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaMenuExpanded)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = colors.surfaceSubtle,
                                        unfocusedContainerColor = colors.surfaceSubtle,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = colors.textPrimary,
                                        unfocusedTextColor = colors.textPrimary,
                                        focusedLabelColor = colors.accentPrimary,
                                        unfocusedLabelColor = colors.textSecondary
                                    )
                                )
                                DropdownMenu(
                                    expanded = areaMenuExpanded,
                                    onDismissRequest = { areaMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(strings.noZonePreference) },
                                        onClick = {
                                            selectedArea = null
                                            areaMenuExpanded = false
                                        }
                                    )
                                    uiState.areas.forEach { area ->
                                        DropdownMenuItem(
                                            text = { Text(area.areaName) },
                                            onClick = {
                                                selectedArea = area
                                                areaMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SolidTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = strings.passwordMinChars,
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textSecondary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) strings.hidePassword else strings.showPassword,
                                    tint = colors.textSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = uiState.fieldErrors.containsKey("password"),
                        errorMessage = uiState.fieldErrors["password"],
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onRegister(name, identifier, phone, password, selectedArea?.id)
                        },
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(strings.creatingAccount)
                        } else {
                            Text(strings.createAccount, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
