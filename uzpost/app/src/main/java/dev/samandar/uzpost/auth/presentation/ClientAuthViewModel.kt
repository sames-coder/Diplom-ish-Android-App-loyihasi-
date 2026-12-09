package dev.samandar.uzpost.auth.presentation


import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.auth.data.ClientAuthRepositoryImpl
import dev.samandar.uzpost.domain.model.ClientUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isCodeSent: Boolean = false,
    val successUser: ClientUser? = null,
    val error: String? = null
)

@HiltViewModel
class ClientAuthViewModel @Inject constructor(
    private val repository: ClientAuthRepositoryImpl
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    // Firebase'dan keladigan maxsus ID (Tasdiqlash uchun kerak)
    private var verificationId: String = ""

    // 1-QADAM: Telefon raqamni jo'natish
    fun sendCode(phone: String, activity: Activity) {
        _state.update { it.copy(isLoading = true, error = null) }

        repository.sendVerificationCode(
            phoneNumber = phone,
            activity = activity,
            onCodeSent = { id ->
                verificationId = id
                _state.update { it.copy(isLoading = false, isCodeSent = true) }
            },
            onVerificationFailed = { exception ->
                _state.update { it.copy(isLoading = false, error = exception.localizedMessage) }
            },
            onVerificationCompleted = { credential ->
                // Ba'zi telefonlarda SMS avtomatik o'qilib tasdiqlanadi!
                verifyCredential(credential)
            }
        )
    }

    // 2-QADAM: SMS kodni kiritib tasdiqlash
    fun verifyCode(code: String) {
        if (verificationId.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repository.verifySmsCode(verificationId, code)
            handleAuthResult(result)
        }
    }

    private fun verifyCredential(credential: PhoneAuthCredential) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val result = repository.signInWithCredential(credential)
            handleAuthResult(result)
        }
    }

    private fun handleAuthResult(result: Result<ClientUser>) {
        result.fold(
            onSuccess = { user ->
                // 🔥 Mijoz tizimga kirdi, endi uning ma'lumotlarini bazada yaratamiz
                saveUserToFirestore(user)
            },
            onFailure = { exception ->
                _state.update { it.copy(isLoading = false, error = exception.localizedMessage) }
            }
        )
    }

    private fun saveUserToFirestore(user: ClientUser) {
        val db = FirebaseFirestore.getInstance()

        val userData = mapOf(
            "uid" to user.uid,
            "phoneNumber" to user.phoneNumber,
            "fullName" to user.fullName,
            "pochtaId" to user.uid, // UID ning o'zi unikal QR-ID bo'ladi
            "createdAt" to System.currentTimeMillis(),
            "isVerified" to true
        )

        db.collection("users").document(user.uid).set(userData)
            .addOnSuccessListener {
                _state.update { it.copy(isLoading = false, successUser = user) }
            }
            .addOnFailureListener { e ->
                _state.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
    }
}