package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Email & password sign-in for the studio, so creators are not limited to
 * Google Sign-In. Successful sign-in / account creation returns the same
 * [FirebaseUser] the rest of the app already observes.
 */
object EmailPasswordAuth {

    fun signIn(
        email: String,
        password: String,
        scope: CoroutineScope,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onAuthError: (String) -> Unit
    ) {
        scope.launch {
            try {
                val result = Firebase.auth.signInWithEmailAndPassword(email.trim(), password).await()
                val user = result.user
                if (user != null) {
                    onAuthSuccess(user)
                } else {
                    onAuthError("Sign in completed but no studio account was returned.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Email sign-in failed", e)
                onAuthError(friendlyMessage(e))
            }
        }
    }

    fun createAccount(
        email: String,
        password: String,
        scope: CoroutineScope,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onAuthError: (String) -> Unit
    ) {
        scope.launch {
            try {
                val result = Firebase.auth.createUserWithEmailAndPassword(email.trim(), password).await()
                val user = result.user
                if (user != null) {
                    runCatching { user.sendEmailVerification() }
                    onAuthSuccess(user)
                } else {
                    onAuthError("Account created but the studio account was missing. Try signing in.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Email account creation failed", e)
                onAuthError(friendlyMessage(e))
            }
        }
    }

    private fun friendlyMessage(e: Exception): String = when (e) {
        is FirebaseAuthInvalidUserException ->
            "No account found with that email. Use Create Account below."
        is FirebaseAuthUserCollisionException ->
            "An account already exists with that email. Sign in instead."
        is FirebaseAuthWeakPasswordException ->
            "Password is too weak. Use at least 6 characters."
        is FirebaseAuthInvalidCredentialsException ->
            "Incorrect email or password. Try again or create a new account."
        else -> {
            val msg = e.message.orEmpty()
            when {
                msg.contains("CONFIGURATION", ignoreCase = true) || msg.contains("api_key", ignoreCase = true) ->
                    "Email sign-in is not configured yet. Add the real Firebase google-services.json and enable Email/Password in the Firebase console."
                msg.contains("network", ignoreCase = true) || msg.contains("TIMEOUT", ignoreCase = true) ->
                    "Network problem while contacting Firebase. Check your connection and try again."
                else -> e.localizedMessage ?: "Sign in failed. Please try again."
            }
        }
    }
}
