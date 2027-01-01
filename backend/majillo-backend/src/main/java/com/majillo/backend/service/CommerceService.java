package com.majillo.backend.service;

import com.majillo.backend.entity.InventoryMovement;
import com.majillo.backend.entity.InventoryStock;
import com.majillo.backend.entity.Invoice;
import com.majillo.backend.entity.InvoiceItem;
import com.majillo.backend.entity.InvoiceSeries;
import com.majillo.backend.entity.CustomerReturn;
import com.majillo.backend.entity.CustomerReturnItem;
import com.majillo.backend.entity.CustomerReturnStatus;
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
import com.majillo.backend.entity.SupplierInvoice;
import com.majillo.backend.entity.SupplierInvoiceItem;
import com.majillo.backend.entity.Supplier;
import com.majillo.backend.entity.SupplierPayment;
import com.majillo.backend.entity.PurchaseStatus;
import com.majillo.backend.entity.TaxRate;
import com.majillo.backend.entity.Warehouse;
import com.majillo.backend.api.dto.RectificationLine;
import com.majillo.backend.repository.ClientRepository;
import com.majillo.backend.repository.CustomerReturnRepository;
import com.majillo.backend.repository.CompanySettingsRepository;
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
import com.majillo.backend.repository.SupplierInvoiceRepository;
import com.majillo.backend.repository.SupplierPaymentRepository;
import com.majillo.backend.repository.SupplierRepository;
import com.majillo.backend.repository.TaxRateRepository;
import com.majillo.backend.repository.WarehouseRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
  private final CompanySettingsRepository companySettings;
  private final CustomerReturnRepository customerReturns;
  private final SupplierInvoiceRepository supplierInvoices;
  private final SupplierPaymentRepository supplierPayments;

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
      QuoteItemRepository qi,
      CompanySettingsRepository cs,
      CustomerReturnRepository cr,
      SupplierInvoiceRepository sir,
      SupplierPaymentRepository spr) {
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
    companySettings = cs;
    customerReturns = cr;
    supplierInvoices = sir;
    supplierPayments = spr;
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
            p.getWarehouse(), item.getVariant(), delta, "PURCHASE", id.toString(),
            item.getUnitCost()));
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
    ProductVariant variant = find(variants, variantId);
    InventoryStock stock = findStock(o.getWarehouse().getId(), variantId);
    long reserved = reservations.sumReserved(o.getWarehouse().getId(), variantId, ReservationStatus.ACTIVE);
    int draftQuantity =
        orderItems.findAllByOrderId(orderId).stream()
            .filter(item -> item.getVariant().getId().equals(variantId))
            .mapToInt(OrderItem::getQuantity)
            .sum();
    if (quantity > stock.getQuantity() - reserved - draftQuantity)
      throw bad("La cantidad supera el stock disponible");
    return orderItems.save(new OrderItem(o, variant, quantity, price, discount));
  }

  /** Devuelve las líneas asociadas a un pedido para operaciones posteriores. */
  @Transactional(readOnly = true)
  public List<OrderItem> orderItems(UUID orderId) {
    find(orders, orderId);
    return orderItems.findAllByOrderId(orderId);
  }

  /** Elimina una línea únicamente mientras el pedido siga siendo editable. */
  @Transactional
  public void deleteOrderItem(UUID orderId, UUID itemId) {
    Order order = find(orders, orderId);
    if (order.getStatus() != OrderStatus.DRAFT) throw bad("Solo se pueden eliminar líneas de un pedido DRAFT");
    OrderItem item = find(orderItems, itemId);
    if (!item.getOrder().getId().equals(orderId)) throw bad("Línea no perteneciente al pedido");
    orderItems.delete(item);
  }

  /** Elimina un pedido incompleto y sus líneas mientras siga en estado DRAFT. */
  @Transactional
  public void deleteOrder(UUID id) {
    Order order = find(orders, id);
    if (order.getStatus() != OrderStatus.DRAFT) {
      throw bad("Solo se pueden eliminar pedidos DRAFT");
    }
    orders.delete(order);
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
              id.toString(),
              movements.averageInboundCost(
                  reservation.getWarehouse().getId(), reservation.getVariant().getId())));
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
    return invoices.findAllByOrderByIssuedAtDesc();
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

  @Transactional(readOnly = true)
  public java.util.List<InvoiceSeries> invoiceSeries() {
    return series.findAllByOrderByCodeAsc();
  }

  @Transactional
  public Invoice issueInvoice(UUID seriesId, UUID orderId) {
    InvoiceSeries s =
        series
            .findByIdForUpdate(seriesId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serie no encontrada"));
    if (!s.isActive()) throw bad("Serie inactiva");
    Order o = find(orders, orderId);
    if (o.getStatus() == OrderStatus.CANCELLED)
      throw bad("No se puede facturar un pedido cancelado");
    com.majillo.backend.entity.CompanySettings company =
        companySettings
            .findById(com.majillo.backend.entity.CompanySettings.SINGLETON_ID)
            .orElseThrow(() -> bad("La configuración fiscal de empresa no está inicializada"));
    Invoice invoice = new Invoice(s, o);
    invoice.snapshotIssuer(
        company.getLegalName(),
        company.getTaxIdentifier(),
        company.getAddress(),
        company.getFiscalTerritory());
    if (o.getClient() != null) {
      invoice.snapshotRecipient(
          o.getClient().getName(),
          o.getClient().getCompanyName(),
          o.getClient().getTaxIdentifier(),
          o.getClient().getAddress());
    }
    for (OrderItem item : orderItems.findAllByOrderId(orderId)) {
      BigDecimal taxRate =
          o.getTaxRate() == null ? item.getVariant().getTaxRate() : o.getTaxRate().getRate();
      invoice.addItem(
          new InvoiceItem(
              invoice,
              item.getVariant().getProduct().getName(),
              item.getVariant().getSku(),
              item.getQuantity(),
              item.getUnitPrice(),
              item.getDiscount(),
              taxRate));
    }
    invoice.issue();
    Invoice saved = invoices.save(invoice);
    return invoices
        .findByIdWithItemsAndSeries(saved.getId())
        .orElseThrow(() -> bad("No se ha podido recuperar la factura emitida"));
  }

  @Transactional
  public Invoice rectifyInvoice(
      UUID seriesId,
      UUID invoiceId,
      String reason,
      String mode,
      String returnReference,
      List<RectificationLine> requestedLines) {
    InvoiceSeries s =
        series
            .findByIdForUpdate(seriesId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serie no encontrada"));
    if (!s.isActive()) throw bad("Serie inactiva");
    Invoice original = find(invoices, invoiceId);
    if (original.getStatus() != com.majillo.backend.entity.InvoiceStatus.ISSUED)
      throw bad("Solo se pueden rectificar facturas emitidas");
    if ("PARTIAL".equals(mode) && (requestedLines == null || requestedLines.isEmpty()))
      throw bad("Una rectificación parcial debe incluir al menos una línea");
    Invoice rectification = new Invoice(s, original.getOrder());
    try {
      rectification.markAsRectification(
          original, reason, mode == null ? "DIFFERENCE" : mode, returnReference);
      Map<UUID, Integer> quantities = requestedQuantities(original, requestedLines);
      for (com.majillo.backend.entity.InvoiceItem item : original.getItems()) {
        Integer quantity = quantities.get(item.getId());
        if (quantity == null) continue;
        int alreadyRectified = alreadyRectifiedQuantity(original, item);
        if (quantity > item.getQuantity() - alreadyRectified)
          throw bad("La cantidad rectificada supera la cantidad pendiente de la línea");
        BigDecimal discount =
            item.getDiscount()
                .multiply(BigDecimal.valueOf(quantity))
                .divide(BigDecimal.valueOf(item.getQuantity()), 2, RoundingMode.HALF_UP);
        com.majillo.backend.entity.InvoiceItem rectificationItem =
            new com.majillo.backend.entity.InvoiceItem(
                rectification,
                item.getDescription(),
                item.getSku(),
                quantity,
                item.getUnitPrice(),
                discount,
                item.getTaxRate(),
                (short) -1);
        rectificationItem.setSourceInvoiceItem(item);
        rectification.addRectificationItem(rectificationItem);
      }

      rectification.issue();
      Invoice saved = invoices.save(rectification);
      return invoices
          .findByIdWithItemsAndSeries(saved.getId())
          .orElseThrow(() -> bad("No se ha podido recuperar la factura rectificativa"));
    } catch (IllegalArgumentException | IllegalStateException e) {
      throw bad(e.getMessage());
    }
  }

  @Transactional
  public CustomerReturn createCustomerReturn(
      UUID orderId,
      UUID invoiceId,
      UUID warehouseId,
      String reason,
      String reference,
      List<com.majillo.backend.api.dto.CustomerReturnLine> requestedLines) {
    Order order = find(orders, orderId);
    if (order.getStatus() != OrderStatus.FULFILLED)
      throw bad("Solo se pueden devolver pedidos servidos");
    Warehouse warehouse = find(warehouses, warehouseId);
    if (!warehouse.getId().equals(order.getWarehouse().getId()))
      throw bad("El almacén no coincide con el pedido");
    if (reason == null || reason.isBlank()) throw bad("El motivo de devolución es obligatorio");
    Invoice invoice = invoiceId == null ? null : find(invoices, invoiceId);
    if (invoice != null
        && (invoice.getOrder() == null || !orderId.equals(invoice.getOrder().getId())))
      throw bad("La factura no pertenece al pedido");
    if (requestedLines == null || requestedLines.isEmpty())
      throw bad("La devolución debe incluir al menos una línea");

    CustomerReturn customerReturn =
        new CustomerReturn(order, invoice, warehouse, reason.trim(), normalize(reference));
    Set<UUID> seen = new HashSet<>();
    for (com.majillo.backend.api.dto.CustomerReturnLine line : requestedLines) {
      if (line.getOrderItemId() == null
          || line.getQuantity() == null
          || line.getQuantity() <= 0
          || !seen.add(line.getOrderItemId()))
        throw bad("Línea de devolución no válida");
      OrderItem orderItem =
          orderItems
              .findById(line.getOrderItemId())
              .orElseThrow(() -> bad("La línea de pedido no existe"));
      if (!orderId.equals(orderItem.getOrder().getId()))
        throw bad("La línea no pertenece al pedido");
      int alreadyReturned =
          customerReturns.findAllByOrderId(orderId).stream()
              .filter(existing -> existing.getStatus() != CustomerReturnStatus.REJECTED)
              .flatMap(existing -> existing.getItems().stream())
              .filter(item -> item.getOrderItem().getId().equals(orderItem.getId()))
              .mapToInt(CustomerReturnItem::getQuantity)
              .sum();
      if (line.getQuantity() > orderItem.getQuantity() - alreadyReturned)
        throw bad("La cantidad devuelta supera la cantidad pendiente");
      customerReturn.addItem(
          new CustomerReturnItem(
              customerReturn, orderItem, line.getQuantity(), Boolean.TRUE.equals(line.getRestock())));
    }
    return customerReturns.save(customerReturn);
  }

  @Transactional
  public CustomerReturn receiveCustomerReturn(UUID returnId) {
    CustomerReturn customerReturn = find(customerReturns, returnId);
    if (customerReturn.getStatus() != CustomerReturnStatus.REQUESTED)
      throw bad("Solo se puede recibir una devolución solicitada");
    for (CustomerReturnItem item : customerReturn.getItems()) {
      if (!item.isRestock()) continue;
      InventoryStock stock =
          stocks
              .findByWarehouseIdAndVariantId(
                  customerReturn.getWarehouse().getId(), item.getOrderItem().getVariant().getId())
              .orElseGet(
                  () ->
                      new InventoryStock(
                          customerReturn.getWarehouse(), item.getOrderItem().getVariant(), 0));
      stock.adjust(item.getQuantity());
      stocks.save(stock);
      movements.save(
          new InventoryMovement(
              customerReturn.getWarehouse(),
              item.getOrderItem().getVariant(),
              item.getQuantity(),
              "CUSTOMER_RETURN",
              customerReturn.getId().toString()));
      item.markStockAdjusted();
    }

    customerReturn.receive();
    return customerReturns.save(customerReturn);
  }

  /** Returns all customer returns ordered from newest to oldest. */
  @Transactional(readOnly = true)
  public List<CustomerReturn> listCustomerReturns() {
    return customerReturns.findAllByOrderByCreatedAtDesc();
  }

  private String normalize(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  @Transactional(readOnly = true)
  public List<SupplierInvoice> supplierInvoices() {
    return supplierInvoices.findAll();
  }

  @Transactional
  public SupplierInvoice createSupplierInvoice(
      UUID supplierId,
      UUID purchaseId,
      String invoiceNumber,
      java.time.LocalDate issueDate,
      java.time.LocalDate operationDate,
      java.time.LocalDate dueDate,
      String currencyCode,
      String notes,
      List<com.majillo.backend.api.dto.SupplierInvoiceLine> requestedLines) {
    Supplier supplier = find(suppliers, supplierId);
    if (invoiceNumber == null || invoiceNumber.isBlank())
      throw bad("El número de factura del proveedor es obligatorio");
    if (issueDate == null) throw bad("La fecha de factura es obligatoria");
    if (requestedLines == null || requestedLines.isEmpty())
      throw bad("La factura debe incluir al menos una línea");
    if (supplierInvoices.existsBySupplierIdAndSupplierInvoiceNumber(
        supplierId, invoiceNumber.trim()))
      throw bad("Ya existe una factura con ese número para el proveedor");

    Purchase purchase = purchaseId == null ? null : find(purchases, purchaseId);
    if (purchase != null) {
      if (!supplierId.equals(purchase.getSupplier().getId()))
        throw bad("La compra no pertenece al proveedor");
      if (purchase.getStatus() == PurchaseStatus.DRAFT
          || purchase.getStatus() == PurchaseStatus.CANCELLED)
        throw bad("La compra no está disponible para asociar una factura");
    }
    SupplierInvoice invoice =
        new SupplierInvoice(
            supplier,
            purchase,
            invoiceNumber.trim(),
            issueDate,
            operationDate,
            dueDate,
            currencyCode == null || currencyCode.isBlank() ? "EUR" : currencyCode.trim().toUpperCase(),
            normalize(notes));
    for (com.majillo.backend.api.dto.SupplierInvoiceLine line : requestedLines) {
      invoice.addItem(
          new SupplierInvoiceItem(
              invoice,
              line.getDescription(),
              line.getSupplierSku(),
              line.getQuantity(),
              line.getUnitCost(),
              line.getDiscount() == null ? BigDecimal.ZERO : line.getDiscount(),
              line.getTaxRate()));
    }
    invoice.record();
    return supplierInvoices.save(invoice);
  }

  @Transactional
  public SupplierInvoice rectifySupplierInvoice(
      UUID invoiceId,
      String invoiceNumber,
      java.time.LocalDate issueDate,
      String reason,
      List<com.majillo.backend.api.dto.SupplierRectificationLine> requestedLines) {
    SupplierInvoice original = find(supplierInvoices, invoiceId);
    if (invoiceNumber == null || invoiceNumber.isBlank() || issueDate == null)
      throw bad("Número y fecha del abono son obligatorios");
    if (supplierInvoices.existsBySupplierIdAndSupplierInvoiceNumber(
        original.getSupplier().getId(), invoiceNumber.trim()))
      throw bad("Ya existe una factura con ese número para el proveedor");
    if (requestedLines == null || requestedLines.isEmpty())
      throw bad("El abono debe incluir al menos una línea");

    SupplierInvoice creditNote =
        new SupplierInvoice(
            original.getSupplier(),
            original.getPurchase(),
            invoiceNumber.trim(),
            issueDate,
            original.getOperationDate(),
            null,
            original.getCurrencyCode(),
            null);
    try {
      creditNote.markAsCreditNote(original, reason);
      Set<UUID> seen = new HashSet<>();
      for (com.majillo.backend.api.dto.SupplierRectificationLine line : requestedLines) {
        if (line.getSupplierInvoiceItemId() == null
            || line.getQuantity() == null
            || line.getQuantity() <= 0
            || !seen.add(line.getSupplierInvoiceItemId()))
          throw bad("Línea de abono no válida");
        SupplierInvoiceItem originalItem =
            original.getItems().stream()
                .filter(item -> item.getId().equals(line.getSupplierInvoiceItemId()))
                .findFirst()
                .orElseThrow(() -> bad("La línea no pertenece a la factura original"));
        int alreadyCredited =
            supplierInvoices.findAllByRectifiedInvoiceId(original.getId()).stream()
                .flatMap(invoice -> invoice.getItems().stream())
                .filter(
                    item ->
                        item.getSourceInvoiceItem() != null
                            && originalItem
                                .getId()
                                .equals(item.getSourceInvoiceItem().getId()))
                .mapToInt(SupplierInvoiceItem::getQuantity)
                .sum();
        if (line.getQuantity() > originalItem.getQuantity() - alreadyCredited)
          throw bad("La cantidad abonada supera la cantidad pendiente");
        BigDecimal discount =
            originalItem
                .getDiscount()
                .multiply(BigDecimal.valueOf(line.getQuantity()))
                .divide(
                    BigDecimal.valueOf(originalItem.getQuantity()), 2, RoundingMode.HALF_UP);
        SupplierInvoiceItem creditLine =
            new SupplierInvoiceItem(
                creditNote,
                originalItem.getDescription(),
                originalItem.getSupplierSku(),
                line.getQuantity(),
                originalItem.getUnitCost(),
                discount,
                originalItem.getTaxRate(),
                (short) -1);
        creditLine.setSourceInvoiceItem(originalItem);
        creditNote.addItem(creditLine);
      }
      creditNote.record();
      return supplierInvoices.save(creditNote);
    } catch (IllegalArgumentException | IllegalStateException e) {
      throw bad(e.getMessage());
    }
  }

  @Transactional(readOnly = true)
  public List<SupplierPayment> supplierInvoicePayments(UUID invoiceId) {
    find(supplierInvoices, invoiceId);
    return supplierPayments.findAllBySupplierInvoiceId(invoiceId);
  }

  @Transactional
  public SupplierPayment registerSupplierInvoicePayment(
      UUID invoiceId,
      BigDecimal amount,
      java.time.LocalDate paymentDate,
      String reference,
      String notes) {
    SupplierInvoice invoice = find(supplierInvoices, invoiceId);
    try {
      invoice.registerPayment(amount);
      SupplierPayment payment =
          new SupplierPayment(invoice, amount, paymentDate, normalize(reference), normalize(notes));
      SupplierPayment saved = supplierPayments.save(payment);
      supplierInvoices.save(invoice);
      return saved;
    } catch (IllegalArgumentException | IllegalStateException e) {
      throw bad(e.getMessage());
    }

  }

  @Transactional
  public SupplierPayment reconcileSupplierPayment(
      UUID paymentId, String bankTransactionId, String bankAccount, String notes) {
    SupplierPayment payment = find(supplierPayments, paymentId);
    try {
      payment.reconcile(bankTransactionId, bankAccount, notes);
      return supplierPayments.save(payment);
    } catch (IllegalArgumentException exception) {
      throw bad(exception.getMessage());
    }
  }

  private int alreadyRectifiedQuantity(
      Invoice original, com.majillo.backend.entity.InvoiceItem item) {
    return invoices.findAllByRectifiedInvoiceId(original.getId()).stream()
        .flatMap(invoice -> invoice.getItems().stream())
        .filter(
            rectifiedItem ->
                rectifiedItem.getSourceInvoiceItem() != null
                    && item.getId().equals(rectifiedItem.getSourceInvoiceItem().getId()))
        .mapToInt(com.majillo.backend.entity.InvoiceItem::getQuantity)
        .sum();
  }

  private Map<UUID, Integer> requestedQuantities(
      Invoice original, List<RectificationLine> requestedLines) {
    Map<UUID, Integer> quantities = new HashMap<>();
    if (requestedLines == null || requestedLines.isEmpty()) {
      for (com.majillo.backend.entity.InvoiceItem item : original.getItems())
        quantities.put(item.getId(), item.getQuantity());
      return quantities;
    }
    Set<UUID> seen = new HashSet<>();
    for (RectificationLine line : requestedLines) {
      if (line.getInvoiceItemId() == null
          || line.getQuantity() == null
          || line.getQuantity() <= 0
          || !seen.add(line.getInvoiceItemId())) throw bad("Línea de rectificación no válida");
      com.majillo.backend.entity.InvoiceItem originalItem =
          original.getItems().stream()
              .filter(item -> item.getId().equals(line.getInvoiceItemId()))
              .findFirst()
              .orElseThrow(() -> bad("La línea no pertenece a la factura original"));
      if (line.getQuantity() > originalItem.getQuantity())
        throw bad("La cantidad rectificada supera la cantidad facturada");
      quantities.put(line.getInvoiceItemId(), line.getQuantity());
    }
    return quantities;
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
