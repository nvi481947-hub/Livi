
package com.example.livi.view.user

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.livi.controller.UserController
import com.example.livi.model.User
import kotlinx.coroutines.launch

@Composable
fun EditProfileScreen(
    navController: NavController,
    userController: UserController = UserController()
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var user by remember {
        mutableStateOf(
            User(
                "",
                "Nguyen User",
                "",
                "user@gmail.com",
                "23 A. Hoa Xuan, Da Nang",
                "",
                "user"
            )
        )
    }

    // Các biến nhập mật khẩu
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Lấy thông tin người dùng từ Firestore
    LaunchedEffect(Unit) {
        isLoading = true

        try {
            val currentUser = userController.getCurrentUser()

            if (currentUser != null) {
                user = if (currentUser.role.equals("admin", ignoreCase = true)) {
                    currentUser.copy(name = "admin")
                } else {
                    currentUser
                }
            }
        } catch (e: Exception) {
            errorMessage = e.message
        } finally {
            isLoading = false
        }
    }

    val isAdmin = user.role.equals("admin", ignoreCase = true)

    LiviBackground(
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = {
                    focusManager.clearFocus()
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            Text(
                "My Profile",
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                color = LiviText
            )

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                LiviCircleBack {
                    navController.navigateUp()
                }

                Spacer(Modifier.width(28.dp))

                Text(
                    "My Account",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = LiviText
                )
            }

            Spacer(Modifier.height(32.dp))

            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else {

                // Tên tài khoản
                LiviField(
                    value = if (isAdmin) "admin" else user.name,
                    onValueChange = {
                        if (!isAdmin) {
                            user = user.copy(name = it)
                        }
                    },
                    placeholder = "Nguyen User"
                )

                Spacer(Modifier.height(16.dp))

                // Email
                LiviField(
                    user.email,
                    { user = user.copy(email = it) },
                    "user@gmail.com",
                    keyboardType = KeyboardType.Email
                )

                Spacer(Modifier.height(20.dp))

                // Mật khẩu hiện tại
                PasswordField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = "Current Password"
                )

                Spacer(Modifier.height(20.dp))

                // Mật khẩu mới
                PasswordField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "New Password"
                )

                Spacer(Modifier.height(20.dp))

                // Xác nhận mật khẩu mới
                PasswordField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Confirm Password"
                )

                Spacer(Modifier.height(20.dp))

                // Chỉ User mới có trường địa chỉ
                if (!isAdmin) {
                    LiviField(
                        user.address,
                        { user = user.copy(address = it) },
                        "23 A. Hoa Xuan, Da Nang"
                    )

                    Spacer(Modifier.height(20.dp))
                }

                // Hiển thị lỗi
                errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(Modifier.height(40.dp))

                // Nút xác nhận
                Button(
                    onClick = {
                        scope.launch {

                            errorMessage = null

                            // Kiểm tra mật khẩu
                            val isChangingPassword =
                                currentPassword.isNotBlank() ||
                                        newPassword.isNotBlank() ||
                                        confirmPassword.isNotBlank()

                            if (isChangingPassword) {

                                if (currentPassword.isBlank()) {
                                    errorMessage =
                                        "Please enter current password"
                                    return@launch
                                }

                                if (newPassword.length < 6) {
                                    errorMessage =
                                        "Password must have at least 6 characters"
                                    return@launch
                                }

                                if (newPassword != confirmPassword) {
                                    errorMessage =
                                        "Passwords do not match"
                                    return@launch
                                }

                                // Đổi mật khẩu thật trên Firebase
                                val passwordSuccess =
                                    userController.changePassword(
                                        currentPassword = currentPassword,
                                        newPassword = newPassword
                                    )

                                if (!passwordSuccess) {
                                    errorMessage =
                                        "Failed to change password. Check your current password."
                                    return@launch
                                }
                            }

                            // Cập nhật thông tin hồ sơ
                            val success = userController.updateUser(
                                userId = user.id,
                                name = if (isAdmin) "admin" else user.name,
                                email = user.email,
                                phone = user.phone,
                                address = user.address,
                                imagePath = user.photoUrl,
                                role = user.role
                            )

                            if (success) {
                                currentPassword = ""
                                newPassword = ""
                                confirmPassword = ""

                                showSuccessDialog = true
                            } else {
                                errorMessage =
                                    "Failed to update profile"
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .width(150.dp)
                        .height(46.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LiviBlue
                    )
                ) {
                    Text(
                        "Confirm",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(120.dp))
            }
        }

        LiviBottomBar(
            navController = navController,
            selected = "profile",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Hộp thoại thông báo thành công
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
            },
            title = {
                Text("Success")
            },
            text = {
                Text("Account updated successfully!")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

// Component nhập mật khẩu có chức năng hiện/ẩn
@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(label)
        },
        singleLine = true,

        // Hiển thị hoặc ẩn mật khẩu
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },

        // Nút con mắt
        trailingIcon = {
            IconButton(
                onClick = {
                    passwordVisible = !passwordVisible
                }
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Outlined.Visibility
                    } else {
                        Icons.Outlined.VisibilityOff
                    },
                    contentDescription = if (passwordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    },
                    tint = LiviBlue
                )
            }
        },

        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LiviBlue,
            unfocusedBorderColor = Color.Gray,
            focusedLabelColor = LiviBlue
        )
    )
}
