package com.campuslostandfound.data.repository

import com.campuslostandfound.data.model.User
import com.campuslostandfound.network.supabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor() {

    private val auth get() = supabaseClient.auth
    private val VALID_DOMAIN = "@kristujayanti.com"

    fun currentUserId(): String? = auth.currentUserOrNull()?.id

    fun currentUserEmail(): String? = auth.currentUserOrNull()?.email

    fun isLoggedIn(): Boolean = auth.currentSessionOrNull() != null

    suspend fun getUserProfile(userId: String): User? {
        return try {
            supabaseClient.from("users")
                .select { filter { eq("id", userId) } }
                .decodeSingleOrNull<User>()
        } catch (e: Exception) { null }
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        if (!email.endsWith(VALID_DOMAIN)) {
            return Result.failure(Exception("Email must be @kristujayanti.com"))
        }
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val uid = auth.currentUserOrNull()?.id
            if (uid != null) {
                val profile = getUserProfile(uid)
                if (profile == null) {
                    val rollno = email.substringBefore("@").uppercase()
                    // Fallback name from email username instead of static "Student"
                    val fallbackName = email.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }
                    supabaseClient.from("users").upsert(
                        buildJsonObject {
                            put("id", uid)
                            put("email", email)
                            put("name", fallbackName)
                            put("role", "Student")
                            put("rollno", rollno)
                        }
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<Unit> {
        if (!email.endsWith(VALID_DOMAIN)) {
            return Result.failure(Exception("Email must be @kristujayanti.com"))
        }
        return try {
            val signUpResult = try {
                auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
            } catch (e: Exception) {
                if (e.message?.contains("already exists", ignoreCase = true) == true) {
                    auth.signInWith(Email) {
                        this.email = email
                        this.password = password
                    }
                    auth.currentUserOrNull()
                } else {
                    throw e
                }
            }

            val uid = signUpResult?.id 
                ?: auth.currentUserOrNull()?.id
                ?: return Result.failure(Exception("Sign up failed: User ID not found. Type: ${signUpResult?.javaClass?.simpleName}"))

            val rollno = email.substringBefore("@").uppercase()

            // Authenticate first so upsert carries an Authenticated role token for the users table RLS
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            supabaseClient.from("users").upsert(
                buildJsonObject {
                    put("id", uid)
                    put("email", email)
                    put("name", name)
                    put("role", "Student")
                    put("rollno", rollno)
                }
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        try { auth.signOut() } catch (_: Exception) {}
    }

    fun saveCredentials(context: android.content.Context, email: String, pass: String) {
        val prefs = context.getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putString("email", email).putString("password", pass).apply()
    }
    
    fun clearCredentials(context: android.content.Context) {
        val prefs = context.getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
    
    fun getSavedEmail(context: android.content.Context): String? = 
        context.getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE).getString("email", null)
        
    fun getSavedPassword(context: android.content.Context): String? = 
        context.getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE).getString("password", null)
}
