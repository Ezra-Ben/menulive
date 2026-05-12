package com.example.menulive.viewmodel.vendor.orders

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.*
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import com.example.menulive.data.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class VendorOrderUiState(
    val incomingOrders: List<Order> = emptyList(),
    val activeOrders: List<Order> = emptyList(),
    val completedOrders: List<Order> = emptyList(),
    val itemsByOrderId: Map<String, List<OrderItem>> = emptyMap(),
    val totalByOrderId: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false
)

data class VendorOrderDetailUiState(
    val order: Order? = null,
    val items: List<OrderItem> = emptyList(),
    val customer: User? = null,
    val total: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class VendorOrderViewModel(
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository,
    private val userRepository: UserRepository,
    private val vendorUserId: String
) : ViewModel() {

    private var syncedRestaurantId: String? = null

    var selectedTab by mutableIntStateOf(0)
        private set

    var deliveryName by mutableStateOf("")
        private set

    var deliveryPhone by mutableStateOf("")
        private set

    fun onTabSelected(index: Int) { selectedTab = index }
    fun onDeliveryNameChange(value: String) { deliveryName = value }
    fun onDeliveryPhoneChange(value: String) { deliveryPhone = value }

    private val _uiState = MutableStateFlow(VendorOrderUiState(isLoading = true))
    val uiState: StateFlow<VendorOrderUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    private fun loadOrders() {
        restaurantRepository.getRestaurantByOwnerUserId(vendorUserId)
            .flatMapLatest { restaurant ->
                if (restaurant == null) {
                    flowOf(VendorOrderUiState(isLoading = false))
                } else {
                    val restaurantId = restaurant.restaurantId
                    if (syncedRestaurantId != restaurantId) {
                        syncedRestaurantId = restaurantId
                        viewModelScope.launch {
                            orderRepository.syncOrdersByVendor(restaurantId).collect()
                        }
                    }
                    orderRepository.getOrdersByVendor(restaurantId)
                        .flatMapLatest { orders ->
                            if (orders.isEmpty()) flowOf(VendorOrderUiState(isLoading = false))
                            else {
                                val itemFlows = orders.map { order ->
                                    orderRepository.getOrderItems(order.orderId)
                                        .map { items -> order.orderId to items }
                                }

                                combine(itemFlows) { pairs ->
                                    val itemsByOrderId = pairs.toMap()
                                    VendorOrderUiState(
                                        incomingOrders = orders.filter {
                                            it.orderStatus == OrderStatus.PENDING
                                        },
                                        activeOrders = orders.filter {
                                            it.orderStatus != OrderStatus.PENDING &&
                                                    it.orderStatus != OrderStatus.REJECTED &&
                                                    it.orderStatus != OrderStatus.COMPLETED
                                        },
                                        completedOrders = orders.filter {
                                            it.orderStatus == OrderStatus.COMPLETED ||
                                                    it.orderStatus == OrderStatus.REJECTED
                                        },
                                        itemsByOrderId = itemsByOrderId,
                                        totalByOrderId = itemsByOrderId.mapValues { (_, items) ->
                                            items.sumOf { it.subtotal }
                                        },
                                        isLoading = false
                                    )
                                }
                            }
                        }
                }
            }
            .onEach { _uiState.value = it }
            .launchIn(viewModelScope)
    }

    private val _selectedOrderId = MutableStateFlow<String?>(null)

    val detailUiState: StateFlow<VendorOrderDetailUiState> = _selectedOrderId
        .flatMapLatest { orderId ->
            if (orderId == null) flowOf(VendorOrderDetailUiState())
            else combine(
                orderRepository.getOrderById(orderId),
                orderRepository.getOrderItems(orderId)
            ) { order, items ->
                VendorOrderDetailUiState(
                    order = order,
                    items = items,
                    total = items.sumOf { it.subtotal }
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VendorOrderDetailUiState()
        )

    fun selectOrder(orderId: String) {
        _selectedOrderId.value = orderId
    }

    fun acceptOrder(orderId: String) {
        viewModelScope.launch {
            val history = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.updateOrderStatus(orderId, OrderStatus.CONFIRMED, history)
        }
    }

    fun rejectOrder(orderId: String) {
        viewModelScope.launch {
            val history = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.rejectOrder(orderId, history)
        }
    }

    fun moveToNextStatus(orderId: String) {
        val currentOrder = detailUiState.value.order ?: return
        val next = when (currentOrder.orderStatus) {
            OrderStatus.CONFIRMED -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> OrderStatus.READY
            else -> null
        }
        if (next != null) {
            viewModelScope.launch {
                orderRepository.updateOrderStatus(orderId, next, currentOrder.statusHistory)
            }
        }
    }

    fun dispatchOrder(orderId: String, name: String, phone: String) {
        viewModelScope.launch {
            val history = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.updateDeliveryPerson(
                orderId = orderId,
                deliveryPersonId = UUID.randomUUID().toString(),
                deliveryPersonName = name,
                deliveryPersonPhone = phone
            )
            orderRepository.updateOrderStatus(orderId, OrderStatus.DISPATCHED, history)
        }
    }

    fun nextStatusLabel(current: OrderStatus): String? = when (current) {
        OrderStatus.CONFIRMED -> "Start Preparing"
        OrderStatus.PREPARING -> "Mark as Ready"
        else -> null
    }

    fun showDispatchForm(status: OrderStatus) = status == OrderStatus.READY
}
