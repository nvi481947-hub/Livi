package com.example.livi.model

class OrderStats (
    val totalOrders: Int = 0,
    val pendingOrders: Int = 0,
    val confirmedOrders: Int = 0,
    val shippingOrders: Int = 0,
    val completedOrders: Int = 0,
    val cancelledOrders: Int = 0,
    val totalRevenue: Long = 0L
)

