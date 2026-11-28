package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesStore
import com.example.data.local.StoreIntegrationSettings
import com.example.data.repository.StoreRepository
import com.example.data.repository.SyncResult
import com.example.domain.CartItem
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.OrderStatus
import com.example.domain.Product
import com.example.domain.SavedAddress
import com.example.domain.StoreConstants
import com.example.domain.SupportMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefs = PreferencesStore(application)
    private val repository = StoreRepository(application, db, prefs)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isOwnerUnlocked = MutableStateFlow(false)
    val isOwnerUnlocked: StateFlow<Boolean> = _isOwnerUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _syncStatusMessage = MutableStateFlow<String?>(null)
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val products: StateFlow<List<Product>> = repository.productsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offers: StateFlow<List<Product>> = products
        .map { list -> list.filter { it.isOffer } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestSellers: StateFlow<List<Product>> = products
        .map { list -> list.filter { it.isBestSeller }.take(10) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryCounts: StateFlow<Map<String, Int>> = products
        .map { list -> list.groupingBy { it.categorySlug }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val cartItems: StateFlow<List<CartItem>> = repository.cartFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartCount: StateFlow<Int> = cartItems
        .map { list -> list.sumOf { it.qty } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartSubtotal: StateFlow<Double> = cartItems
        .map { list -> list.sumOf { it.price * it.qty } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val favorites: StateFlow<Set<String>> = repository.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteProducts: StateFlow<List<Product>> = combine(products, favorites) { prods, favs ->
        prods.filter { favs.contains(it.sku) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<Order>> = repository.ordersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addresses: StateFlow<List<SavedAddress>> = repository.addressesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportMessages: StateFlow<List<SupportMessage>> = repository.supportMessagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val integrationSettings: StateFlow<StoreIntegrationSettings> = repository.integrationSettingsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            StoreIntegrationSettings(
                supabaseUrl = "",
                supabaseAnonKey = "",
                whatsappNumber = "",
                lastSyncIso = "",
                isUsingDefaultPin = true
            )
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isLoading.value = false
        }
    }

    fun observeProduct(sku: String) = repository.observeProductBySku(sku)

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun addToCart(product: Product, unitLabel: String, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product, unitLabel, qty)
        }
    }

    fun updateCartQty(key: String, newQty: Int, cap: Int?) {
        viewModelScope.launch {
            repository.updateCartQty(key, newQty, cap)
        }
    }

    fun removeCartItem(key: String) {
        viewModelScope.launch {
            repository.removeCartItem(key)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun toggleFavorite(sku: String) {
        viewModelScope.launch {
            repository.toggleFavorite(sku)
        }
    }

    suspend fun submitOrder(
        customerName: String,
        phone: String,
        address: String,
        notes: String,
        rememberAddress: Boolean,
        orderItems: List<OrderItem>,
        subtotal: Double,
        delivery: Double,
        total: Double
    ): Order = repository.placeOrder(
        customerName = customerName,
        phone = phone,
        address = address,
        notes = notes,
        rememberAddress = rememberAddress,
        orderItems = orderItems,
        subtotal = subtotal,
        delivery = delivery,
        total = total
    )

    fun deleteAddress(id: Long) {
        viewModelScope.launch {
            repository.deleteAddress(id)
        }
    }

    suspend fun sendSupport(message: String, contact: String) {
        repository.sendSupportMessage(message, contact)
    }

    fun unlockOwner(pin: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.verifyOwnerPin(pin)
            if (ok) {
                _pinError.value = null
                _isOwnerUnlocked.value = true
                onSuccess()
            } else {
                _pinError.value = "رمز المرور غير صحيح"
            }
        }
    }

    fun clearPinError() {
        _pinError.value = null
    }

    fun lockOwner() {
        _isOwnerUnlocked.value = false
    }

    suspend fun changeOwnerPin(currentPin: String, newPin: String): Boolean {
        val valid = repository.verifyOwnerPin(currentPin)
        if (!valid) return false
        repository.changeOwnerPin(newPin)
        return true
    }

    suspend fun saveProduct(product: Product) {
        repository.saveProduct(product)
    }

    suspend fun deleteProduct(id: String) {
        repository.deleteProduct(id)
    }

    suspend fun importPickedImage(uri: Uri): String? =
        repository.copyPickedImageToInternalStorage(uri)

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun saveIntegrationSettings(
        supabaseUrl: String,
        supabaseAnonKey: String,
        whatsappNumber: String
    ) {
        viewModelScope.launch {
            repository.saveIntegrationSettings(supabaseUrl, supabaseAnonKey, whatsappNumber)
            _syncStatusMessage.value = "تم حفظ إعدادات المتجر بنجاح"
        }
    }

    fun syncWithSupabaseNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncStatusMessage.value = null
            val result = repository.syncWithSupabase()
            _syncStatusMessage.value = when (result) {
                is SyncResult.Success -> result.message
                is SyncResult.Error -> result.message
            }
            _isSyncing.value = false
        }
    }

    fun clearSyncStatusMessage() {
        _syncStatusMessage.value = null
    }
}
