package dev.samandar.uzpost.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.domain.model.ClientUser
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.ParcelOrder
import dev.samandar.uzpost.smart_safe_drop_feature.domain.repository.OrderRepository
import kotlinx.coroutines.flow.*
import javax.inject.Inject

/**
 * 🔥 Senior Level Profile UI State
 */
data class ProfileState(
    val isLoading: Boolean = true,
    val activeOrders: List<ParcelOrder> = emptyList(),
    val deliveredOrders: List<ParcelOrder> = emptyList(),
    val userName: String = "Foydalanuvchi",
    val userPhone: String = "",
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: OrderRepository,
    private val auth: FirebaseAuth // DI orqali kiritish qulayroq
) : ViewModel() {

    // 1. Auth ma'lumotlarini o'qib olamiz
    private val currentUser = auth.currentUser


    // ProfileViewModel.kt ichida
    val currentUserModel: ClientUser? = auth.currentUser?.let { firebaseUser ->
        ClientUser(
            uid = firebaseUser.uid,
            phoneNumber = firebaseUser.phoneNumber ?: "",
            fullName = firebaseUser.displayName ?: "Samandar Madaminov",
            pochtaId = firebaseUser.uid // Pochta-ID sifatida UID ni ishlatamiz
        )
    }

    // 2. Ma'lumotlarni Flow orqali professional tarzda birlashtiramiz
    // Bu usulda UI faqat bitta state'ni tinglaydi (Single Source of Truth)
    val state: StateFlow<ProfileState> = repository.getMyParcels()
        .map { allOrders ->
            ProfileState(
                isLoading = false,
                activeOrders = allOrders.filter { !it.isDelivered },
                deliveredOrders = allOrders.filter { it.isDelivered },
                userName = currentUser?.displayName ?: "Samandar Madaminov",
                userPhone = currentUser?.phoneNumber ?: "+998 90 123 45 67"
            )
        }
        .onStart {
            // Yuklanish boshlanganda
            emit(ProfileState(isLoading = true))
        }
        .catch { e ->
            // Xatolik yuz berganda
            emit(ProfileState(isLoading = false, error = e.localizedMessage))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Dastur fonda bo'lsa 5 soniyadan keyin to'xtaydi
            initialValue = ProfileState(isLoading = true)
        )

    /**
     * Tizimdan chiqish (Logout)
     */
    fun signOut() {
        auth.signOut()
    }
}