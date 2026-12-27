package com.majillo.backend.commerce.entity;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface TaxRateRepository extends JpaRepository<TaxRate, UUID> {}

interface PurchaseRepository extends JpaRepository<Purchase, UUID> {}

interface PurchaseItemRepository extends JpaRepository<PurchaseItem, UUID> {
  List<PurchaseItem> findAllByPurchaseId(UUID id);
}

interface ReservationRepository extends JpaRepository<StockReservation, UUID> {
  @Query(
      "select coalesce(sum(r.quantity),0) from StockReservation r where r.warehouse.id=:w and"
          + " r.variant.id=:v and r.status=:s")
  long sumReserved(@Param("w") UUID w, @Param("v") UUID v, @Param("s") ReservationStatus s);

  List<StockReservation> findAllByReferenceAndStatus(String reference, ReservationStatus status);
}

interface QuoteRepository extends JpaRepository<Quote, UUID> {}

interface QuoteItemRepository extends JpaRepository<QuoteItem, UUID> {
  List<QuoteItem> findAllByQuoteId(UUID id);
}

interface OrderRepository extends JpaRepository<Order, UUID> {}

interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
  List<OrderItem> findAllByOrderId(UUID id);
}

interface InvoiceSeriesRepository extends JpaRepository<InvoiceSeries, UUID> {}

interface InvoiceRepository extends JpaRepository<Invoice, UUID> {}
