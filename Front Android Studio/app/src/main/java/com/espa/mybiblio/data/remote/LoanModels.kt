package com.espa.mybiblio.data.remote

data class LoanRemoteModel(
    val id: Int,
    val book: BookRemoteModel,
    val loan_date: String,
    val return_date: String?,
    val status: String,
    val late_fee: Double
)

data class ReturnResponse(
    val loan: LoanRemoteModel,
    val late_fee: String
)

data class ReservationRemoteModel(
    val id: Int,
    val book: BookRemoteModel,
    val reservation_date: String,
    val status: String
)
