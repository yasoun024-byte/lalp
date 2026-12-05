package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CartItem
import com.example.data.OrderRecord
import com.example.data.OrderSubmissionState
import com.example.data.PaymentMethod
import com.example.ui.DzittonUiState
import com.example.ui.LocalDzStrings
import com.example.ui.components.ClearCartConfirmDialog
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.OrderHistorySection
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.formatPrice
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun CartScreen(
    uiState: DzittonUiState,
    onLoadCommunes: () -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onReorder: (OrderRecord) -> Unit,
    onClearOrderHistory: () -> Unit,
    onSubmitOrder: (
        fullName: String,
        phone: String,
        wilayaCode: String,
        city: String,
        address: String,
        note: String,
        paymentMethod: PaymentMethod,
    ) -> Unit,
    onResetOrderState: () -> Unit,
    onGoToShop: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current

    LaunchedEffect(Unit) {
        onLoadCommunes()
    }

    val orderState = uiState.orderState
    if (orderState is OrderSubmissionState.Success) {
        OrderSuccessView(
            state = orderState,
            onCopyOrder = { num -> onNotify(s.copiedOrderNumberToast(num)) },
            onContinueShopping = {
                onResetOrderState()
                onGoToShop()
            },
            modifier = modifier,
        )
        return
    }

    if (uiState.cartItems.isEmpty()) {
        val emptyBtnInteraction = remember { MutableInteractionSource() }
        val hasHistory = uiState.orderHistory.isNotEmpty()
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = if (hasHistory) Alignment.TopCenter else Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                StaggeredReveal(index = 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.widthIn(max = 420.dp),
                    ) {
                        LiquidGlassIconSurface(
                            size = 86.dp,
                            selected = true,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = s.emptyCartTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.emptyCartSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onGoToShop,
                            interactionSource = emptyBtnInteraction,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = OliveDeep,
                            ),
                            modifier = Modifier
                                .pressScale(emptyBtnInteraction, pressedScale = 0.95f)
                                .testTag("empty_cart_shop_button"),
                        ) {
                            Text(s.browseShop, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (hasHistory) {
                    StaggeredReveal(index = 1) {
                        OrderHistorySection(
                            orders = uiState.orderHistory,
                            onReorder = { record ->
                                onReorder(record)
                                onNotify(s.reorderedToast)
                            },
                            onCopyOrderNumber = { num -> onNotify(s.copiedOrderNumberToast(num)) },
                            onClearHistory = onClearOrderHistory,
                        )
                    }
                }
            }
        }
        return
    }

    var fullName by remember(uiState.savedCustomerInfo.fullName) {
        mutableStateOf(uiState.savedCustomerInfo.fullName)
    }
    var phone by remember(uiState.savedCustomerInfo.phone) {
        mutableStateOf(uiState.savedCustomerInfo.phone)
    }
    var selectedWilayaCode by remember(uiState.savedCustomerInfo.wilayaCode) {
        mutableStateOf(uiState.savedCustomerInfo.wilayaCode)
    }
    var selectedCity by remember(uiState.savedCustomerInfo.city) {
        mutableStateOf(uiState.savedCustomerInfo.city)
    }
    var customCity by remember { mutableStateOf("") }
    var useCustomCity by remember { mutableStateOf(false) }
    var address by remember(uiState.savedCustomerInfo.address) {
        mutableStateOf(uiState.savedCustomerInfo.address)
    }
    var note by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.COD) }

    var showWilayaPicker by remember { mutableStateOf(false) }
    var showCommunePicker by remember { mutableStateOf(false) }
    var showClearCartDialog by remember { mutableStateOf(false) }

    val selectedWilaya = uiState.siteContent.wilayas.find { it.code == selectedWilayaCode }
    val availableCommunes = uiState.communesByWilaya[selectedWilayaCode].orEmpty()
    val effectiveCity = if (useCustomCity || availableCommunes.isEmpty()) {
        if (useCustomCity) customCity else selectedCity
    } else {
        selectedCity
    }

    val subtotal = uiState.cartSubtotalDzd
    val freeThreshold = uiState.siteContent.shipping.freeThresholdDzd
    val shippingCost = uiState.shippingCostFor(selectedWilayaCode)
    val total = subtotal + (shippingCost ?: 0)
    val submitInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Free shipping progress card
            if (freeThreshold > 0) {
                item {
                    val remaining = (freeThreshold - subtotal).coerceAtLeast(0)
                    val targetProgress = (subtotal.toFloat() / freeThreshold.toFloat()).coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessLow,
                        ),
                        label = "shipping_progress",
                    )
                    val barColor by animateColorAsState(
                        targetValue = if (remaining == 0) SuccessGreen else GoldAccent,
                        animationSpec = tween(300),
                        label = "shipping_bar_color",
                    )

                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (remaining == 0) Icons.Filled.CheckCircle else Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = if (remaining == 0) SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                AnimatedContent(
                                    targetState = remaining == 0,
                                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                                    label = "shipping_message",
                                ) { unlocked ->
                                    Text(
                                        text = if (unlocked) {
                                            s.freeShippingUnlocked
                                        } else {
                                            s.freeShippingRemainingFormat(formatPrice(remaining))
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = barColor,
                            )
                        }
                    }
                }
            }

            // Cart items section header + clear cart button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = s.cartItemsSectionFormat(uiState.cartTotalCount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { showClearCartDialog = true },
                        modifier = Modifier.testTag("clear_cart_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.clearCartButton,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Cart items
            items(uiState.cartItems, key = { it.product.id }) { item ->
                CartItemRow(
                    item = item,
                    onDecrease = { onUpdateQuantity(item.product.id, -1) },
                    onIncrease = { onUpdateQuantity(item.product.id, 1) },
                    onRemove = { onRemoveItem(item.product.id) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(220),
                        fadeOutSpec = tween(160),
                        placementSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ),
                )
            }

            // Delivery Form Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = s.deliveryInfoTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(s.fullNameLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input"),
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text(s.phoneLabel) },
                            placeholder = { Text("0555 00 00 00") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input"),
                        )

                        // Wilaya Selector
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { showWilayaPicker = true }
                                .testTag("checkout_wilaya_selector"),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 15.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = s.wilayaLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = if (selectedWilaya != null) {
                                            "${selectedWilaya.code} - ${selectedWilaya.name}"
                                        } else {
                                            s.chooseWilayaPlaceholder
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = s.cdChooseWilaya)
                            }
                        }

                        // Commune Selector or Manual Input
                        if (selectedWilaya != null && availableCommunes.isNotEmpty() && !useCustomCity) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { showCommunePicker = true }
                                    .testTag("checkout_commune_selector"),
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 15.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = s.communeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = selectedCity.ifBlank { s.chooseCommunePlaceholder },
                                            style = MaterialTheme.typography.bodyLarge,
                                        )
                                    }
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = s.cdChooseCommune)
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = if (useCustomCity) customCity else selectedCity,
                                onValueChange = {
                                    if (useCustomCity) customCity = it else selectedCity = it
                                },
                                label = { Text(s.communeLabel) },
                                singleLine = true,
                                trailingIcon = if (useCustomCity && availableCommunes.isNotEmpty()) {
                                    {
                                        TextButton(onClick = { useCustomCity = false }) {
                                            Text(s.fromList)
                                        }
                                    }
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_city_input"),
                            )
                        }

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text(s.addressLabel) },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input"),
                        )

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text(s.noteLabel) },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_note_input"),
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Text(
                            text = s.paymentMethodTitle,
                            style = MaterialTheme.typography.titleMedium,
                        )

                        PaymentMethod.entries.forEach { method ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { paymentMethod = method }
                                    .padding(vertical = 4.dp)
                                    .testTag("payment_method_${method.apiValue}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = paymentMethod == method,
                                    onClick = { paymentMethod = method },
                                )
                                Text(
                                    text = s.paymentMethodLabel(method),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = paymentMethod == PaymentMethod.CCP,
                            enter = expandVertically(spring(dampingRatio = 0.8f)) + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${uiState.siteContent.shipping.ccpDetails}\n${s.ccpSendReceiptNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Order Summary & Submit Button
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(s.subtotalLabel, style = MaterialTheme.typography.bodyLarge)
                            AnimatedContent(
                                targetState = subtotal,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                                label = "cart_subtotal",
                            ) { sub ->
                                Text(formatPrice(sub), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(s.shippingLabel, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = when (shippingCost) {
                                    null -> s.shippingCalculatedAfterWilaya
                                    0 -> s.freeLabel
                                    else -> formatPrice(shippingCost)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (shippingCost == 0) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = s.totalLabel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            AnimatedContent(
                                targetState = total,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                                label = "cart_total",
                            ) { tot ->
                                Text(
                                    text = formatPrice(tot),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = orderState is OrderSubmissionState.Error,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            if (orderState is OrderSubmissionState.Error) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                ) {
                                    Text(
                                        text = orderState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                onSubmitOrder(
                                    fullName,
                                    phone,
                                    selectedWilayaCode,
                                    effectiveCity,
                                    address,
                                    note,
                                    paymentMethod,
                                )
                            },
                            interactionSource = submitInteraction,
                            enabled = orderState !is OrderSubmissionState.Submitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressScale(submitInteraction, pressedScale = 0.96f)
                                .testTag("checkout_submit_button"),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = OliveDeep,
                            ),
                        ) {
                            if (orderState is OrderSubmissionState.Submitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = OliveDeep,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.submittingOrder)
                            } else {
                                Text(s.confirmOrderNow, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (uiState.orderHistory.isNotEmpty()) {
                item {
                    OrderHistorySection(
                        orders = uiState.orderHistory,
                        onReorder = { record ->
                            onReorder(record)
                            onNotify(s.reorderedToast)
                        },
                        onCopyOrderNumber = { num -> onNotify(s.copiedOrderNumberToast(num)) },
                        onClearHistory = onClearOrderHistory,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }

    if (showClearCartDialog) {
        ClearCartConfirmDialog(
            onConfirm = {
                showClearCartDialog = false
                onClearCart()
                onNotify(s.cartClearedToast)
            },
            onDismiss = { showClearCartDialog = false },
        )
    }

    if (showWilayaPicker) {
        SearchablePickerDialog(
            title = s.pickWilayaTitle,
            items = uiState.siteContent.wilayas.map { "${it.code} - ${it.name}" to it },
            onSelect = { (_, wilaya) ->
                selectedWilayaCode = wilaya.code
                selectedCity = ""
                useCustomCity = false
                showWilayaPicker = false
            },
            onDismiss = { showWilayaPicker = false },
        )
    }

    if (showCommunePicker) {
        val communeItems = availableCommunes.map { it to it } + (s.otherCommune to "__OTHER__")
        SearchablePickerDialog(
            title = s.pickCommuneTitle,
            items = communeItems,
            onSelect = { (_, value) ->
                if (value == "__OTHER__") {
                    useCustomCity = true
                    selectedCity = ""
                } else {
                    useCustomCity = false
                    selectedCity = value
                }
                showCommunePicker = false
            },
            onDismiss = { showCommunePicker = false },
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = item.product.imageUrl,
                contentDescription = item.product.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.product.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = s.unitPriceFormat(formatPrice(item.product.priceDzd)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidGlassIconButton(
                            onClick = onDecrease,
                            icon = Icons.Filled.Remove,
                            contentDescription = s.cdDecrease,
                            orbSize = 34.dp,
                            iconSize = 18.dp,
                            testTagName = "cart_dec_${item.product.id}",
                        )
                        AnimatedContent(
                            targetState = item.quantity,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                            label = "cart_row_qty",
                        ) { qty ->
                            Text(
                                text = qty.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        LiquidGlassIconButton(
                            onClick = onIncrease,
                            icon = Icons.Filled.Add,
                            contentDescription = s.cdIncrease,
                            orbSize = 34.dp,
                            iconSize = 18.dp,
                            testTagName = "cart_inc_${item.product.id}",
                        )
                    }

                    AnimatedContent(
                        targetState = item.product.priceDzd * item.quantity,
                        transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                        label = "cart_row_price",
                    ) { linePrice ->
                        Text(
                            text = formatPrice(linePrice),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            LiquidGlassIconButton(
                onClick = onRemove,
                icon = Icons.Filled.DeleteOutline,
                contentDescription = s.cdRemoveFromCart,
                orbSize = 36.dp,
                iconSize = 18.dp,
                accentColor = MaterialTheme.colorScheme.error,
                iconTint = MaterialTheme.colorScheme.error,
                testTagName = "cart_remove_${item.product.id}",
            )
        }
    }
}

@Composable
private fun OrderSuccessView(
    state: OrderSubmissionState.Success,
    onCopyOrder: (String) -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val clipboard = LocalClipboardManager.current
    val continueInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        StaggeredReveal(index = 0) {
            Card(
                modifier = Modifier.widthIn(max = 460.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LiquidGlassIconSurface(
                        size = 76.dp,
                        accentColor = SuccessGreen,
                        selected = true,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                    Text(
                        text = s.orderSuccessTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = s.orderNumberFormat(state.orderNumber),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(state.orderNumber))
                            onCopyOrder(state.orderNumber)
                        },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("copy_order_number_button"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.copyOrderNumber)
                    }
                    Text(
                        text = s.orderTotalFormat(formatPrice(state.totalDzd)),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (state.paymentMethod == "ccp") {
                            s.orderSuccessCcpDesc(state.ccpInfo)
                        } else {
                            s.orderSuccessCodDesc
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onContinueShopping,
                        interactionSource = continueInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(continueInteraction, pressedScale = 0.96f)
                            .testTag("order_success_continue_button"),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = OliveDeep,
                        ),
                    ) {
                        Text(s.continueShopping, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> SearchablePickerDialog(
    title: String,
    items: List<Pair<String, T>>,
    onSelect: (Pair<String, T>) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalDzStrings.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, items) {
        if (query.isBlank()) items else items.filter { it.first.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(s.searchDialogPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                ) {
                    items(filtered) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(pair) }
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                        ) {
                            Text(
                                text = pair.first,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.closeDialog)
            }
        },
    )
}

