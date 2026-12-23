package com.codewithmosh.store.controllers;

import com.codewithmosh.store.payments.CheckoutRequest;
import com.codewithmosh.store.entities.Cart;
import com.codewithmosh.store.entities.CartItem;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.payments.CheckoutController;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.services.AuthService;
import com.codewithmosh.store.services.CartService;
import com.codewithmosh.store.payments.CheckoutService;
import com.codewithmosh.store.payments.PaymentGateway;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckoutControllerTest {
    private final CartRepository cartRepository = mock(CartRepository.class);
    private final AuthService authService = mock(AuthService.class);
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final CartService cartService = mock(CartService.class);
    private final PaymentGateway paymentGateway = mock(PaymentGateway.class);

    @Test
    void checkoutCreatesNewOrderItemsAndSetsTheirOrder() {
        var cartId = UUID.randomUUID();
        var cart = new Cart();
        cart.setId(cartId);

        var product = Product.builder()
                .id(17L)
                .price(new BigDecimal("12.50"))
                .build();
        var cartItem = new CartItem();
        cartItem.setId(41L);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cart.getItems().add(cartItem);

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
        when(paymentGateway.createCheckoutSession(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new com.codewithmosh.store.payments.CheckoutSession("https://checkout.example/test"));

        var request = new CheckoutRequest();
        request.setCartId(cartId);
        var checkoutService = new CheckoutService(cartService, authService, cartRepository, orderRepository, paymentGateway);
        var controller = new CheckoutController(checkoutService, orderRepository);
        controller.checkout(request);

        var orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        var order = orderCaptor.getValue();
        assertEquals(1, order.getItems().size());
        var orderItem = order.getItems().iterator().next();
        assertNull(orderItem.getId());
        assertSame(order, orderItem.getOrder());
        assertSame(product, orderItem.getProduct());
    }
}
