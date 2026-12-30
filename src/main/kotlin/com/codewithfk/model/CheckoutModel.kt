package com.codewithfk.model

import kotlinx.serialization.Serializable

/** All amounts are in cents. */
@Serializable
data class CheckoutModel(
    val subTotal: Long,
    val totalAmount: Long,
    val tax: Long,
    val deliveryFee: Long
)