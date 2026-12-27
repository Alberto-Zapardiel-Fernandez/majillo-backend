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

    @Test
    void invoiceIssueChangesStatusFromDraftToIssued() {
        InvoiceSeries series = new InvoiceSeries("A");
        Invoice invoice = new Invoice(series, null);

        invoice.issue();

        assertEquals(InvoiceStatus.ISSUED, invoice.getStatus());
        assertThrows(IllegalStateException.class, invoice::issue);
    }

    @Test
    void confirmedOrderCanBeCancelledButFulfilledOrderCannot() {
        Order order = new Order(null, null);
        order.confirm();
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());

        assertThrows(IllegalStateException.class, order::fulfill);
    }
}
