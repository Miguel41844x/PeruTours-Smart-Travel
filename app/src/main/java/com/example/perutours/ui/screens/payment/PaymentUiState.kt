package com.example.perutours.ui.screens.payment

import android.net.Uri
import com.example.perutours.data.repository.PaymentUploadState
import com.example.perutours.data.repository.PaymentValidator
import com.example.perutours.domain.payment.VoucherValidator

data class PaymentUiState(
    val voucherUri: Uri? = null,
    val voucherOcr: VoucherOcrState = VoucherOcrState.Idle,
    val paymentMethod: String? = null,
    val isPreparing: Boolean = false,
    val uploadState: PaymentUploadState = PaymentUploadState.Idle,
    // HU07: el importe y la moneda autoritativos se leen de la reserva
    // en Firestore; el total recibido por navegación es solo informativo.
    val reservationAmount: Double? = null,
    val reservationId: String = "",
    val reservationQuotationId: String = "",
    val reservationCreatedAtMillis: Long = 0L,
    val reservationCurrency: String = "PEN",
    val reservationStatus: String = "",
    val isLoadingReservation: Boolean = true,
    val errorMessage: String? = null
) {
    val paymentMethods: List<String>
        get() = PaymentValidator.ALLOWED_METHODS

    val canChangeVoucher: Boolean
        get() = !isPreparing &&
            (uploadState is PaymentUploadState.Idle || uploadState is PaymentUploadState.Error)

    val canSubmit: Boolean
        get() = voucherUri != null
            && paymentMethod != null
            && canChangeVoucher
            && !isLoadingReservation
            && voucherOcr is VoucherOcrState.Read && voucherOcr.result.hasData
            && reservationAmount?.let { it.isFinite() && it > 0 } == true
            && PaymentValidator.isValidCurrency(reservationCurrency)
            && reservationId.isNotBlank() && reservationQuotationId.isNotBlank()
            && voucherAssessment?.hasBlockingIssues != true
            && PaymentValidator.canClientSubmit(reservationStatus)

    val voucherAssessment
        get() = (voucherOcr as? VoucherOcrState.Read)?.let {
            VoucherValidator.assess(it.result, reservationAmount, reservationCurrency, reservationCreatedAtMillis)
        }
}
