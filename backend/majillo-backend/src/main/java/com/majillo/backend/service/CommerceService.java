package com.majillo.backend.service;

import com.majillo.backend.entity.InventoryMovement;
import com.majillo.backend.entity.InventoryStock;
import com.majillo.backend.entity.Invoice;
import com.majillo.backend.entity.InvoiceSeries;
import com.majillo.backend.entity.Order;
import com.majillo.backend.entity.OrderItem;
import com.majillo.backend.entity.OrderStatus;
import com.majillo.backend.entity.ProductVariant;
import com.majillo.backend.entity.Purchase;
import com.majillo.backend.entity.PurchaseItem;
import com.majillo.backend.entity.PurchaseStatus;
import com.majillo.backend.entity.Quote;
import com.majillo.backend.entity.QuoteItem;
import com.majillo.backend.entity.QuoteStatus;
import com.majillo.backend.entity.ReservationStatus;
import com.majillo.backend.entity.StockReservation;
import com.majillo.backend.entity.SupplierOffer;
import com.majillo.backend.entity.TaxRate;
import com.majillo.backend.entity.Warehouse;
import com.majillo.backend.repository.ClientRepository;
import com.majillo.backend.repository.InventoryMovementRepository;
import com.majillo.backend.repository.InventoryStockRepository;
import com.majillo.backend.repository.InvoiceRepository;
import com.majillo.backend.repository.InvoiceSeriesRepository;
import com.majillo.backend.repository.OrderItemRepository;
import com.majillo.backend.repository.OrderRepository;
import com.majillo.backend.repository.ProductVariantRepository;
import com.majillo.backend.repository.PurchaseItemRepository;
import com.majillo.backend.repository.PurchaseRepository;
import com.majillo.backend.repository.QuoteItemRepository;
import com.majillo.backend.repository.QuoteRepository;
import com.majillo.backend.repository.ReservationRepository;
import com.majillo.backend.repository.SupplierOfferRepository;
import com.majillo.backend.repository.SupplierRepository;
import com.majillo.backend.repository.TaxRateRepository;
import com.majillo.backend.repository.WarehouseRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Flujos transaccionales de compras, reservas, pedidos y facturación. */
@Service
public class CommerceService {
  private final PurchaseRepository purchases;
  private final PurchaseItemRepository purchaseItems;
  private final ReservationRepository reservations;
  private final OrderRepository orders;
  private final OrderItemRepository orderItems;
  private final InvoiceSeriesRepository series;
  private final InvoiceRepository invoices;
  private final TaxRateRepository taxes;
  private final SupplierRepository suppliers;
  private final WarehouseRepository warehouses;
  private final ProductVariantRepository variants;
  private final SupplierOfferRepository offers;
  private final InventoryStockRepository stocks;
  private final InventoryMovementRepository movements;
  private final ClientRepository clients;
  private final QuoteRepository quotes;
  private final QuoteItemRepository quoteItems;

  public CommerceService(
      PurchaseRepository p,
      PurchaseItemRepository pi,
      ReservationRepository r,
      OrderRepository o,
      OrderItemRepository oi,
      InvoiceSeriesRepository s,
      InvoiceRepository i,
      TaxRateRepository t,
      SupplierRepository su,
      WarehouseRepository w,
      ProductVariantRepository v,
      SupplierOfferRepository so,
      InventoryStockRepository st,
      InventoryMovementRepository m,
      ClientRepository c,
      QuoteRepository q,
      QuoteItemRepository qi) {
    purchases = p;
    purchaseItems = pi;
    reservations = r;
    orders = o;
    orderItems = oi;
    series = s;
    invoices = i;
    taxes = t;
    suppliers = su;
    warehouses = w;
    variants = v;
    offers = so;
    stocks = st;
    movements = m;
    clients = c;
    quotes = q;
    quoteItems = qi;
  }

