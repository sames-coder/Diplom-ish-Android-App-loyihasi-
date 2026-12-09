package dev.samandar.uzpost.smart_safe_drop_feature.presentation.event

sealed class SafeDropEvent {
    // 🔥 SafeDrop asosiy eventlari
    data class OnSafeDropToggled(val isAllowed: Boolean) : SafeDropEvent()
    data class OnInstructionChanged(val text: String) : SafeDropEvent()

    // 👤 Qo'shimcha shaxs eventlari
    data class OnToggleLeaveWithPerson(val isEnabled: Boolean) : SafeDropEvent()
    data class OnContactNameChanged(val name: String) : SafeDropEvent()
    data class OnContactPhoneChanged(val phone: String) : SafeDropEvent()

    // 📤 Jo'natuvchi eventlari
    data class OnSenderNameChanged(val name: String) : SafeDropEvent()
    data class OnSenderPhoneChanged(val phone: String) : SafeDropEvent()
    data class OnSenderAddressSelected(val address: String, val lat: Double, val lng: Double) : SafeDropEvent()

    // 📥 Qabul qiluvchi eventlari
    data class OnReceiverNameChanged(val name: String) : SafeDropEvent()
    data class OnReceiverPhoneChanged(val phone: String) : SafeDropEvent()
    data class OnReceiverAddressSelected(val address: String, val lat: Double, val lng: Double) : SafeDropEvent()
}