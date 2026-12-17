package com.yallaseva.models_api.payment_cashfree.order.res

data class OrderRes(
    val cf_order_id: Long,
    val created_at: String,
    val customer_details: OrderResCustomerDetails,
    val entity: String,
    val order_amount: Int,
    val order_currency: String,
    val order_expiry_time: String,
    val order_id: String,
    val order_meta: OrderResMeta,
    val order_note: Any,
    val order_splits: List<Any>,
    val order_status: String,
    val order_tags: Any,
    val payment_session_id: String,
    val payments: Payments,
    val refunds: Refunds,
    val settlements: Settlements,
    val terminal_data: Any
)