  @Transactional
  public Purchase createPurchase(UUID supplierId, UUID warehouseId) {
    return purchases.save(new Purchase(find(suppliers, supplierId), find(warehouses, warehouseId)));
  }

  @Transactional
  public PurchaseItem addPurchaseItem(
      UUID purchaseId,
      UUID offerId,
      UUID variantId,
      String description,
      String supplierSku,
      BigDecimal unitCost,
      int quantity,
      boolean internalUse,
      boolean createProduct) {
    if (quantity <= 0) throw bad("quantity debe ser positiva");
    Purchase p = find(purchases, purchaseId);
    if (p.getStatus() != PurchaseStatus.DRAFT) throw bad("Compra no editable");
    SupplierOffer o = offerId == null ? null : find(offers, offerId);
    if (o != null && !o.isActive()) throw bad("Oferta inactiva");
    ProductVariant v = variantId == null ? o == null ? null : o.getVariant() : find(variants, variantId);
    BigDecimal cost = unitCost == null ? o == null ? null : o.getUnitCost() : unitCost;
    if (cost == null || cost.signum() < 0) throw bad("unitCost debe ser válido");
    if (v == null && (description == null || description.isBlank())) {
      throw bad("La línea debe indicar una variante o una descripción");
    }
    return purchaseItems.save(
        new PurchaseItem(p, o, v, description, supplierSku, cost, quantity, internalUse, createProduct));
  }

  @Transactional(readOnly = true)
  public List<PurchaseItem> purchaseItems(UUID purchaseId) {
    find(purchases, purchaseId);
    return purchaseItems.findAllByPurchaseId(purchaseId);
  }

  @Transactional
  public void deletePurchaseItem(UUID purchaseId, UUID itemId) {
    Purchase purchase = find(purchases, purchaseId);
    if (purchase.getStatus() != PurchaseStatus.DRAFT) throw bad("Compra no editable");
    PurchaseItem item = find(purchaseItems, itemId);
    if (!item.getPurchase().getId().equals(purchaseId)) throw bad("La línea no pertenece a la compra");
    purchaseItems.delete(item);
  }

  @Transactional
  public Purchase orderPurchase(UUID id) {
    Purchase p = find(purchases, id);
    if (purchaseItems.findAllByPurchaseId(id).isEmpty())
      throw bad("La compra debe tener al menos una línea");
    try {
      p.order();
    } catch (IllegalStateException e) {
      throw bad(e.getMessage());
    }
    return purchases.save(p);
  }

  @Transactional
  public Purchase receivePurchase(UUID id, Map<String, Integer> requestedQuantities) {
    Purchase p = find(purchases, id);
    List<PurchaseItem> lines = purchaseItems.findAllByPurchaseId(id);
    boolean complete = true;
    for (PurchaseItem item : lines) {
      Integer requested = requestedQuantities == null ? null : requestedQuantities.get(item.getId().toString());
      int target = requested == null ? item.getQuantity() : requested;
      if (target < 0 || target > item.getQuantity()) throw bad("La cantidad recibida no es válida");
      int delta = target - item.getReceivedQuantity();
      if (delta != 0 && !item.isInternalUse() && item.getVariant() != null) {
        InventoryStock st =
            stocks
                .findByWarehouseIdAndVariantId(p.getWarehouse().getId(), item.getVariant().getId())
                .orElseGet(() -> new InventoryStock(p.getWarehouse(), item.getVariant(), 0));
        st.adjust(delta);
        stocks.save(st);
        movements.save(new InventoryMovement(
            p.getWarehouse(), item.getVariant(), delta, "PURCHASE", id.toString()));
      }

      item.setReceivedQuantity(target);
      if (target < item.getQuantity()) complete = false;
      purchaseItems.save(item);
    }
    try {
      p.recordReceipt(complete);
    } catch (IllegalStateException e) {
      throw bad(e.getMessage());
    }
    return purchases.save(p);
  }

