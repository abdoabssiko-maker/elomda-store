package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.Product
import com.example.domain.ProductUnit
import com.example.domain.StoreConstants
import com.example.ui.components.ProductThumbRaw
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.OfferRed
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900
import kotlinx.coroutines.launch
import java.util.UUID

private data class EditableUnit(
    val label: String,
    val priceText: String,
    val stockText: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminProductEditorDialog(
    initial: Product?,
    onDismiss: () -> Unit,
    onImportImage: suspend (android.net.Uri) -> String?,
    onSave: suspend (Product) -> Unit
) {
    val scope = rememberCoroutineScope()
    val isNew = initial == null

    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var sku by remember {
        mutableStateOf(
            initial?.sku ?: "OM-${(1000..9999).random()}"
        )
    }
    var categorySlug by remember {
        mutableStateOf(initial?.categorySlug ?: StoreConstants.CATEGORIES.first().slug)
    }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "🛍️") }
    var imagePath by remember { mutableStateOf(initial?.image) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var maxQtyText by remember { mutableStateOf(initial?.maxQty?.toString().orEmpty()) }
    var isBestSeller by remember { mutableStateOf(initial?.isBestSeller ?: false) }
    var isOffer by remember { mutableStateOf(initial?.isOffer ?: false) }
    var oldPriceText by remember { mutableStateOf(initial?.oldPrice?.toString().orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val unitRows = remember {
        mutableStateListOf<EditableUnit>().apply {
            val existing = initial?.units.orEmpty()
            if (existing.isEmpty()) {
                add(EditableUnit("قطعة", "", ""))
            } else {
                existing.forEach { u ->
                    add(
                        EditableUnit(
                            label = u.label,
                            priceText = u.price.toString().removeSuffix(".0"),
                            stockText = u.stock?.toString().orEmpty()
                        )
                    )
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportImage(uri)
                if (savedPath != null) {
                    imagePath = savedPath
                } else {
                    errorMsg = "تعذر قراءة الصورة المختارة"
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandSurfaceWarm)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isNew) "إضافة منتج جديد" else "تعديل بيانات المنتج",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Stone900
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "إغلاق",
                            tint = Stone800
                        )
                    }
                }

                HorizontalDivider(color = Stone200)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Image preview & Photo Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductThumbRaw(
                            image = imagePath ?: initial?.remoteImage,
                            emoji = emoji,
                            categorySlug = categorySlug,
                            contentDescription = name,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            emojiSize = 34.sp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اختيار صورة من المعرض", fontWeight = FontWeight.Bold)
                            }
                            if (!imagePath.isNullOrBlank()) {
                                TextButton(
                                    onClick = { imagePath = null },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = "إزالة الصورة واستخدام الإيموجي",
                                        color = OfferRed,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = null },
                        label = { Text("اسم المنتج *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_product_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = sku,
                            onValueChange = { sku = it; errorMsg = null },
                            label = { Text("الكود (SKU) *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = emoji,
                            onValueChange = { if (it.length <= 4) emoji = it },
                            label = { Text("إيموجي") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    // Category chips
                    Text(
                        text = "القسم",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Stone800
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StoreConstants.CATEGORIES.forEach { cat ->
                            val selected = cat.slug == categorySlug
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { categorySlug = cat.slug },
                                shape = CircleShape,
                                color = if (selected) BrandSecondary else Stone100,
                                border = BorderStroke(1.dp, if (selected) BrandSecondary else Stone200)
                            ) {
                                Text(
                                    text = "${cat.emoji} ${cat.shortName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Stone800,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("الوصف (اختياري)") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Units
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "وحدات البيع والأسعار *",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Stone900
                        )
                        TextButton(
                            onClick = {
                                unitRows.add(EditableUnit("كرتونة", "", ""))
                            }
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إضافة وحدة", fontWeight = FontWeight.Bold)
                        }
                    }

                    unitRows.forEachIndexed { idx, row ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandSurfaceWarm,
                            border = BorderStroke(1.dp, Stone200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = row.label,
                                        onValueChange = {
                                            unitRows[idx] = row.copy(label = it)
                                            errorMsg = null
                                        },
                                        label = { Text("الوحدة") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    OutlinedTextField(
                                        value = row.priceText,
                                        onValueChange = {
                                            unitRows[idx] = row.copy(priceText = it)
                                            errorMsg = null
                                        },
                                        label = { Text("السعر") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = row.stockText,
                                        onValueChange = { unitRows[idx] = row.copy(stockText = it) },
                                        label = { Text("مخزون") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    if (unitRows.size > 1) {
                                        IconButton(
                                            onClick = { unitRows.removeAt(idx) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "حذف الوحدة",
                                                tint = OfferRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = maxQtyText,
                        onValueChange = { maxQtyText = it },
                        label = { Text("أقصى كمية للطلب الواحد (اتركه فارغًا لعدم التقييد)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تفعيل شارة الأكثر مبيعاً", fontWeight = FontWeight.Bold, color = Stone800)
                        Switch(
                            checked = isBestSeller,
                            onCheckedChange = { isBestSeller = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandPrimary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إدراج في العروض الخاصة", fontWeight = FontWeight.Bold, color = Stone800)
                        Switch(
                            checked = isOffer,
                            onCheckedChange = { isOffer = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = OfferRed)
                        )
                    }

                    if (isOffer) {
                        OutlinedTextField(
                            value = oldPriceText,
                            onValueChange = { oldPriceText = it },
                            label = { Text("السعر قبل الخصم (لأول وحدة)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            color = OfferRed,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = Stone200)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إلغاء", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val parsedUnits = unitRows.mapNotNull { row ->
                                val lbl = row.label.trim()
                                val price = row.priceText.trim().toDoubleOrNull()
                                val stock = row.stockText.trim().takeIf { it.isNotBlank() }?.toIntOrNull()
                                if (lbl.isNotBlank() && price != null && price >= 0) {
                                    ProductUnit(label = lbl, price = price, stock = stock)
                                } else null
                            }
                            when {
                                name.isBlank() -> errorMsg = "أدخل اسم المنتج"
                                sku.isBlank() -> errorMsg = "أدخل كود المنتج (SKU)"
                                parsedUnits.isEmpty() -> errorMsg = "أضف وحدة واحدة على الأقل بسعر صحيح"
                                else -> {
                                    isSaving = true
                                    val result = Product(
                                        id = initial?.id ?: UUID.randomUUID().toString(),
                                        sku = sku.trim(),
                                        name = name.trim(),
                                        categorySlug = categorySlug,
                                        emoji = emoji.ifBlank { StoreConstants.catBySlug(categorySlug).emoji },
                                        image = imagePath,
                                        remoteImage = initial?.remoteImage,
                                        description = description.trim(),
                                        units = parsedUnits,
                                        maxQty = maxQtyText.trim().toIntOrNull()?.takeIf { it > 0 },
                                        isOffer = isOffer,
                                        oldPrice = if (isOffer) oldPriceText.trim().toDoubleOrNull() else null,
                                        isBestSeller = isBestSeller,
                                        updatedAt = StoreConstants.nowIso()
                                    )
                                    scope.launch {
                                        onSave(result)
                                        isSaving = false
                                        onDismiss()
                                    }
                                }
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("admin_save_product_button")
                    ) {
                        Text(
                            text = if (isSaving) "جاري الحفظ..." else "حفظ المنتج",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
