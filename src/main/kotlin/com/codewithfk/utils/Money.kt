package com.codewithfk.utils

import java.math.BigDecimal

// All money is in US cents: Int for the price of one item, Long for totals, which could overflow an Int.

/** e.g. 1299 -> "$12.99". Only for text, the API sends the cents. */
fun formatUsd(cents: Long): String = "$" + BigDecimal.valueOf(cents, 2).toPlainString()

/** [percent] of [cents], rounded half up to a whole cent. Neither can be negative. */
fun percentOf(cents: Long, percent: Int): Long = (cents * percent + 50) / 100
