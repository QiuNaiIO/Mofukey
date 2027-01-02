package com.mofukey

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

@Serializable
internal data class PaymentOrderRequest(
    val productId: String,
    val method: String,
    val userId: String = "",
    val platform: String = "",
)

@Serializable
internal data class PaymentClientAction(
    val type: String = "",
    val url: String = "",
    val text: String = "",
)

@Serializable
internal data class PaymentOrderResponse(
    val id: String = "",
    val status: String = "",
    val method: String = "",
    val amountCents: Int = 0,
    val tier: String = "",
    val token: String = "",
    val clientAction: PaymentClientAction? = null,
    val error: String = "",
    val message: String = "",
)

@Serializable
internal data class PaymentMethodInfo(
    val id: String = "",
    val label: String = "",
    val enabled: Boolean = false,
    val reason: String = "",
    val description: String = "",
)

@Serializable
internal data class PaymentMethodsResponse(
    val mode: String = "",
    val methods: List<PaymentMethodInfo> = emptyList(),
)

internal enum class PaymentMethodOption(
    val id: String,
    val label: String,
    val icon: String,
    val hint: String,
) {
    Wechat("wechat", "微信支付", "message-circle", "打开微信完成支付"),
    Alipay("alipay", "支付宝", "wallet", "打开支付宝完成支付"),
    Card("card", "银行卡", "credit-card", "跳转安全收银台支付"),
}

internal fun parsePaymentOrder(raw: String?): PaymentOrderResponse? =
    raw?.let { runCatching { MofukeyJson.decodeFromString<PaymentOrderResponse>(it) }.getOrNull() }

internal fun parsePaymentMethods(raw: String?): PaymentMethodsResponse? =
    raw?.let { runCatching { MofukeyJson.decodeFromString<PaymentMethodsResponse>(it) }.getOrNull() }

internal suspend fun PlatformBackend.requestPaymentOrder(request: PaymentOrderRequest): PaymentOrderResponse? =
    parsePaymentOrder(createPaymentOrder(MofukeyJson.encodeToString(request)))

internal suspend fun PlatformBackend.refreshPaymentOrder(order: PaymentOrderResponse): PaymentOrderResponse? {
    val raw = if (order.clientAction?.type == "demo") {
        completeDemoPayment(order.id, order.token)
    } else {
        syncPaymentOrder(order.id, order.token)
    }
    return parsePaymentOrder(raw)
}
