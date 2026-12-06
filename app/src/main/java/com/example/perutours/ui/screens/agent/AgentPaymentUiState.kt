package com.example.perutours.ui.screens.agent

import com.example.perutours.data.model.Payment
import com.example.perutours.data.model.Reservation
import com.example.perutours.data.repository.PaymentValidator
import com.example.perutours.domain.payment.VoucherValidator
import com.example.perutours.ui.screens.payment.VoucherOcrState

data class AgentPaymentsUiState(
    val isLoading: Boolean = false,
    val payments: List<Payment> = emptyList(),
    val clientNames: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

data class AgentPaymentDetailUiState(
    val isLoading: Boolean = false,
    val payment: Payment? = null,
    val reservation: Reservation? = null,
    val clientName: String? = null,
    val voucherOcr: VoucherOcrState = VoucherOcrState.Idle,
    val bankReceiptConfirmed: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val resolutionMessage: String? = null
) {
    val isResolved: Boolean
        get() = payment?.status != null && payment.status != Payment.STATUS_PENDING

    val matchesReservation: Boolean
        get() {
            val pay = payment ?: return false
            val booking = reservation ?: return false
            return pay.reservationId == booking.id && pay.quotationId == booking.quotationId &&
                pay.clientId == booking.clientId && pay.agentId == booking.agentId &&
                booking.paymentId == pay.id && booking.status == Reservation.STATUS_PAYMENT_PENDING &&
                pay.currency == booking.currency && PaymentValidator.isValidSubmittedPayment(pay) &&
                booking.totalAmount.isFinite() &&
                PaymentValidator.amountMatchesReservation(pay.amount, booking.totalAmount)
        }

    val voucherAssessment
        get() = (voucherOcr as? VoucherOcrState.Read)?.let {
            VoucherValidator.assess(it.result, reservation?.totalAmount, reservation?.currency.orEmpty(),
                reservation?.createdAtMillis ?: 0L, payment?.submittedAtMillis ?: 0L)
        }

    val canApprove: Boolean
        get() = !isLoading && !isSubmitting && !isResolved && matchesReservation &&
            bankReceiptConfirmed && voucherAssessment?.hasBlockingIssues != true &&
            when (val reading = voucherOcr) {
                is VoucherOcrState.Read -> reading.result.hasData
                VoucherOcrState.Unavailable -> true
                else -> false
            }
}
