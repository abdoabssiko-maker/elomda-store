package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.SavedAddress
import com.example.domain.StoreConstants
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.OfferRed
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldSoft
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(
    ordersCount: Int,
    addresses: List<SavedAddress>,
    isOwnerUnlocked: Boolean,
    onOpenOrders: () -> Unit,
    onOpenAdmin: () -> Unit,
    onDeleteAddress: (Long) -> Unit,
    onSendSupport: suspend (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var supportMsg by remember { mutableStateOf("") }
    var supportContact by remember { mutableStateOf("") }
    var supportSent by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("more_screen")
    ) {
        // Store identity banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(BrandSecondary, Color(0xFF0E3327)))
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_store_logo),
                            contentDescription = "شعار المتجر",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "عبدالسلام العمدة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                        Text(
                            text = "تجارة المواد الغذائية بالجملة والتجزئة",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "توصيل مجاني فوق ${StoreConstants.money(StoreConstants.FREE_DELIVERY_OVER)} · حد أدنى ${StoreConstants.money(StoreConstants.MIN_ORDER)}",
                            fontSize = 11.5.sp,
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Orders & Owner portal navigation cards
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Stone200)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenOrders)
                            .padding(16.dp)
                            .testTag("more_orders_tile"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandPrimary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = BrandPrimary
                                )
                            }
                            Column {
                                Text(
                                    text = "طلباتي السابقة",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Stone900
                                )
                                Text(
                                    text = "تتبع حالة طلباتك وإعادة إرسالها عبر واتساب",
                                    fontSize = 12.sp,
                                    color = Stone500
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (ordersCount > 0) {
                                Surface(shape = CircleShape, color = BrandPrimary) {
                                    Text(
                                        text = ordersCount.toString(),
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = Stone500
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Stone100)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAdmin)
                            .padding(16.dp)
                            .testTag("more_admin_tile"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandSecondary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = BrandSecondary
                                )
                            }
                            Column {
                                Text(
                                    text = "لوحة تحكم المتجر (الإدارة)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Stone900
                                )
                                Text(
                                    text = "إدارة الأسعار، المخزون، الطلبات، ومزامنة Supabase",
                                    fontSize = 12.sp,
                                    color = Stone500
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isOwnerUnlocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = if (isOwnerUnlocked) SuccessEmerald else Stone500,
                                modifier = Modifier.size(18.dp)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = Stone500
                            )
                        }
                    }
                }
            }
        }

        // Saved addresses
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = BrandPrimary
                        )
                        Text(
                            text = "العناوين المحفوظة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Stone900
                        )
                    }

                    if (addresses.isEmpty()) {
                        Text(
                            text = "لم تحفظ أي عناوين بعد. يمكنك حفظ عنوانك أثناء إتمام الطلب.",
                            fontSize = 12.5.sp,
                            color = Stone500
                        )
                    } else {
                        addresses.forEach { saved ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandSurfaceWarm,
                                border = BorderStroke(1.dp, Stone200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${saved.name} · ${saved.phone}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Stone900
                                        )
                                        Text(
                                            text = saved.address,
                                            fontSize = 12.sp,
                                            color = Stone600
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteAddress(saved.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "حذف العنوان",
                                            tint = OfferRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Support contact form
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SupportAgent,
                            contentDescription = null,
                            tint = BrandSecondary
                        )
                        Text(
                            text = "تواصل مع الدعم والاستفسارات",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Stone900
                        )
                    }

                    OutlinedTextField(
                        value = supportContact,
                        onValueChange = { supportContact = it; supportSent = false },
                        label = { Text("رقم الموبايل للتواصل") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = supportMsg,
                        onValueChange = { supportMsg = it; supportSent = false },
                        label = { Text("اكتب رسالتك أو طلب تسعير جملة...") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (supportSent) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessEmeraldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "تم إرسال رسالتك وحفظها بنجاح، سيتواصل معك فريق المتجر قريبًا.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessEmerald
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (supportMsg.isNotBlank()) {
                                scope.launch {
                                    onSendSupport(supportMsg, supportContact)
                                    supportMsg = ""
                                    supportSent = true
                                }
                            }
                        },
                        enabled = supportMsg.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_support_button")
                    ) {
                        Text(
                            text = "إرسال الرسالة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // About card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurfaceWarm),
                border = BorderStroke(1.dp, Stone200)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = BrandPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "عن متجر عبدالسلام العمدة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Stone900
                        )
                        Text(
                            text = "نوفر أكثر من 140 صنفًا من السلع الغذائية الأساسية والمنظفات والألبان والمشروبات بأسعار الجملة المباشرة للتجار والبيوت، مع دفع مرن عند الاستلام وتوصيل مجاني للطلبات فوق 3,000 ج.م.",
                            fontSize = 12.5.sp,
                            color = Stone600,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}
