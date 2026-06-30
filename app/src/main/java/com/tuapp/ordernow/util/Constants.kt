package com.tuapp.ordernow.util

object Constants {
    const val MAX_LOGIN_ATTEMPTS = 3
    const val MIN_AGE = 18

    const val MAX_DELIVERY_DISTANCE_KM = 10.0
    const val ECO_COURIER_RADIUS_KM = 2.0
    const val DELIVERY_CONFIRMATION_RADIUS_M = 100.0

    const val RESCUE_MIN_DISCOUNT = 40
    const val CASH_PAYMENT_LIMIT = 50.0
    const val REFUND_WINDOW_MINUTES = 30

    const val CO2_NORMAL_PRODUCT = 10.0
    const val CO2_RESCUE_PRODUCT = 3.0
    const val CO2_BIODEGRADABLE_BONUS = -5.0

    const val ECO_POINTS_PER_BIODEGRADABLE = 10
    const val ECO_POINTS_PER_RESCUE = 15

    const val DATABASE_NAME = "ordernow_db"
}
