package com.example.ui.auth

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private fun wrongDomain(role: String) =
    if (role == "technician") "Please use your @staff.um.edu.my or @gmail.com"
    else "Please use your @siswa.um.edu.my"

fun registerWithEmail(
    email: String, password: String, role: String,
    onMessage: (String) -> Unit, scope: CoroutineScope
) {
    val clean = email.trim().lowercase()
    if (!isAllowedGoogleEmail(clean, role)) return onMessage(wrongDomain(role))
    if (password.length < 8) return onMessage("Password must be at least 8 characters.")

    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(clean, password).await()
            result.user?.sendEmailVerification()?.await()
            Firebase.auth.signOut()
            onMessage("Account created! Open the link sent to your email (check spam), then Sign In.")
        } catch (e: FirebaseAuthUserCollisionException) {
            onMessage("This email is already registered. Please Sign In.")
        } catch (e: Exception) {
            Firebase.auth.signOut()
            onMessage("Sign up failed. Please try again.")
        }
    }
}

fun signInWithEmail(
    email: String, password: String, role: String,
    onAuthSuccess: () -> Unit, onAuthError: (String) -> Unit, scope: CoroutineScope
) {
    val clean = email.trim().lowercase()
    if (!isAllowedGoogleEmail(clean, role)) return onAuthError(wrongDomain(role))
    if (password.isBlank()) return onAuthError("Please enter your password.")

    scope.launch {
        try {
            val user = Firebase.auth.signInWithEmailAndPassword(clean, password).await().user
            if (user?.isEmailVerified == true) {
                onAuthSuccess()
            } else {
                user?.sendEmailVerification()?.await()
                Firebase.auth.signOut()
                onAuthError("Email not verified yet. Please check your inbox or spam.")
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            onAuthError("Account not registered. Please Sign Up first.")
        } catch (e: Exception) {
            Firebase.auth.signOut()
            onAuthError("Incorrect email or password. No account yet? Please Sign Up first.")
        }
    }
}

fun resetPassword(email: String, onMessage: (String) -> Unit, scope: CoroutineScope) {
    val clean = email.trim().lowercase()
    if (!isAllowedSession(clean)) return onMessage("Please enter your UM email first.")

    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(clean).await()
            onMessage("If this account exists, a reset link has been sent.")
        } catch (e: Exception) {
            onMessage("Could not send the reset link. Please try again.")
        }
    }
}