package com.majillo.backend.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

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
