package com.yallaseva.models_api.payment_cashfree.order.req

data class OrderReq(
    val order_amount: Int,
    val order_currency: String,
    val order_id: String,
    val customer_details: OrderReqCustomerDetails,
    val order_meta: OrderReqMeta
)