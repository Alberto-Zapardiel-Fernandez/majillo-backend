# Majillo API - endpoints

Contrato fuente: `backend/majillo-backend/src/main/resources/api/majillo-api.yml`.
Base local: `http://localhost:8080/api/v1`.

Todos los endpoints salvo health, documentación y autenticación requieren:

```http
Authorization: Bearer {{accessToken}}
```

| Módulo | Método | Ruta | Seguridad |
|---|---|---|---|
| Health | GET | `/health` | Público |
| Auth | POST | `/auth/login` | Público |
| Auth | POST | `/auth/refresh` | Cookie refresh |
| Auth | POST | `/auth/logout` | Cookie refresh |
| Auth | GET | `/auth/session` | Bearer |
| Empresa | GET, PUT | `/company-settings` | Bearer |
| Clientes | GET, POST | `/clients` | Bearer |
| Clientes | GET, PUT, DELETE | `/clients/{clientId}` | Bearer |
| Proveedores | GET, POST | `/suppliers` | Bearer |
| Proveedores | GET, PUT, DELETE | `/suppliers/{supplierId}` | Bearer |
| Catálogo | GET, POST | `/categories`, `/brands`, `/sizes`, `/colors` | Bearer |
| Productos | GET, POST | `/products` | Bearer |
| Variantes | POST | `/variants` | Bearer |
| Variantes | GET | `/products/{productId}/variants` | Bearer |
| Ofertas | POST | `/supplier-offers` | Bearer |
| Ofertas | GET | `/variants/{variantId}/supplier-offers` | Bearer |
| Almacenes | GET, POST | `/warehouses` | Bearer |
| Stock | GET | `/warehouses/{warehouseId}/variants/{variantId}/stock` | Bearer |
| Stock | GET | `/warehouses/{warehouseId}/variants/{variantId}/stock-movements` | Bearer |
| Stock | POST | `/stock/adjustments` | Bearer |
| Compras | GET, POST | `/purchases` | Bearer |
| Compras | GET | `/purchases/{id}` | Bearer |
| Compras | POST | `/purchases/{id}/items` | Bearer |
| Compras | POST | `/purchases/{id}/order` | Bearer |
| Compras | POST | `/purchases/{id}/receive` | Bearer |
| Reservas | POST | `/stock/reservations` | Bearer |
| Pedidos | GET, POST | `/orders` | Bearer |
| Pedidos | GET | `/orders/{id}` | Bearer |
| Pedidos | POST | `/orders/{id}/items` | Bearer |
| Pedidos | POST | `/orders/{id}/confirm` | Bearer |
| Pedidos | POST | `/orders/{id}/cancel` | Bearer |
| Pedidos | POST | `/orders/{id}/dispatch` | Bearer |
| Presupuestos | GET, POST | `/quotes` | Bearer |
| Presupuestos | GET | `/quotes/{id}` | Bearer |
| Presupuestos | POST | `/quotes/{id}/items` | Bearer |
| Presupuestos | POST | `/quotes/{id}/status` | Bearer |
| Presupuestos | POST | `/quotes/{id}/convert-to-order?warehouseId={warehouseId}` | Bearer |
| IVA | GET, POST | `/tax-rates` | Bearer |
| Series | POST | `/invoice-series` | Bearer |
| Facturas | GET | `/invoices` | Bearer |
| Facturas | POST | `/invoices?seriesId={seriesId}&orderId={orderId}` | Bearer |

## Flujos principales

### Compra y stock

```text
POST /purchases
POST /purchases/{id}/items
POST /purchases/{id}/order
POST /purchases/{id}/receive
GET  /warehouses/{warehouseId}/variants/{variantId}/stock
```

La recepción genera un movimiento `PURCHASE` positivo y aumenta el stock físico.

### Pedido, reserva y despacho

```text
POST /orders
POST /orders/{id}/items
POST /orders/{id}/confirm
POST /orders/{id}/dispatch
```

La confirmación reserva unidades sin reducir el stock físico. El despacho reduce el stock, genera un movimiento `DISPATCH` negativo y consume la reserva. La cancelación libera las reservas activas.

### Autenticación

1. Ejecutar login y guardar `accessToken`.
2. Mantener la cookie HttpOnly de refresh.
3. En el frontend, renovar el access token ante una expiración.
4. Dejar login, refresh y logout sin Bearer manual.