  @Transactional
  public Purchase archivePurchase(UUID id) {
    Purchase purchase = find(purchases, id);
    if (purchase.getStatus() != PurchaseStatus.RECEIVED)
      throw bad("Solo se pueden archivar compras recibidas");
    purchase.setArchived(true);
    return purchases.save(purchase);
  }

  @Transactional
  public Purchase unarchivePurchase(UUID id) {
    Purchase purchase = find(purchases, id);
    purchase.setArchived(false);
    return purchases.save(purchase);
  }

  @Transactional
  public StockReservation reserve(
      UUID warehouseId, UUID variantId, int quantity, String reference) {
    if (quantity <= 0) throw bad("quantity debe ser positiva");
    Warehouse w = find(warehouses, warehouseId);
    ProductVariant v = find(variants, variantId);
    int available =
        stocks
            .findByWarehouseIdAndVariantId(warehouseId, variantId)
            .map(InventoryStock::getQuantity)
            .orElse(0);
    long reserved = reservations.sumReserved(warehouseId, variantId, ReservationStatus.ACTIVE);
    if (quantity > available - reserved) throw bad("Stock disponible insuficiente");
    return reservations.save(new StockReservation(w, v, quantity, reference));
  }

  @Transactional
  public Order createOrder(UUID clientId, UUID warehouseId) {
    return orders.save(
        new Order(
            clientId == null ? null : find(clients, clientId), find(warehouses, warehouseId)));
  }

  @Transactional
  public OrderItem addOrderItem(
      UUID orderId, UUID variantId, int quantity, BigDecimal price, BigDecimal discount) {
    if (quantity <= 0 || price == null || price.signum() < 0) throw bad("Línea inválida");
    Order o = find(orders, orderId);
    if (o.getStatus() != OrderStatus.DRAFT) throw bad("Pedido no editable");
    return orderItems.save(new OrderItem(o, find(variants, variantId), quantity, price, discount));
  }

  @Transactional
  public Order confirmOrder(UUID id) {
    Order o = find(orders, id);
    List<OrderItem> items = orderItems.findAllByOrderId(id);
    if (items.isEmpty()) throw bad("El pedido debe tener al menos una línea");
    for (OrderItem item : items)
      reserve(
          o.getWarehouse().getId(), item.getVariant().getId(), item.getQuantity(), id.toString());
    try {
      o.confirm();
    } catch (IllegalStateException e) {
      throw bad(e.getMessage());
    }
    return orders.save(o);
  }

  @Transactional
  public Order cancelOrder(UUID id) {
    Order o = find(orders, id);
    for (StockReservation reservation :
        reservations.findAllByReferenceAndStatus(id.toString(), ReservationStatus.ACTIVE)) {
      reservation.release();
      reservations.save(reservation);
    }
    try {
      o.cancel();
    } catch (IllegalStateException e) {
      throw bad(e.getMessage());
    }
    return orders.save(o);
  }

  @Transactional
  public Order dispatchOrder(UUID id) {
    Order o = find(orders, id);
    if (o.getStatus() != OrderStatus.CONFIRMED)
      throw bad("Solo un pedido CONFIRMED puede servirse");
    List<StockReservation> active =
        reservations.findAllByReferenceAndStatus(id.toString(), ReservationStatus.ACTIVE);
    if (active.isEmpty()) throw bad("El pedido no tiene reservas activas");
    for (StockReservation reservation : active) {
      InventoryStock stock =
          findStock(reservation.getWarehouse().getId(), reservation.getVariant().getId());
      try {
        stock.adjust(-reservation.getQuantity());
      } catch (IllegalArgumentException e) {
        throw bad("Stock físico insuficiente para servir el pedido");
      }
      stocks.save(stock);
      movements.save(
          new InventoryMovement(
              reservation.getWarehouse(),
              reservation.getVariant(),
              -reservation.getQuantity(),
              "DISPATCH",
              id.toString()));
      reservation.consume();
      reservations.save(reservation);
    }
    o.fulfill();
    return orders.save(o);
  }

