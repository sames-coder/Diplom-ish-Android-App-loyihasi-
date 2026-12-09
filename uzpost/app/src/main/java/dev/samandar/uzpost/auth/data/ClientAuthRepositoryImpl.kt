package dev.samandar.uzpost.auth.data


import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import dev.samandar.uzpost.domain.model.ClientUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ClientAuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) {
    // SMS kodni jo'natish funksiyasi
    fun sendVerificationCode(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit, // Verification ID qaytadi
        onVerificationFailed: (Exception) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit // Avtomatik tasdiqlansa
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)       // Telefon raqam (+998...)
            .setTimeout(60L, TimeUnit.SECONDS) // Kutish vaqti
            .setActivity(activity)             // ReCAPTCHA uchun kerak
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    onCodeSent(verificationId)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e)
                }

                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    onVerificationCompleted(credential)
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // Olingan kod va Verification ID orqali tizimga kirish
    suspend fun verifySmsCode(verificationId: String, smsCode: String): Result<ClientUser> =
        withContext(Dispatchers.IO) {
            try {
                val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
                signInWithCredential(credential)
            } catch (e: Exception) {
                Result.failure(Exception("Kod noto'g'ri yoki muddati tugagan!"))
            }
        }

    // Kredensial (Avtomatik yoki Qo'lda) orqali Auth'ga kirish
    suspend fun signInWithCredential(credential: PhoneAuthCredential): Result<ClientUser> =
        withContext(Dispatchers.IO) {
            try {
                val result = auth.signInWithCredential(credential).await()
                val user = result.user

                if (user != null) {
                    // Muvaffaqiyatli! ClientUser modelini qaytaramiz
                    Result.success(
                        ClientUser(
                            uid = user.uid,
                            phoneNumber = user.phoneNumber ?: "",
                            fullName = "Yangi Mijoz",
                            pochtaId = user.uid // 🔥 TODO() o'rniga to'g'ridan-to'g'ri user.uid ni beramiz
                        )
                    )
                } else {
                    Result.failure(Exception("Foydalanuvchi ma'lumotlari topilmadi"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}