package com.cscorner.ecormersapp.data.repository

import com.cscorner.ecormersapp.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUser
        get() = auth.currentUser

    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ): UserProfile{
        val result = auth.createUserWithEmailAndPassword(
            email,
            password
        ).await()
        val uid = result.user?.uid ?:throw Exception("User Id not found")

        val profile = UserProfile(
            uid = uid,
            name = name,
            email = email,
            role = role
        )
        try {
            firestore.collection("users")
                .document(uid)
                .set(profile)
                .await()
        }catch (e: Exception){
            try {
                auth.currentUser?.delete()?.await()
            }catch (_: Exception){

            }
            throw e
        }
        return profile


    }

    suspend fun login(
        email: String,
        password: String,
    ): UserProfile {

        val  authResult = auth.signInWithEmailAndPassword(email,password)
            .await()

        val firbaseuser = authResult.user ?: throw Exception("login faild")
        val document = firestore.collection("users")
            .document(firbaseuser.uid)
            .get()
            .await()

        return  document.toObject(UserProfile::class.java)
            ?: throw Exception("user profile not found")
    }


    suspend fun getCurrentUserProfile(): UserProfile {

        val firebaseUser = auth.currentUser
            ?: throw Exception("User not logged in")

        val document = firestore.collection("users")
            .document(firebaseUser.uid)
            .get()
            .await()

        return document.toObject(UserProfile::class.java)
            ?: throw Exception("User profile not found")
    }
    fun logout(){
        auth.signOut()
    }


}

