package dev.samandar.uzpostCourier.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.uzpostCourier.domain.CourierParcel
import dev.samandar.uzpostCourier.domain.CourierRepository
import dev.samandar.uzpostCourier.domain.DeliveryType
import dev.samandar.uzpostCourier.domain.ParcelStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class CourierRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : CourierRepository {

    override fun getAssignedParcels(): Flow<List<CourierParcel>> = callbackFlow {
        val listener = firestore.collection("parcels")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val parcels = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val statusStr = doc.getString("status") ?: "CREATED"
                        val safeDropMap = doc.get("safeDropInfo") as? Map<String, Any>

                        CourierParcel(
                            trackCode = doc.getString("trackCode").orEmpty(),
                            receiverName = doc.getString("receiverName") ?: "Noma'lum",

                            // 🔥 Ikkala variant uchun ham xavfsiz o'qish (Fallback mexanizmi)
                            receiverPhone = doc.getString("receiverPhone") ?: doc.getString("phone") ?: "Raqam yo'q",
                            phone = doc.getString("phone") ?: doc.getString("receiverPhone") ?: "Raqam yo'q",

                            receiverAddress = doc.getString("receiverAddress") ?: doc.getString("address") ?: "Manzil topilmadi",
                            address = doc.getString("address") ?: doc.getString("receiverAddress") ?: "Manzil topilmadi",

                            // 📍 Koordinatalar
                            receiverLat = doc.getDouble("receiverLat") ?: doc.getDouble("lat"),
                            receiverLng = doc.getDouble("receiverLng") ?: doc.getDouble("lng"),

                            status = runCatching { ParcelStatus.valueOf(statusStr) }.getOrDefault(ParcelStatus.OUT_FOR_DELIVERY),
                            isSafeDropAllowed = safeDropMap?.get("isAllowed") as? Boolean ?: false,
                            safeDropInstruction = safeDropMap?.get("instruction") as? String
                        )
                    } catch (e: Exception) {
                        null
                    }
                }.orEmpty()

                trySend(parcels)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getParcelDetails(trackCode: String): Result<CourierParcel> = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection("parcels").document(trackCode).get().await()

            if (snapshot.exists()) {
                val statusStr = snapshot.getString("status") ?: "CREATED"
                val safeDropMap = snapshot.get("safeDropInfo") as? Map<String, Any>

                val parcel = CourierParcel(
                    trackCode = snapshot.getString("trackCode").orEmpty(),
                    receiverName = snapshot.getString("receiverName") ?: "Noma'lum",

                    // 🔥 Bu yerda ham xuddi shunday xavfsiz o'qish
                    receiverPhone = snapshot.getString("receiverPhone") ?: snapshot.getString("phone") ?: "Raqam yo'q",
                    phone = snapshot.getString("phone") ?: snapshot.getString("receiverPhone") ?: "Raqam yo'q",

                    receiverAddress = snapshot.getString("receiverAddress") ?: snapshot.getString("address") ?: "Manzil topilmadi",
                    address = snapshot.getString("address") ?: snapshot.getString("receiverAddress") ?: "Manzil topilmadi",

                    receiverLat = snapshot.getDouble("receiverLat") ?: snapshot.getDouble("lat"),
                    receiverLng = snapshot.getDouble("receiverLng") ?: snapshot.getDouble("lng"),

                    status = runCatching { ParcelStatus.valueOf(statusStr) }.getOrDefault(ParcelStatus.OUT_FOR_DELIVERY),
                    isSafeDropAllowed = safeDropMap?.get("isAllowed") as? Boolean ?: false,
                    safeDropInstruction = safeDropMap?.get("instruction") as? String
                )
                Result.success(parcel)
            } else {
                Result.failure(Exception("Posilka tizimdan topilmadi."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun completeDelivery(
        trackCode: String,
        deliveryType: DeliveryType
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val updateData = buildMap<String, Any> {
                when (deliveryType) {
                    is DeliveryType.Standard -> {
                        put("status", "DELIVERED")
                        put("deliveredAt", System.currentTimeMillis())
                    }
                    is DeliveryType.SafeDrop -> {
                        val base64Image = compressImageToBase64(context, deliveryType.photoUri)

                        put("status", "DELIVERED_SAFE_DROP")
                        put("safeDropInfo.proofImageUrl", "data:image/jpeg;base64,$base64Image")
                        put("safeDropInfo.dropLatitude", deliveryType.lat)
                        put("safeDropInfo.dropLongitude", deliveryType.lng)
                        put("safeDropInfo.droppedAtTimestamp", System.currentTimeMillis())
                    }
                }
            }

            firestore.collection("parcels").document(trackCode).update(updateData).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun compressImageToBase64(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
                ?: throw IllegalArgumentException("Rasmni o'qishda xatolik yuz berdi.")

            val scaledBitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                originalBitmap.width / 2,
                originalBitmap.height / 2,
                true
            )

            ByteArrayOutputStream().use { outputStream ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)

                originalBitmap.recycle()
                if (originalBitmap != scaledBitmap) {
                    scaledBitmap.recycle()
                }

                Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            }
        } ?: throw IllegalArgumentException("Kamera fayliga kirish imkonsiz.")
    }



    override suspend fun verifyAndCompleteDelivery(
        trackCode: String,
        scannedPochtaId: String
    ): Result<Boolean> {
        return try {
            // 1. Firestore-dan posilka ma'lumotlarini bir marta o'qib olamiz
            val parcelDoc = firestore.collection("parcels").document(trackCode).get().await()

            if (!parcelDoc.exists()) {
                return Result.failure(Exception("Posilka topilmadi!"))
            }

            // 2. Bazadagi haqiqiy qabul qiluvchi ID-sini olamiz
            val originalReceiverId = parcelDoc.getString("receiverPochtaId")

            // 3. LOGIKA: Skaner qilingan kod bazadagi bilan bir xilmi?
            if (originalReceiverId == scannedPochtaId) {
                // ✅ TASDIQLANDI: Statusni yangilaymiz
                firestore.collection("parcels").document(trackCode)
                    .update(
                        "status", "DELIVERED",
                        "deliveredAt", System.currentTimeMillis()
                    ).await()

                Result.success(true)
            } else {
                // ❌ XATO ID: Boshqa odamning QR kodi skaner qilindi
                Result.failure(Exception("Xato: Ushbu QR-kod ushbu posilkaga tegishli emas!"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}