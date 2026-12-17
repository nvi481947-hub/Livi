package com.example.livi

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.compose.rememberNavController
import com.example.livi.controller.AuthController

class MainActivity : ComponentActivity() {
    private val authController = AuthController()

    private val signInLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        googleSignInHelper.handleActivityResult(result)
    }

    private val googleSignInHelper by lazy {
        GoogleSignInHelper(this, authController, signInLauncher)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()
            googleSignInHelper.setNavController(navController)

            AppNavGraph(
                navController = navController,
                authController = authController,
                googleSignInClient = googleSignInHelper.getGoogleSignInClient(),
                signIn = { googleSignInHelper.signInWithGoogle() }
            )
        }
    }
}
