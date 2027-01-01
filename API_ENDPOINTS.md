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
| Empresa | GET, PUT | `/company-settings` | Bearer (incluye perfil fiscal provisional) |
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
| Compras | GET | `/purchases/{id}/items` | Bearer |
| Compras | DELETE | `/purchases/{id}/items/{itemId}` | Bearer |
| Compras | POST | `/purchases/{id}/order` | Bearer |
| Compras | POST | `/purchases/{id}/receive` | Bearer |
| Compras | POST | `/purchases/{id}/archive` | Bearer |
| Compras | POST | `/purchases/{id}/unarchive` | Bearer |
| Reservas | POST | `/stock/reservations` | Bearer |
| Pedidos | GET, POST | `/orders` | Bearer |
| Pedidos | GET, DELETE | `/orders/{id}` | Bearer (DELETE solo para pedidos `DRAFT`) |
| Pedidos | POST | `/orders/{id}/items` | Bearer |
| Pedidos | POST | `/orders/{id}/confirm` | Bearer |
| Pedidos | POST | `/orders/{id}/cancel` | Bearer |
| Pedidos | POST | `/orders/{id}/dispatch` | Bearer |
| Presupuestos | GET, POST | `/quotes` | Bearer |
| Presupuestos | GET | `/quotes/{id}` | Bearer |
| Presupuestos | POST | `/quotes/{id}/items` | Bearer |
| Presupuestos | POST | `/quotes/{id}/status` | Bearer |
| Presupuestos | POST | `/quotes/{id}/convert-to-order?warehouseId={warehouseId}` | Bearer |
| IVA | GET, POST | `/tax-rates` | Bearer (territorio y tipo fiscal preparados) |
| Series | GET, POST | `/invoice-series` | Bearer |
| Emisión | POST | `/invoices?seriesId={seriesId}&orderId={orderId}` | Bearer |
| Facturas | GET | `/invoices` | Bearer |
| Facturas | POST | `/invoices?seriesId={seriesId}&orderId={orderId}` | Bearer |
| Facturas | GET | `/invoices/{id}/pdf` | Bearer; solo facturas emitidas |
| Facturas rectificativas | POST | `/invoices/{id}/rectify?seriesId={seriesId}` con JSON `{reason, mode, returnReference?, lines?}` | Bearer |
| Devoluciones | GET | `/returns` | Bearer |
| Crear devolución | POST | `/returns` con pedido, líneas devueltas y decisión `restock` | Bearer |
| Recibir devolución | POST | `/returns/{id}/receive` | Bearer |
| Facturas recibidas | GET, POST | `/supplier-invoices` | Bearer |
| Abonos de proveedor | POST | `/supplier-invoices/{id}/rectify` | Bearer |
| Pagos de proveedor | GET, POST | `/supplier-invoices/{id}/payments` | Bearer |
| Conciliar pago bancario | POST | `/supplier-payments/{id}/reconcile` | Bearer |
| Justificantes de factura | GET, POST | `/supplier-invoices/{id}/attachments` multipart | Bearer |
| Descargar justificante | GET | `/supplier-invoices/{id}/attachments/{attachmentId}/download` | Bearer; URL firmada 5 minutos |
| Coste de mercancía | GET | `/cost-summary?from=YYYY-MM-DD&to=YYYY-MM-DD` | Bearer |
| Cierres fiscales | GET, POST | `/fiscal-closures?from=YYYY-MM-DD&to=YYYY-MM-DD` | Bearer |
| Auditoría | GET | `/audit-events` | Bearer |