  @Transactional
  public Quote createQuote(UUID clientId) {
    return quotes.save(new Quote(clientId == null ? null : find(clients, clientId)));
  }

  @Transactional
  public QuoteItem addQuoteItem(
      UUID quoteId, UUID variantId, int quantity, BigDecimal price, BigDecimal discount) {
    if (quantity <= 0 || price == null || price.signum() < 0)
      throw bad("Línea de presupuesto inválida");
    Quote q = find(quotes, quoteId);
    if (q.getStatus() != QuoteStatus.DRAFT) throw bad("Presupuesto no editable");
    return quoteItems.save(new QuoteItem(q, find(variants, variantId), quantity, price, discount));
  }

  @Transactional(readOnly = true)
  public List<Quote> quotes() {
    return quotes.findAll();
  }

  @Transactional(readOnly = true)
  public Quote quote(UUID id) {
    return find(quotes, id);
  }

  @Transactional(readOnly = true)
  public List<Purchase> purchases() {
    return purchases.findAll();
  }

  @Transactional(readOnly = true)
  public Purchase purchase(UUID id) {
    return find(purchases, id);
  }

  @Transactional(readOnly = true)
  public List<Order> orders() {
    return orders.findAll();
  }

  @Transactional(readOnly = true)
  public Order order(UUID id) {
    return find(orders, id);
  }

  @Transactional(readOnly = true)
  public List<Invoice> invoices() {
    return invoices.findAll();
  }

  @Transactional
  public Quote changeQuoteStatus(UUID id, QuoteStatus status) {
    Quote q = find(quotes, id);
    try {
      q.transition(status);
    } catch (IllegalStateException | IllegalArgumentException e) {
      throw bad(e.getMessage());
    }
    return quotes.save(q);
  }

  @Transactional
  public Order convertQuote(UUID quoteId, UUID warehouseId) {
    Quote q = changeQuoteStatus(quoteId, QuoteStatus.ACCEPTED);
    Order o = createOrder(q.getClient() == null ? null : q.getClient().getId(), warehouseId);
    for (QuoteItem item : quoteItems.findAllByQuoteId(quoteId))
      orderItems.save(
          new OrderItem(
              o, item.getVariant(), item.getQuantity(), item.getUnitPrice(), item.getDiscount()));
    return o;
  }

  @Transactional
  public InvoiceSeries createSeries(String code) {
    if (code == null || code.isBlank()) throw bad("code obligatorio");
    return series.save(new InvoiceSeries(code.trim()));
  }

  @Transactional
  public Invoice issueInvoice(UUID seriesId, UUID orderId) {
    InvoiceSeries s = find(series, seriesId);
    if (!s.isActive()) throw bad("Serie inactiva");
    Order o = find(orders, orderId);
    Invoice invoice = new Invoice(s, o);
    invoice.issue();
    return invoices.save(invoice);
  }

  @Transactional(readOnly = true)
  public List<TaxRate> taxRates() {
    return taxes.findAll();
  }

  @Transactional
  public TaxRate taxRate(String code, String name, BigDecimal rate) {
    if (rate == null || rate.signum() < 0 || rate.compareTo(BigDecimal.valueOf(100)) > 0)
      throw bad("IVA fuera de rango");
    return taxes.save(new TaxRate(code, name, rate));
  }

  private <T> T find(org.springframework.data.jpa.repository.JpaRepository<T, UUID> r, UUID id) {
    return r.findById(id)
        .orElseThrow(
            () ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso no encontrado: " + id));
  }

  private ResponseStatusException bad(String m) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
  }

  private InventoryStock findStock(UUID warehouseId, UUID variantId) {
    return stocks
        .findByWarehouseIdAndVariantId(warehouseId, variantId)
        .orElseThrow(() -> bad("No existe stock físico para servir el pedido"));
  }
}
