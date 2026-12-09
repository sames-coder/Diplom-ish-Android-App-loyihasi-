package dev.samandar.uzpost.calculator_feature.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.sqrt

enum class ArTapStep {
    WAITING_SURFACE,
    TAP_BASE_1,     // 1-burchak
    TAP_BASE_2,     // Uzunlik bo'ylab 2-burchak
    TAP_BASE_3,     // Kenglik bo'ylab 3-burchak
    TAP_HEIGHT,     // Balandlik
    DONE
}

data class ArPoint3D(val x: Float, val y: Float, val z: Float)

data class ArUiState(
    val step            : ArTapStep  = ArTapStep.WAITING_SURFACE,
    val isPlaneDetected : Boolean    = false,
    val isFlashlightOn  : Boolean    = false, // Chiroq funksiyasi saqlab qolindi
    val base1           : ArPoint3D? = null,
    val base2           : ArPoint3D? = null,
    val base3           : ArPoint3D? = null,
    val topPoint        : ArPoint3D? = null,
    val lengthCm        : Float?     = null,
    val widthCm         : Float?     = null,
    val heightCm        : Float?     = null,
    val errorMessage    : String?    = null
)

@HiltViewModel
class ArMeasureViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ArUiState())
    val uiState: StateFlow<ArUiState> = _uiState.asStateFlow()

    fun onPlaneDetected() {
        _uiState.update { state ->
            state.copy(
                isPlaneDetected = true,
                step = if (state.step == ArTapStep.WAITING_SURFACE) ArTapStep.TAP_BASE_1 else state.step
            )
        }
    }

    fun toggleFlashlight() {
        _uiState.update { it.copy(isFlashlightOn = !it.isFlashlightOn) }
    }

    fun onTapPoint(x: Float, y: Float, z: Float) {
        val point = ArPoint3D(x, y, z)

        _uiState.update { state ->
            when (state.step) {
                ArTapStep.TAP_BASE_1 -> state.copy(base1 = point, step = ArTapStep.TAP_BASE_2)
                ArTapStep.TAP_BASE_2 -> state.copy(base2 = point, step = ArTapStep.TAP_BASE_3)
                ArTapStep.TAP_BASE_3 -> state.copy(base3 = point, step = ArTapStep.TAP_HEIGHT)
                ArTapStep.TAP_HEIGHT -> {
                    val dims = computeDimensions(state.base1!!, state.base2!!, state.base3!!, point)
                    state.copy(
                        topPoint = point,
                        step = ArTapStep.DONE,
                        lengthCm = dims.first,
                        widthCm = dims.second,
                        heightCm = dims.third
                    )
                }
                else -> state
            }
        }
    }

    fun reset() {
        _uiState.update { current ->
            ArUiState(
                isPlaneDetected = current.isPlaneDetected,
                isFlashlightOn  = current.isFlashlightOn, // Chiroq holati o'chib ketmaydi
                step = if (current.isPlaneDetected) ArTapStep.TAP_BASE_1 else ArTapStep.WAITING_SURFACE
            )
        }
    }

    // Haqiqiy 3D fazodagi Yevklid masofasi (Millimetr aniqligida ishlaydi)
    private fun computeDimensions(b1: ArPoint3D, b2: ArPoint3D, b3: ArPoint3D, top: ArPoint3D): Triple<Float, Float, Float> {
        val mToCm = 100f

        val dxL = b1.x - b2.x
        val dzL = b1.z - b2.z
        val lengthCm = (sqrt(dxL * dxL + dzL * dzL) * mToCm).coerceIn(1f, 300f)

        val dxW = b2.x - b3.x
        val dzW = b2.z - b3.z
        val widthCm = (sqrt(dxW * dxW + dzW * dzW) * mToCm).coerceIn(1f, 300f)

        val heightCm = (abs(top.y - b1.y) * mToCm).coerceIn(1f, 300f)

        return Triple(lengthCm, widthCm, heightCm)
    }
}