La configuración fiscal actual se expone dentro de `/company-settings`. La migración V15 prepara
territorios `SPAIN_MAINLAND`, `CANARY_ISLANDS`, `EU` y `OUTSIDE_EU`, además de tipos VAT, IGIC,
operación intracomunitaria y exportación. La emisión actual crea una factura numerada a partir de un pedido y conserva un snapshot fiscal
de emisor, destinatario, líneas, bases, impuestos y total. Las facturas emitidas quedan bloqueadas
para edición. La rectificación crea una nueva factura con importes inversos, permite seleccionar
líneas y cantidades parciales, admite modos DIFFERENCE/PARTIAL/RETURN y referencia de devolución,
manteniendo la original intacta. En modo PARTIAL debe incluirse al menos una línea y ninguna
cantidad puede superar la cantidad todavía pendiente de rectificar. No hay envío real a AEAT.
`GET /invoices` incluye las líneas fiscales necesarias para el detalle administrativo, pero no
serializa las relaciones internas con pedido, serie o factura rectificada. `GET /invoices/{id}/pdf`
genera el PDF en el servidor desde los snapshots fiscales persistidos, incluyendo el desglose de
IVA y la referencia exacta a la factura original cuando es rectificativa. Solo se permite descargar
una factura emitida; los documentos no emitidos responden con `409 Conflict`. El PDF no implica
envío a AEAT ni certifica por sí solo el cumplimiento legal definitivo. El territorio se muestra
con una etiqueta legible para el usuario; si faltan NIF o dirección del emisor, el PDF lo marca
explícitamente como perfil fiscal provisional y no debe utilizarse como factura definitiva.
Las devoluciones operativas se registran primero como REQUESTED y, al recibirlas, pasan a RECEIVED.
Solo las líneas marcadas con `restock=true` generan un movimiento de entrada de stock; la creación
de una devolución no emite automáticamente una rectificativa fiscal.

Las facturas recibidas se mantienen separadas de las facturas emitidas. Se registran con número
externo del proveedor, fechas, proveedor, compra opcional, líneas, snapshot de importes e IVA.
Una vez registradas no se editan; las correcciones futuras deberán representarse con el flujo
correspondiente de abonos o documentos rectificativos de proveedor.

`GET /api/v1/fiscal-summary` calcula el resumen del periodo indicado mediante `from` y `to`
(formato ISO `YYYY-MM-DD`). Si no se indican fechas, usa el trimestre natural actual e informa
de IVA repercutido, IVA soportado, saldo estimado y resultado bruto simplificado. El saldo de IVA
es una estimación de gestión basada únicamente en facturas registradas; no sustituye la liquidación
oficial y no incluye gastos generales, nóminas, amortizaciones ni el coste exacto de mercancía
vendida.

`GET /api/v1/operating-expenses` y `POST /api/v1/operating-expenses` gestionan gastos operativos
con fecha, categoría, base, IVA, total y marca de deducibilidad. `DELETE /api/v1/operating-expenses/{id}`
elimina un registro administrativo. La marca de deducibilidad no sustituye la revisión de la factura
ni el criterio de una asesoría fiscal. Estos endpoints también están declarados en
`backend/majillo-backend/src/main/resources/api/majillo-api.yml` junto con
`GET /api/v1/fiscal-summary`.
`GET /api/v1/cost-summary` calcula el coste de mercancía vendida usando movimientos de despacho
con coste unitario trazable. Los movimientos históricos que no tengan coste se contabilizan como
pendientes y se advierten en la respuesta.

`GET /api/v1/fiscal-closures` lista cierres congelados y `POST /api/v1/fiscal-closures?from=...&to=...`
crea una única fotografía inmutable del periodo. Un periodo idéntico no puede cerrarse dos veces.
`GET /api/v1/audit-events` devuelve los últimos eventos administrativos sensibles.
Los abonos admiten líneas parciales y controlan que no se abone acumulativamente más cantidad
de la facturada. Los pagos quedan registrados individualmente y actualizan el estado UNPAID,
PARTIALLY_PAID o PAID sin permitir superar el saldo.
Los pagos pueden marcarse como RECONCILED con la referencia de la operación bancaria.
Los justificantes aceptan PDF, JPG y PNG, se guardan en un bucket privado de Supabase Storage
y conservan nombre original, tipo, tamaño y hash SHA-256.
La descarga nunca expone el bucket: el backend genera una URL firmada temporal.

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
DELETE /orders/{id} (solo DRAFT)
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
- `GET /api/v1/orders/{id}/items`: líneas de un pedido, utilizadas para preparar devoluciones con cantidades validadas.
