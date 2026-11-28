package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StoreIntegrationSettings
import com.example.domain.Order
import com.example.domain.OrderStatus
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.components.ProductThumb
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
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberSoft
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    isUnlocked: Boolean,
    pinError: String?,
    products: List<Product>,
    orders: List<Order>,
    integrationSettings: StoreIntegrationSettings,
    isSyncing: Boolean,
    syncStatusMessage: String?,
    onBack: () -> Unit,
    onUnlock: (String) -> Unit,
    onClearPinError: () -> Unit,
    onLock: () -> Unit,
    onChangePin: suspend (String, String) -> Boolean,
    onSaveProduct: suspend (Product) -> Unit,
    onDeleteProduct: suspend (String) -> Unit,
    onImportPickedImage: suspend (Uri) -> String?,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSaveIntegrationSettings: (String, String, String) -> Unit,
    onSyncNow: () -> Unit,
    onClearSyncStatus: () -> Unit
) {
    if (!isUnlocked) {
        AdminPinGate(
            pinError = pinError,
            isUsingDefaultPin = integrationSettings.isUsingDefaultPin,
            onBack = onBack,
            onUnlock = onUnlock,
            onClearPinError = onClearPinError
        )
        return
    }

    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) }
    var productFilter by remember { mutableStateOf("") }
    var orderStatusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }

    val filteredProducts = remember(products, productFilter) {
        val q = productFilter.trim()
        if (q.isBlank()) products else products.filter {
            it.name.contains(q, ignoreCase = true) || it.sku.contains(q, ignoreCase = true)
        }
    }

    val filteredOrders = remember(orders, orderStatusFilter) {
        if (orderStatusFilter == null) orders else orders.filter { it.status == orderStatusFilter }
    }

    val activeOrdersRevenue = remember(orders) {
        orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.total }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard")
    ) {
        // Admin Header
        Surface(color = BrandSurfaceWarm, shadowElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Stone800
                            )
                        }
                        Column {
                            Text(
                                text = "لوحة تحكم المتجر",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Stone900
                            )
                            Text(
                                text = if (integrationSettings.isSupabaseConfigured) "متصل بـ Supabase" else "وضع محلي (Room)",
                                fontSize = 11.5.sp,
                                color = if (integrationSettings.isSupabaseConfigured) SuccessEmerald else Stone500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onLock,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("قفل", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }

                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.White,
                    contentColor = BrandPrimary
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("المنتجات (${products.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("الطلبات (${orders.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text("الإعدادات", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (integrationSettings.isUsingDefaultPin) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WarningAmberSoft,
                        border = BorderStroke(1.dp, WarningAmberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = WarningAmber
                            )
                            Text(
                                text = "ما زلت تستخدم الرمز الافتراضي (1234). يُنصح بتغييره من تبويب الإعدادات.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarningAmber
                            )
                        }
                    }
                }
            }

            // Summary KPI strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminKpiCard(
                        title = "الأصناف",
                        value = products.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "طلبات جديدة",
                        value = orders.count { it.status == OrderStatus.NEW }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "المبيعات",
                        value = StoreConstants.money(activeOrdersRevenue),
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }

            when (activeTab) {
                // TAB 0: PRODUCTS
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = productFilter,
                                onValueChange = { productFilter = it },
                                placeholder = { Text("ابحث بالاسم أو SKU...") },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Search, contentDescription = null)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { showCreateDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                modifier = Modifier.testTag("admin_add_product_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إضافة", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(filteredProducts, key = { it.id }) { prod ->
                        val cat = StoreConstants.catBySlug(prod.categorySlug)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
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
                                ProductThumb(
                                    product = prod,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    emojiSize = 26.sp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = prod.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Stone900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${cat.shortName} · SKU: ${prod.sku}",
                                        fontSize = 11.5.sp,
                                        color = Stone500
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = StoreConstants.money(StoreConstants.basePrice(prod)),
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = BrandPrimary
                                        )
                                        Text(
                                            text = "${StoreConstants.productUnits(prod).size} وحدة",
                                            fontSize = 11.5.sp,
                                            color = Stone600
                                        )
                                        if (prod.isOffer) {
                                            Text("عرض", fontSize = 11.sp, color = OfferRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingProduct = prod }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "تعديل",
                                            tint = BrandSecondary
                                        )
                                    }
                                    IconButton(onClick = { pendingDeleteProduct = prod }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "حذف",
                                            tint = OfferRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: ORDERS
                1 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterStatusChip(
                                    label = "الكل (${orders.size})",
                                    selected = orderStatusFilter == null,
                                    onClick = { orderStatusFilter = null }
                                )
                            }
                            items(OrderStatus.entries) { st ->
                                val count = orders.count { it.status == st }
                                FilterStatusChip(
                                    label = "${st.label} ($count)",
                                    selected = orderStatusFilter == st,
                                    onClick = { orderStatusFilter = st }
                                )
                            }
                        }
                    }

                    if (filteredOrders.isEmpty()) {
                        item {
                            Text(
                                text = "لا توجد طلبات مطابقة للتصفية الحالية",
                                color = Stone500,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filteredOrders, key = { it.id }) { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Stone200)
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
                                        Text(
                                            text = "#${order.code} · ${order.customerName}",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = BrandSecondary
                                        )
                                        Text(
                                            text = StoreConstants.money(order.total),
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = BrandPrimary
                                        )
                                    }
                                    Text(
                                        text = "${order.phone} — ${order.address}",
                                        fontSize = 12.sp,
                                        color = Stone600
                                    )
                                    Text(
                                        text = order.items.joinToString(" • ") { "${it.qty}× ${it.name} (${it.unitLabel})" },
                                        fontSize = 12.sp,
                                        color = Stone800
                                    )
                                    HorizontalDivider(color = Stone100)
                                    Text(
                                        text = "تغيير حالة الطلب:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Stone600
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(OrderStatus.entries) { st ->
                                            val active = order.status == st
                                            Surface(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { onUpdateOrderStatus(order.id, st) },
                                                shape = CircleShape,
                                                color = if (active) BrandPrimary else Stone100,
                                                border = BorderStroke(1.dp, if (active) BrandPrimary else Stone200)
                                            ) {
                                                Text(
                                                    text = st.label,
                                                    color = if (active) Color.White else Stone800,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: SETTINGS & SUPABASE SYNC
                2 -> {
                    item {
                        AdminSettingsSection(
                            settings = integrationSettings,
                            isSyncing = isSyncing,
                            syncStatusMessage = syncStatusMessage,
                            onChangePin = onChangePin,
                            onSaveIntegrationSettings = onSaveIntegrationSettings,
                            onSyncNow = onSyncNow,
                            onClearSyncStatus = onClearSyncStatus
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingProduct != null) {
        AdminProductEditorDialog(
            initial = editingProduct,
            onDismiss = {
                showCreateDialog = false
                editingProduct = null
            },
            onImportImage = onImportPickedImage,
            onSave = onSaveProduct
        )
    }

    val toDelete = pendingDeleteProduct
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            title = { Text("حذف المنتج", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف «${toDelete.name}» من الكتالوج؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            onDeleteProduct(toDelete.id)
                            pendingDeleteProduct = null
                        }
                    }
                ) {
                    Text("حذف", color = OfferRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun AdminPinGate(
    pinError: String?,
    isUsingDefaultPin: Boolean,
    onBack: () -> Unit,
    onUnlock: (String) -> Unit,
    onClearPinError: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("admin_pin_gate"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Stone200),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BrandSecondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = BrandSecondary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "بوابة إدارة المتجر",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Stone900
                )
                Text(
                    text = "أدخل رمز المرور (PIN) الخاص بصاحب المتجر للمتابعة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Stone500,
                    textAlign = TextAlign.Center
                )

                if (isUsingDefaultPin) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InfoSkySoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "الرمز الافتراضي الأولي: 1234 (يرجى تغييره بعد الدخول)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InfoSky,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        onClearPinError()
                    },
                    label = { Text("رمز المرور (PIN)") },
                    singleLine = true,
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "إظهار/إخفاء الرمز"
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                if (pinError != null) {
                    Text(
                        text = pinError,
                        color = OfferRed,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("رجوع", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onUnlock(pin) },
                        enabled = pin.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("admin_unlock_button")
                    ) {
                        Text("دخول للإدارة", fontFamily = CairoFontFamily, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Stone200)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(text = title, fontSize = 11.5.sp, color = Stone500, fontWeight = FontWeight.Bold)
            Text(
                text = value,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = Stone900,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FilterStatusChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) BrandSecondary else Color.White,
        border = BorderStroke(1.dp, if (selected) BrandSecondary else Stone200)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Stone800,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AdminSettingsSection(
    settings: StoreIntegrationSettings,
    isSyncing: Boolean,
    syncStatusMessage: String?,
    onChangePin: suspend (String, String) -> Boolean,
    onSaveIntegrationSettings: (String, String, String) -> Unit,
    onSyncNow: () -> Unit,
    onClearSyncStatus: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var supabaseUrl by remember(settings.supabaseUrl) { mutableStateOf(settings.supabaseUrl) }
    var supabaseAnonKey by remember(settings.supabaseAnonKey) { mutableStateOf(settings.supabaseAnonKey) }
    var whatsappNumber by remember(settings.whatsappNumber) { mutableStateOf(settings.whatsappNumber) }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinChangeMsg by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Supabase & WhatsApp Card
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المزامنة مع Supabase وواتساب",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Stone900
                    )
                    Icon(
                        imageVector = if (settings.isSupabaseConfigured) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = if (settings.isSupabaseConfigured) SuccessEmerald else Stone500
                    )
                }

                if (settings.lastSyncIso.isNotBlank()) {
                    Text(
                        text = "آخر مزامنة: ${StoreConstants.formatDateArabic(settings.lastSyncIso)}",
                        fontSize = 12.sp,
                        color = SuccessEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = supabaseUrl,
                    onValueChange = { supabaseUrl = it; onClearSyncStatus() },
                    label = { Text("Supabase Project URL") },
                    placeholder = { Text("https://xxxx.supabase.co") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = supabaseAnonKey,
                    onValueChange = { supabaseAnonKey = it; onClearSyncStatus() },
                    label = { Text("Supabase Anon Key") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it; onClearSyncStatus() },
                    label = { Text("رقم واتساب المتجر (مثل 2010xxxxxxxx)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (syncStatusMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandSurfaceWarm,
                        border = BorderStroke(1.dp, Stone200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = syncStatusMessage,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone800,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveIntegrationSettings(supabaseUrl, supabaseAnonKey, whatsappNumber)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("حفظ الإعدادات", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onSyncNow,
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جاري المزامنة...")
                        } else {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مزامنة الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Change PIN Card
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
                    Icon(Icons.Outlined.Key, contentDescription = null, tint = BrandPrimary)
                    Text(
                        text = "تغيير رمز مرور المالك (PIN)",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Stone900
                    )
                }

                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { currentPin = it; pinChangeMsg = null },
                    label = { Text("الرمز الحالي") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it; pinChangeMsg = null },
                    label = { Text("الرمز الجديد (4 أرقام أو أكثر)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it; pinChangeMsg = null },
                    label = { Text("تأكيد الرمز الجديد") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                pinChangeMsg?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) SuccessEmerald else OfferRed,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        when {
                            newPin.trim().length < 4 -> pinChangeMsg = false to "الرمز الجديد يجب أن يكون 4 أرقام على الأقل"
                            newPin != confirmPin -> pinChangeMsg = false to "الرمز الجديد وتأكيده غير متطابقين"
                            else -> {
                                scope.launch {
                                    val changed = onChangePin(currentPin, newPin)
                                    if (changed) {
                                        currentPin = ""
                                        newPin = ""
                                        confirmPin = ""
                                        pinChangeMsg = true to "تم تحديث رمز المرور بنجاح"
                                    } else {
                                        pinChangeMsg = false to "الرمز الحالي غير صحيح"
                                    }
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تحديث رمز المرور", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
