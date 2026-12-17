
package com.example.livi.controller

import android.util.Log
import com.example.livi.model.User
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserController {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    // 1. Lấy thông tin người dùng hiện tại
    suspend fun getCurrentUser(): User? {
        val currentUser = auth.currentUser ?: return null

        return try {
            val document = usersCollection
                .document(currentUser.uid)
                .get()
                .await()

            if (document.exists()) {
                User(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    email = document.getString("email") ?: "",
                    phone = document.getString("phone") ?: "",
                    address = document.getString("address") ?: "",
                    photoUrl = document.getString("photoUrl") ?: "",
                    role = document.getString("role")?.trim() ?: "user"
                )
            } else {
                null
            }

        } catch (e: Exception) {
            Log.e("UserController", "Error getting user data", e)
            null
        }
    }

    // 2. Cập nhật thông tin người dùng trong Firestore
    suspend fun updateUser(
        userId: String,
        name: String,
        email: String,
        phone: String,
        address: String,
        imagePath: String,
        role: String
    ): Boolean {
        return try {
            val cloudinaryManager = CloudinaryHelp()
            val imageUrl = if (imagePath.isNotBlank()) {
                cloudinaryManager.uploadImage(imagePath) ?: ""
            } else {
                ""
            }

            val userData = hashMapOf(
                "name" to name,
                "email" to email,
                "phone" to phone,
                "address" to address,
                "role" to role
            )

            // Chỉ cập nhật ảnh khi có đường dẫn ảnh mới
            if (imageUrl.isNotBlank()) {
                userData["photoUrl"] = imageUrl
            }

            usersCollection.document(userId)
                .update(userData as Map<String, Any>)
                .await()

            true

        } catch (e: Exception) {
            Log.e("UserController", "Error updating user data", e)
            false
        }
    }

    // 3. Đổi mật khẩu bằng Firebase Authentication
    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Boolean {
        return try {
            val currentUser = auth.currentUser
                ?: throw Exception("User is not logged in")

            val email = currentUser.email
                ?: throw Exception("Account email not found")

            // Tạo thông tin xác thực từ email và mật khẩu hiện tại
            val credential = EmailAuthProvider.getCredential(
                email,
                currentPassword
            )

            // Xác thực lại người dùng
            currentUser.reauthenticate(credential).await()

            // Cập nhật mật khẩu mới
            currentUser.updatePassword(newPassword).await()

            Log.d("UserController", "Password changed successfully")
            true

        } catch (e: Exception) {
            Log.e("UserController", "Error changing password", e)
            false
        }
    }

    // 4. Đăng xuất
    fun logout(): Boolean {
        return try {
            auth.signOut()
            true
        } catch (e: Exception) {
            Log.e("UserController", "Error signing out", e)
            false
        }
    }

    // 5. Lấy thông tin người dùng theo ID
    fun getUserById(
        userId: String,
        onComplete: (User?) -> Unit
    ) {
        usersCollection.document(userId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {
                    val user = User(
                        id = document.id,
                        name = document.getString("name") ?: "Anonymous User",
                        email = document.getString("email") ?: "",
                        photoUrl = document.getString("photoUrl") ?: "",
                        phone = document.getString("phone") ?: "",
                        address = document.getString("address") ?: "",
                        role = document.getString("role")?.trim() ?: "user"
                    )

                    onComplete(user)

                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener {
                Log.e("UserController", "Error getting user by ID", it)
                onComplete(null)
            }
    }
}
