package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.domain.Order
import com.example.domain.StoreConstants

fun sendOrderViaWhatsApp(
    context: Context,
    order: Order,
    storeWhatsappNumber: String
) {
    val message = StoreConstants.buildWhatsAppOrderMessage(order)
    val digits = storeWhatsappNumber.filter { it.isDigit() }
    val normalizedPhone = when {
        digits.startsWith("01") && digits.length == 11 -> "2$digits"
        digits.isNotBlank() -> digits
        else -> ""
    }

    if (normalizedPhone.isNotBlank()) {
        val waUri = Uri.parse("https://wa.me/$normalizedPhone?text=${Uri.encode(message)}")
        val viewIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(viewIntent)
            return
        } catch (_: Exception) {
            // Fall back to standard share sheet below
        }
    }

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "طلب رقم ${order.code} - عبدالسلام العمدة")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        val chooser = Intent.createChooser(shareIntent, "إرسال تفاصيل الطلب عبر واتساب")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (_: Exception) {
        Toast.makeText(context, "تعذر فتح تطبيق المشاركة أو واتساب", Toast.LENGTH_SHORT).show()
    }
}
