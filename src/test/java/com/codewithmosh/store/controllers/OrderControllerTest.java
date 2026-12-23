package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.OrderDto;
import com.codewithmosh.store.dtos.OrderItemDto;
import com.codewithmosh.store.dtos.OrderProductDto;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.OrderMapper;
import com.codewithmosh.store.services.AuthService;
import com.codewithmosh.store.services.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderControllerTest {
    private final AuthService authService = mock(AuthService.class);
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final OrderMapper orderMapper = mock(OrderMapper.class);

    @Test
    void getAllOrdersReturnsNonRecursiveOrderDtos() throws Exception {
        var user = new User();
        var order = new Order();
        var product = new OrderProductDto();
        product.setId(17L);
        product.setName("Coffee");

        var item = new OrderItemDto();
        item.setQuantity(2);
        item.setProduct(product);

        var orderDto = new OrderDto();
        orderDto.setId("5");
        orderDto.setItems(List.of(item));

        when(authService.getCurrentUser()).thenReturn(user);
        when(orderRepository.getOrdersByCustomer(user)).thenReturn(List.of(order));
        when(orderMapper.toDto(order)).thenReturn(orderDto);

        var orderService = new OrderService(orderMapper, authService, orderRepository);
        var response = new OrderController(orderService).getAllOrders();
        var json = new ObjectMapper().writeValueAsString(response);

        assertTrue(json.contains("\"name\":\"Coffee\""));
        assertFalse(json.contains("\"order\""));
        assertFalse(json.contains("\"customer\""));
        assertFalse(json.contains("\"password\""));
    }
}
