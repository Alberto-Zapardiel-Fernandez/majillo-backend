package com.majillo.backend.commerce.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DispatchFlowTest {
    @Test
    void reservationCanBeConsumedOnlyOnce() {
        StockReservation reservation = new StockReservation(null, null, 2, "order-1");
        reservation.consume();
        assertEquals(ReservationStatus.CONSUMED, reservation.getStatus());
        assertThrows(IllegalStateException.class, reservation::consume);
    }

    @Test
    void orderCanOnlyBeFulfilledAfterConfirmation() {
        Order order = new Order(null, null);
        assertThrows(IllegalStateException.class, order::fulfill);
        order.confirm();
        order.fulfill();
        assertEquals(OrderStatus.FULFILLED, order.getStatus());
    }
}
