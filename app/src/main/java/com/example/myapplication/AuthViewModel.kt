package com.example.myapplication

            import androidx.compose.runtime.getValue
            import androidx.compose.runtime.mutableStateOf
            import androidx.compose.runtime.setValue
            import androidx.lifecycle.ViewModel
            import com.google.firebase.auth.FirebaseAuth
            import com.google.firebase.auth.GoogleAuthProvider
            import com.google.firebase.auth.ktx.auth
            import com.google.firebase.firestore.FirebaseFirestore // Импорт базы данных
            import com.google.firebase.firestore.ktx.firestore
            import com.google.firebase.ktx.Firebase

    class AuthViewModel : ViewModel() {
        private val auth: FirebaseAuth = Firebase.auth
        private val db = Firebase.firestore

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // Вход через Email
    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill all fields"
            return
        }
        isLoading = true
        errorMessage = null
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) onSuccess()
                else errorMessage = task.exception?.localizedMessage
            }
    }

    // 1. Получение данных игрока
    fun getUserData(onSuccess: (Map<String, Any>?) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                onSuccess(document.data)
            }
    }

    // 2. Обновление конкретных полей (уровень, статы и т.д.)
    fun updateUserField(field: String, value: Any) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update(field, value)
    }

    // 3. Обновление всех статов сразу (удобно для квестов)
    fun syncAllStats(level: Int, xp: Int, str: Int, intel: Int, disc: Int, agi: Int, points: Int) {
        val uid = auth.currentUser?.uid ?: return
        val data = mapOf(
            "level" to level,
            "exp" to xp,
            "str" to str,
            "intel" to intel,
            "disc" to disc,
            "agi" to agi,
            "statPoints" to points
        )
        db.collection("users").document(uid).update(data)
    }

    // Регистрация
    fun signUp(email: String, pass: String, confirmPass: String, onSuccess: () -> Unit) {
        if (pass != confirmPass) {
            errorMessage = "Passwords do not match"
            return
        }
        isLoading = true
        errorMessage = null
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) onSuccess()
                else errorMessage = task.exception?.localizedMessage
            }
    }

    // Вход через Google
    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        isLoading = true
        errorMessage = null
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) onSuccess()
                else errorMessage = task.exception?.localizedMessage
            }
    }

    // Сброс пароля
    fun resetPassword(email: String, onSuccess: () -> Unit) {
        if (email.isBlank()) {
            errorMessage = "Enter email"
            return
        }
        isLoading = true
        auth.sendPasswordResetEmail(email).addOnCompleteListener {
            isLoading = false
            if (it.isSuccessful) onSuccess()
        }
    }

    // --- НОВОЕ: СОХРАНЕНИЕ ПРОГРЕССА В ОБЛАКО ---
    fun saveUserProgress(interests: List<String>, onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        isLoading = true

        val userMap = hashMapOf(
            "onboardingComplete" to true,
            "interests" to interests,
            "level" to 1,
            "exp" to 0
        )

        db.collection("users").document(uid)
            .set(userMap)
            .addOnSuccessListener {
                isLoading = false
                onSuccess()
            }
            .addOnFailureListener {
                isLoading = false
                errorMessage = "Cloud Save Failed: ${it.localizedMessage}"
            }
    }

    // --- НОВОЕ: ПРОВЕРКА ПРОГРЕССА В ОБЛАКЕ ---
    fun checkUserRegistration(uid: String, onResult: (Boolean) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                // Если документ есть и поле onboardingComplete = true
                val isDone = document.exists() && document.getBoolean("onboardingComplete") == true
                onResult(isDone)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }
}