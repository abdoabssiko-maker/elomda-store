package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CartItem
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.Product
import com.example.domain.SavedAddress
import com.example.domain.StoreConstants
import com.example.ui.components.ProductThumbRaw
import com.example.ui.components.sendOrderViaWhatsApp
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.OfferRed
import com.example.ui.theme.OfferRedSoft
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldBorder
import com.example.ui.theme.SuccessEmeraldSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberSoft
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    products: List<Product>,
    addresses: List<SavedAddress>,
    storeWhatsappNumber: String,
    onBack: () -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateOrders: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onUpdateQty: (String, Int, Int?) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onSubmitOrder: suspend (
        customerName: String,
        phone: String,
        address: String,
        notes: String,
        rememberAddress: Boolean,
        orderItems: List<OrderItem>,
        subtotal: Double,
        delivery: Double,
        total: Double
    ) -> Order
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var placedOrder by remember { mutableStateOf<Order?>(null) }
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var rememberAddress by remember { mutableStateOf(true) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val orderConfirmation = placedOrder
    if (orderConfirmation != null) {
        OrderSuccessView(
            order = orderConfirmation,
            onSendWhatsApp = {
                sendOrderViaWhatsApp(context, orderConfirmation, storeWhatsappNumber)
            },
            onViewOrders = onNavigateOrders,
            onContinueShopping = {
                placedOrder = null
                onBack()
            }
        )
        return
    }

    val subtotal = remember(cartItems) { cartItems.sumOf { it.price * it.qty } }
    val delivery = remember(subtotal) { StoreConstants.deliveryFor(subtotal) }
    val total = subtotal + delivery
    val belowMinOrder = subtotal < StoreConstants.MIN_ORDER

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("cart_screen")
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Stone100)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Stone800
                        )
                    }
                    Column {
                        Text(
                            text = "سلة المشتريات",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Stone900
                        )
                        if (cartItems.isNotEmpty()) {
                            Text(
                                text = "${cartItems.sumOf { it.qty }} وحدة في السلة",
                                style = MaterialTheme.typography.bodySmall,
                                color = Stone500
                            )
                        }
                    }
                }

                if (cartItems.isNotEmpty()) {
                    TextButton(
                        onClick = onClearCart,
                        modifier = Modifier.testTag("clear_cart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = OfferRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تفريغ",
                            color = OfferRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (cartItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurfaceWarm),
                    border = BorderStroke(1.dp, Stone200)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = "سلة المشتريات فارغة حاليًا",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Stone900
                        )
                        Text(
                            text = "أضف احتياجاتك من الزيوت والأرز والمشروبات والمنظفات بأسعار الجملة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Stone500,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onNavigateCategories,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "تصفح الأقسام الآن",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            // Free delivery banner
            item {
                val isFree = subtotal >= StoreConstants.FREE_DELIVERY_OVER
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isFree) SuccessEmeraldSoft else WarningAmberSoft,
                    border = BorderStroke(1.dp, if (isFree) SuccessEmeraldBorder else WarningAmberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            tint = if (isFree) SuccessEmerald else WarningAmber
                        )
                        Text(
                            text = if (isFree) {
                                "تم تفعيل التوصيل المجاني لطلبك!"
                            } else {
                                "أضف ${StoreConstants.money(StoreConstants.FREE_DELIVERY_OVER - subtotal)} للحصول على توصيل مجاني (بدلاً من ${StoreConstants.money(StoreConstants.DELIVERY_FEE)})"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFree) SuccessEmerald else WarningAmber
                        )
                    }
                }
            }

            // Cart items
            items(cartItems, key = { it.key }) { line ->
                val matchingProd = products.firstOrNull { it.sku == line.sku }
                val cap = if (matchingProd != null) {
                    StoreConstants.limitFor(matchingProd, line.unitLabel)
                } else {
                    StoreConstants.limitFor(line)
                }
                val atMax = cap != null && line.qty >= cap

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cart_item_${line.sku}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Stone200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProductThumbRaw(
                            image = line.image ?: matchingProd?.image ?: matchingProd?.remoteImage,
                            emoji = line.emoji,
                            categorySlug = matchingProd?.categorySlug ?: "",
                            contentDescription = line.name,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenProduct(line.sku) },
                            emojiSize = 30.sp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = line.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Stone900,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenProduct(line.sku) }
                            )
                            Text(
                                text = "${line.unitLabel} · ${StoreConstants.money(line.price)}",
                                fontSize = 12.sp,
                                color = Stone500
                            )
                            Text(
                                text = StoreConstants.money(line.price * line.qty),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = BrandPrimary
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { onRemoveItem(line.key) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "حذف الصنف",
                                    tint = Stone400,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Stone100)
                                    .padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .clickable { onUpdateQty(line.key, line.qty - 1, cap) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "تقليل",
                                        tint = Stone800,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = line.qty.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Stone900,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (atMax) BrandSecondary.copy(alpha = 0.4f) else BrandSecondary
                                        )
                                        .clickable(enabled = !atMax) {
                                            onUpdateQty(line.key, line.qty + 1, cap)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "زيادة",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Min order warning
            if (belowMinOrder) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = OfferRedSoft,
                        border = BorderStroke(1.dp, OfferRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = OfferRed
                            )
                            Text(
                                text = "الحد الأدنى للطلب ${StoreConstants.money(StoreConstants.MIN_ORDER)} — متبقي ${StoreConstants.money(StoreConstants.MIN_ORDER - subtotal)} لإتمام الطلب.",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OfferRed
                            )
                        }
                    }
                }
            }

            // Saved addresses quick fill
            if (addresses.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "عناوين محفوظة (اضغط للاختيار)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone600
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(addresses, key = { it.id }) { saved ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            customerName = saved.name
                                            phone = saved.phone
                                            address = saved.address
                                            formError = null
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = BrandSurfaceWarm,
                                    border = BorderStroke(1.dp, Stone200)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = BrandPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = saved.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = Stone900
                                            )
                                            Text(
                                                text = saved.address,
                                                fontSize = 11.sp,
                                                color = Stone500,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Checkout form
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Stone200)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "بيانات التوصيل والمستلم",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Stone900
                        )

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; formError = null },
                            label = { Text("الاسم بالكامل") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; formError = null },
                            label = { Text("رقم الموبايل") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; formError = null },
                            label = { Text("العنوان بالتفصيل (المنطقة، الشارع، رقم المحل/الشقة)") },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input")
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("ملاحظات إضافية (اختياري)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { rememberAddress = !rememberAddress }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = rememberAddress,
                                onCheckedChange = { rememberAddress = it },
                                colors = CheckboxDefaults.colors(checkedColor = BrandSecondary)
                            )
                            Icon(
                                imageVector = Icons.Outlined.BookmarkAdded,
                                contentDescription = null,
                                tint = BrandSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "حفظ العنوان للطلبات القادمة",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone800
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandSurfaceWarm,
                            border = BorderStroke(1.dp, Stone200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Payments,
                                    contentDescription = null,
                                    tint = BrandPrimary
                                )
                                Text(
                                    text = "طريقة الدفع: الدفع عند الاستلام (كاش)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Stone800
                                )
                            }
                        }

                        if (formError != null) {
                            Text(
                                text = formError!!,
                                color = OfferRed,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Summary & Submit
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurfaceWarm),
                    border = BorderStroke(1.dp, Stone200)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryRow("إجمالي المنتجات", StoreConstants.money(subtotal))
                        SummaryRow(
                            "رسوم التوصيل",
                            if (delivery == 0.0) "مجانًا" else StoreConstants.money(delivery),
                            highlight = delivery == 0.0
                        )
                        HorizontalDivider(color = Stone200)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الإجمالي المطلوب",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Stone900
                            )
                            Text(
                                text = StoreConstants.money(total),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = BrandPrimary
                            )
                        }

                        Button(
                            onClick = {
                                when {
                                    belowMinOrder -> formError = "الحد الأدنى للطلب ${StoreConstants.money(StoreConstants.MIN_ORDER)}"
                                    customerName.isBlank() -> formError = "يرجى إدخال اسم المستلم"
                                    phone.filter { it.isDigit() }.length < 8 -> formError = "يرجى إدخال رقم موبايل صحيح"
                                    address.isBlank() -> formError = "يرجى إدخال العنوان بالتفصيل"
                                    else -> {
                                        isSubmitting = true
                                        formError = null
                                        val orderItems = cartItems.map { line ->
                                            val cat = products.firstOrNull { it.sku == line.sku }?.categorySlug.orEmpty()
                                            OrderItem(
                                                key = line.key,
                                                sku = line.sku,
                                                name = line.name,
                                                unitLabel = line.unitLabel,
                                                price = line.price,
                                                qty = line.qty,
                                                emoji = line.emoji,
                                                categorySlug = cat
                                            )
                                        }
                                        scope.launch {
                                            val created = onSubmitOrder(
                                                customerName,
                                                phone,
                                                address,
                                                notes,
                                                rememberAddress,
                                                orderItems,
                                                subtotal,
                                                delivery,
                                                total
                                            )
                                            isSubmitting = false
                                            placedOrder = created
                                        }
                                    }
                                }
                            },
                            enabled = !belowMinOrder && !isSubmitting,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandSecondary,
                                disabledContainerColor = Stone200
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_order_button")
                        ) {
                            Text(
                                text = if (isSubmitting) "جاري تأكيد الطلب..." else "تأكيد الطلب الآن",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Stone600)
        Text(
            text = value,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            color = if (highlight) SuccessEmerald else Stone900
        )
    }
}

