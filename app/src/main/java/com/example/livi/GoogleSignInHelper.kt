package com.example.livi

import android.app.Activity
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.navigation.NavHostController
import com.example.livi.controller.AuthController
import com.example.livi.controller.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GoogleSignInHelper(
    private val activity: ComponentActivity,
    private val authController: AuthController,
    private val signInLauncher: ActivityResultLauncher<Intent>
) {
    private val googleSignInClient: GoogleSignInClient
    private lateinit var navController: NavHostController

    init {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("736845084802-1ae66ke0g56a3unsj4kecp586s2bnadr.apps.googleusercontent.com")
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(activity, gso)
    }

    fun setNavController(controller: NavHostController) {
        this.navController = controller
    }

    fun getGoogleSignInClient(): GoogleSignInClient = googleSignInClient

    fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        signInLauncher.launch(signInIntent)
    }

    fun handleActivityResult(result: ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleSignInResult(task)
        } else {
            println("Google Sign-In failed with result code: ${result.resultCode}")
        }
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)
            account.idToken?.let { token ->
                CoroutineScope(Dispatchers.Main).launch {
                    when (val result = authController.signInWithGoogle(token)) {
                        is LoginResult.Success -> {
                            navController.navigate("home") {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                        is LoginResult.Error -> {
                            println("Firebase authentication with Google failed")
                        }
                    }
                }
            } ?: println("ID Token is null")
        } catch (e: ApiException) {
            println("Google Sign-In failed: ${e.statusCode} - ${e.message}")
        }
    }
}
