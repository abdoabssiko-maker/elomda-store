package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Order
import com.example.domain.OrderStatus
import com.example.domain.StoreConstants
import com.example.ui.components.sendOrderViaWhatsApp
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.InfoSky
import com.example.ui.theme.InfoSkySoft
import com.example.ui.theme.OfferRed
import com.example.ui.theme.OfferRedSoft
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft
import com.example.ui.theme.WhatsAppGreen

@Composable
fun OrdersScreen(
    orders: List<Order>,
    storeWhatsappNumber: String,
    onBack: () -> Unit,
    onNavigateCategories: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("orders_screen")
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = "طلباتي السابقة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Stone900
                    )
                    Text(
                        text = "${orders.size} طلبات مسجلة",
                        style = MaterialTheme.typography.bodySmall,
                        color = Stone500
                    )
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandSurfaceWarm),
                    border = BorderStroke(1.dp, Stone200)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = "لا توجد طلبات مسجلة بعد",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Stone900
                        )
                        Button(
                            onClick = onNavigateCategories,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("ابدأ التسوق")
                        }
                    }
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val (badgeBg, badgeFg) = when (order.status) {
                    OrderStatus.NEW -> InfoSkySoft to InfoSky
                    OrderStatus.CONFIRMED -> WarningAmberSoft to WarningAmber
                    OrderStatus.DELIVERED -> SuccessEmeraldSoft to SuccessEmerald
                    OrderStatus.CANCELLED -> OfferRedSoft to OfferRed
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_card_${order.code}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Stone200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "طلب #${order.code}",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = BrandSecondary
                                )
                                Text(
                                    text = StoreConstants.formatDateArabic(order.placedAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Stone500
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = badgeBg
                            ) {
                                Text(
                                    text = order.status.label,
                                    color = badgeFg,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandSurfaceWarm,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${order.customerName} · ${order.phone}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Stone800
                                )
                                Text(
                                    text = order.address,
                                    fontSize = 12.sp,
                                    color = Stone600
                                )
                            }
                        }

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

                        HorizontalDivider(color = Stone200.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "الإجمالي (${order.count} وحدة)",
                                    fontSize = 11.5.sp,
                                    color = Stone500
                                )
                                Text(
                                    text = StoreConstants.money(order.total),
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp,
                                    color = BrandPrimary
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    sendOrderViaWhatsApp(context, order, storeWhatsappNumber)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = null,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "إرسال واتساب",
                                    color = WhatsAppGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