@Composable
private fun OrderSuccessView(
    order: Order,
    onSendWhatsApp: () -> Unit,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("order_success_view")
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessEmeraldSoft),
                border = BorderStroke(1.dp, SuccessEmeraldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(SuccessEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Text(
                        text = "تم تسجيل طلبك بنجاح!",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = Stone900
                    )
                    Surface(
                        shape = CircleShape,
                        color = BrandSecondary
                    ) {
                        Text(
                            text = "رقم المتابعة: ${order.code}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "يمكنك إرسال تفاصيل الطلب مباشرة إلى واتساب المتجر لتسريع التجهيز.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Stone600,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Button(
                onClick = onSendWhatsApp,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_whatsapp_order_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إرسال تفاصيل الطلب عبر واتساب",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Stone200)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ملخص الطلب",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Stone900
                    )
                    Text(text = "المستلم: ${order.customerName} (${order.phone})", fontSize = 13.sp, color = Stone600)
                    Text(text = "العنوان: ${order.address}", fontSize = 13.sp, color = Stone600)
                    HorizontalDivider(color = Stone200)
                    order.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.qty}× ${item.name} (${item.unitLabel})",
                                fontSize = 12.5.sp,
                                color = Stone800,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = StoreConstants.money(item.price * item.qty),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Stone900
                            )
                        }
                    }
                    HorizontalDivider(color = Stone200)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "الإجمالي (${order.payment})",
                            fontWeight = FontWeight.ExtraBold,
                            color = Stone900
                        )
                        Text(
                            text = StoreConstants.money(order.total),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = BrandPrimary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewOrders,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("عرض سجل الطلبات", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onContinueShopping,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("العودة للمتجر", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
