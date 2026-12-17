package com.example.livi.service

object VNPayConfig {
    const val VNPAY_TMN_CODE = "ZEMKFMD7"
    const val VNPAY_HASH_SECRET = "8BJ16WHHG9BMIKWB0C8URU7IBCBRRZ9Z"
    const val VNPAY_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html"
    const val RETURN_URL = "shoesstoreapp://payment_result"

    const val STATUS_SUCCESS = "00"
    const val STATUS_FAILED = "01"
    const val STATUS_PENDING = "02"
}
