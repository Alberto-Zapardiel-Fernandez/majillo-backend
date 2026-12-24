package com.majillo.backend.commerce.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {
    @Test
    void allowsDraftToSentAndSentToAccepted() {
        Quote quote = new Quote(null);
        quote.transition(QuoteStatus.SENT);
        quote.transition(QuoteStatus.ACCEPTED);
        assertEquals(QuoteStatus.ACCEPTED, quote.getStatus());
    }

    @Test
    void rejectsInvalidTransition() {
        Quote quote = new Quote(null);
        assertThrows(IllegalStateException.class, () -> quote.transition(QuoteStatus.ACCEPTED));
    }
}
