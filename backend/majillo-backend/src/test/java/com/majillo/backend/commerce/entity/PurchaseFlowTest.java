package com.majillo.backend.commerce.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PurchaseFlowTest {

    @Test
    void purchaseMustBeOrderedBeforeReceiving() {
        Purchase purchase = new Purchase(null, null);

        assertThrows(IllegalStateException.class, purchase::receive);

        purchase.order();
        assertEquals(PurchaseStatus.ORDERED, purchase.getStatus());

        purchase.receive();
        assertEquals(PurchaseStatus.RECEIVED, purchase.getStatus());
    }

    @Test
    void receivedPurchaseCannotBeOrderedAgain() {
        Purchase purchase = new Purchase(null, null);
        purchase.order();
        purchase.receive();

        assertThrows(IllegalStateException.class, purchase::order);
    }
}
