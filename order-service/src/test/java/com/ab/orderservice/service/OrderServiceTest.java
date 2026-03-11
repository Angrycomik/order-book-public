package com.ab.orderservice.service;

import com.ab.orderservice.kafka.OrderPlacementProducer;
import com.ab.orderservice.model.Order;
import com.ab.orderservice.model.OrderBookUser;
import com.ab.orderservice.model.dto.request.OrderRequestDto;
import com.ab.orderservice.model.dto.response.ActiveOrderDto;
import com.ab.orderservice.repository.OrderRepository;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.event.OrderEvent;
import com.ab.shared.model.dto.response.OrderBookView;
import com.ab.shared.model.enums.OrderStatus;
import com.ab.shared.model.enums.OrderType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderBookBroadcastService broadcastService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserService userService;
    @Mock
    private OrderPlacementProducer orderPlacementProducer;
    @InjectMocks
    private OrderService orderService;

    Order createBaseOrder(Long orderId, OrderBookUser user) {
        return  Order.builder()
                .id(orderId)
                .user(user)
                .instrument("AAA")
                .price(100.0)
                .quantity(10)
                .orderType(OrderType.BUY)
                .orderStatus(OrderStatus.PENDING)
                .build();
    }

    @Test
    void givenOrderRequest_whenCreateOrder_ShouldSaveAndSendToKafka() {
        OrderRequestDto request = new OrderRequestDto("AAA", 100.0, 10, OrderType.BUY);
        OrderBookUser user = new OrderBookUser();
        user.setId(1L);
        when(userService.findByUsername("user")).thenReturn(user);

        orderService.createOrder(request, "user");

        verify(orderRepository).save(any(Order.class));
        verify(orderPlacementProducer).send(any(OrderEvent.class));
    }

    @Test
    void givenExistingOrder_whenCancelOrderByOwner_ShouldCancelOrder() {
        Long orderId = 1L;
        String username = "testUser";

        OrderBookUser user = new OrderBookUser();
        user.setId(1L);
        user.setUsername(username);

        Order order = createBaseOrder(orderId, user);

        when(userService.findByUsername(username)).thenReturn(user);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderService.cancelOrder(orderId, username);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CANCELED);
        verify(orderRepository).save(order);
        verify(orderPlacementProducer).send(any());
    }

    @Test
    void givenExistingOrder_whenCancelOrderByStranger_ShouldThrowException() {
        OrderBookUser owner = new OrderBookUser();
        owner.setId(1L);
        OrderBookUser stranger = new OrderBookUser();
        stranger.setId(2L);

        Order order = createBaseOrder(1L, owner);

        when(userService.findByUsername("stranger")).thenReturn(stranger);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () ->
                orderService.cancelOrder(1L, "stranger")
        );
    }

    @Test
    void givenExistingOrder_whenUpdateOrder_ShouldUpdateStatusAndQuantity() {
        // Given
        Long orderId = 1L;
        Order order = createBaseOrder(orderId, new OrderBookUser());

        OrderRecord orderRecord = new OrderRecord(orderId, 1L, "AAA", 100.0, 5, OrderType.BUY);
        OrderEvent event = new OrderEvent("Update", OrderStatus.PARTIALLY_FILLED, orderRecord);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderService.updateOrder(event);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PARTIALLY_FILLED);
        assertThat(order.getQuantity()).isEqualTo(5);
        verify(orderRepository).save(order);
    }

    @Test
    void givenExistingOrderInCache_whenGetOrderBookView_ShouldReturnFromCache() {
        String instrument = "AAA";
        OrderBookView expectedView = new OrderBookView();
        expectedView.setInstrument(instrument);

        when(broadcastService.getCache(instrument)).thenReturn(expectedView);

        OrderBookView result = orderService.getOrderBookView(instrument);

        assertThat(result).isNotNull();
        assertThat(result.getInstrument()).isEqualTo(instrument);
        verify(broadcastService).getCache(instrument);
    }

    @Test
    void givenExistingOrders_whenGetUserActiveOrders_ShouldReturnOnlyOrdersOwnedByUser() {
        OrderBookUser owner = new OrderBookUser();
        owner.setId(1L);
        owner.setUsername("owner");

        OrderBookUser stranger = new OrderBookUser();
        stranger.setId(2L);
        stranger.setUsername("stranger");

        Order ownerOrder = createBaseOrder(10L, owner);

        when(userService.findByUsername(owner.getUsername())).thenReturn(owner);

        when(orderRepository.findByUserIdAndOrderStatusInOrderByIdDesc(
                eq(owner.getId()),
                eq(Set.of(OrderStatus.PENDING, OrderStatus.PARTIALLY_FILLED)),
                eq(PageRequest.of(0, 10))
        )).thenReturn(new PageImpl<>(List.of(ownerOrder)));

        Page<ActiveOrderDto> result = orderService.getUserActiveOrders(0, owner.getUsername());

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst())
                .returns(ownerOrder.getId(), ActiveOrderDto::orderId);

        verify(orderRepository).findByUserIdAndOrderStatusInOrderByIdDesc(
                eq(owner.getId()),
                eq(Set.of(OrderStatus.PENDING, OrderStatus.PARTIALLY_FILLED)),
                any()
        );
        verify(orderRepository, never()).findByUserIdAndOrderStatusInOrderByIdDesc(eq(stranger.getId()), anySet(), any());
    }
}