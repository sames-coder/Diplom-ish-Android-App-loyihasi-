package dev.samandar.uzpost.smart_safe_drop_feature.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.ParcelOrder
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.SafeDropInfo
import dev.samandar.uzpost.smart_safe_drop_feature.domain.repository.OrderRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderRepository {

    override suspend fun createParcelOrder(
        trackCode: String,
        receiverPochtaId: String?,
        senderName: String,
        senderPhone: String,
        senderAddress: String,
        senderLat: Double,
        senderLng: Double,
        receiverName: String,
        receiverPhone: String,
        receiverAddress: String,
        receiverLat: Double,
        receiverLng: Double,
        safeDropInfo: SafeDropInfo
    ): Result<Boolean> {
        return try {
            val currentUserId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid

            val orderData = mutableMapOf<String, Any?>(
                "trackCode" to trackCode,
                "receiverPochtaId" to (receiverPochtaId ?: currentUserId),
                "senderName" to senderName,
                "senderPhone" to senderPhone,
                "senderAddress" to senderAddress,
                "senderLat" to senderLat,
                "senderLng" to senderLng,
                "receiverName" to receiverName,
                "receiverPhone" to receiverPhone,
                "receiverAddress" to receiverAddress,
                "receiverLat" to receiverLat,
                "receiverLng" to receiverLng,
                "parcelType" to "Posilka",
                "weightGram" to 3000,
                "priceUzs" to 42000,
                "status" to "CREATED",
                "createdAt" to System.currentTimeMillis()
            )

            // 3. SafeDrop ma'lumotlarini qo'shamiz
            orderData["safeDropInfo"] = mapOf(
                "isAllowed" to safeDropInfo.isAllowed,
                "instruction" to safeDropInfo.instruction.orEmpty(),
                "proofImageUrl" to safeDropInfo.proofImageUrl,
                "dropLatitude" to safeDropInfo.dropLatitude,
                "dropLongitude" to safeDropInfo.dropLongitude,
                "droppedAtTimestamp" to safeDropInfo.droppedAtTimestamp
            )

            // 4. Firestore-ga yozish
            firestore.collection("parcels")
                .document(trackCode)
                .set(orderData)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            // Loglashni unutmaymiz
            println("Firestore error: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 🔥 Professional yordamchi funksiya:
     * Telefon raqam orqali foydalanuvchi UID sini topib beradi.
     */
    private suspend fun findUserUidByPhone(phone: String): String? {
        return try {
            val snapshot = firestore.collection("users")
                .whereEqualTo("phoneNumber", phone)
                .limit(1) // Faqat bittasini olish kifoya
                .get()
                .await()

            snapshot.documents.firstOrNull()?.getString("uid")
        } catch (e: Exception) {
            null
        }
    }



    override fun getMyParcels(): Flow<List<ParcelOrder>> = callbackFlow {
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        // 🔥 Mijoz ham yuboruvchi (sender), ham qabul qiluvchi (receiver) bo'lgan
        // barcha posilkalarni bitta ro'yxatda ko'rishi kerak
        val query = firestore.collection("parcels")
            .where(
                com.google.firebase.firestore.Filter.or(
                    com.google.firebase.firestore.Filter.equalTo("senderPochtaId", currentUser.uid),
                    com.google.firebase.firestore.Filter.equalTo("receiverPochtaId", currentUser.uid)
                )
            )
        // .orderBy("createdAt", Query.Direction.DESCENDING) // Filter.or ishlatilganda orderBy biroz qiyinroq, vaqtincha buni o'chirib turing

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("OrderRepo", "Firestore error: ${error.message}")
                close(error)
                return@addSnapshotListener
            }

            val orders = snapshot?.documents?.mapNotNull { doc ->
                try { mapDocumentToParcelOrder(doc) } catch (e: Exception) { null }
            } ?: emptyList()

            // Saralashni kodning o'zida (Kotlin'da) qilamiz, shunda Index muammosi bo'lmaydi
            val sortedOrders = orders.sortedByDescending { it.createdAt }

            trySend(sortedOrders).isSuccess
        }

        awaitClose { listener.remove() }
    }
    /**
     * 🔥 Private Mapper: Kodni toza saqlash uchun alohida funksiya
     */
    private fun mapDocumentToParcelOrder(doc: com.google.firebase.firestore.DocumentSnapshot): ParcelOrder {
        val status = doc.getString("status") ?: "CREATED"

        @Suppress("UNCHECKED_CAST")
        val safeDrop = doc.get("safeDropInfo") as? Map<String, Any>

        return ParcelOrder(
            trackCode = doc.getString("trackCode") ?: doc.id,
            status = status,
            createdAt = doc.getLong("createdAt") ?: 0L,
            isDelivered = status.contains("DELIVERED", ignoreCase = true),

            receiverPochtaId = doc.getString("receiverPochtaId"),

            senderName = doc.getString("senderName") ?: "Noma'lum",
            senderPhone = doc.getString("senderPhone") ?: "",
            senderAddress = doc.getString("senderAddress") ?: "",
            senderLat = doc.getDouble("senderLat"),
            senderLng = doc.getDouble("senderLng"),

            receiverName = doc.getString("receiverName") ?: "Noma'lum",
            receiverPhone = doc.getString("receiverPhone") ?: "",
            receiverAddress = doc.getString("receiverAddress") ?: "",
            receiverLat = doc.getDouble("receiverLat"),
            receiverLng = doc.getDouble("receiverLng"),

            imageUrl = safeDrop?.get("proofImageUrl") as? String,
            lat = safeDrop?.get("dropLatitude") as? Double,
            lng = safeDrop?.get("dropLongitude") as? Double,
            instruction = safeDrop?.get("instruction") as? String
        )
    }
}