# Majillo - estado del proyecto

Documento interno de seguimiento. No se publica en Git.

## Convenciones de mantenimiento

- Cada decisión funcional o técnica validada se registra en `DECISIONES.md`.
- Cada endpoint nuevo, modificado o retirado se refleja en `API_ENDPOINTS.md`.
- Este documento se actualiza al cerrar cada bloque de trabajo.
- Los tres documentos son internos y están excluidos mediante `.gitignore`.

## Completado

- ✅ Separación inicial de frontend React/Vite/TypeScript y backend Spring Boot/Java.
- ✅ Autenticación con email, JWT, refresh token HttpOnly y Google OAuth.
- ✅ Roles iniciales y protección de la zona administrativa.
- ✅ Configuración local separada de secretos y credenciales.
- ✅ API versionada bajo `/api/v1` y contrato OpenAPI.
- ✅ Modelo de empresa y configuración inicial.
- ✅ Gestión de clientes.
- ✅ Gestión de proveedores.
- ✅ Catálogo normalizado de productos, variantes, tallas, colores, categorías y marcas.
- ✅ Alta y edición de productos y variantes.
- ✅ Activación/desactivación para conservar histórico.
- ✅ Imágenes de producto con Supabase Storage.
- ✅ Ofertas y referencias de proveedor.
- ✅ Almacenes.
- ✅ Stock por variante y almacén.
- ✅ Movimientos de stock auditables.
- ✅ Ajustes manuales de stock.
- ✅ Dashboard inicial conectado a datos reales.
- ✅ Compras con proveedor, almacén, líneas y costes.
- ✅ Búsqueda de artículos por nombre, marca, categoría, SKU, talla y color.
- ✅ Selección visual de variantes con miniaturas, SKU y referencia interna.
- ✅ Líneas de compra de catálogo, internas y artículos nuevos.
- ✅ Recepciones parciales y correcciones posteriores.
- ✅ Ajuste de stock por diferencia recibida.
- ✅ Fechas de compra y recepción.
- ✅ Archivado y desarchivado de compras.
- ✅ Impresión y guardado como PDF de compras.
- ✅ Pedidos con líneas y estados básicos.
- ✅ Reserva de stock al confirmar pedidos.
- ✅ Cancelación de pedidos liberando reservas.
- ✅ Despacho de pedidos con descuento de stock.
- ✅ Presupuestos y conversión a pedido.
- ✅ IVA configurable a nivel de API inicial.
- ✅ Fundaciones fiscales para España peninsular/Baleares, Canarias, UE y fuera de la UE.
- ✅ Perfil provisional de empresa editable con régimen, territorio y modo SIF.
- ✅ Tipos base preparados para IVA, IGIC, operación intracomunitaria y exportación.
- ✅ Estructuras iniciales para eventos fiscales y registros de facturación trazables.
- ✅ Series de facturación e invoices a nivel de API inicial.
- ✅ Facturas emitidas con snapshot fiscal de emisor, destinatario y operación.
- ✅ Cálculo persistido por línea de base imponible, impuesto y total.
- ✅ Bloqueo de facturas emitidas y numeración protegida frente a concurrencia.
- ✅ Rectificación por diferencias con motivo obligatorio y referencia a la factura original.
- ✅ Importes inversos en facturas rectificativas sin modificar la factura original.
- ✅ Rectificación parcial por línea y cantidad, con control de rectificaciones acumuladas.
- ✅ Modos de rectificación DIFFERENCE, PARTIAL y RETURN y referencia opcional de devolución.
- ✅ Registro de devoluciones de clientes asociado a pedidos servidos.
- ✅ Recepción de devoluciones con reposición de stock opcional y movimiento trazable.
- ✅ Modelo separado de facturas recibidas de proveedores con snapshot fiscal.
- ✅ Asociación opcional de factura recibida a una compra y control de número externo duplicado.
- ✅ Cálculo de bases, descuentos, impuestos y total de facturas recibidas.
- ✅ Abonos de proveedor con importes negativos y líneas parciales acumulables.
- ✅ Registro individual de pagos y estados UNPAID, PARTIALLY_PAID y PAID.
- ✅ Conciliación manual de pagos con referencia bancaria y cuenta.
- ✅ Metadatos y subida de justificantes privados con hash SHA-256.
- ✅ CSS del frontend dividido por responsabilidad.
- ✅ Responsive básico para administración y compras.
- ✅ Documentación interna de decisiones y endpoints.
- ✅ Navegación administrativa agrupada con desplegables hover/clic y cierre fuera del menú.
- ✅ Pantalla de configuración fiscal con alta y consulta de tipos impositivos.
- ✅ Preparación de series de facturación desde el panel.
- ✅ Consulta de series existentes y siguiente número correlativo.
- ✅ Descarga segura de justificantes mediante URL firmada temporal.
- ✅ Emisión de factura desde pedido servido y serie activa.
- ✅ Descarga de factura mediante endpoint server-side `GET /api/v1/invoices/{id}/pdf`.
- ✅ Plantilla fiscal server-side con OpenHTMLtoPDF/PDFBox, usando snapshots persistidos,
  desglose de IVA y referencia exacta a la factura original en rectificativas.
- ✅ Maquetación PDF basada en CSS compatible con el motor server-side, sin depender de `flex`,
  `grid` ni unidades no soportadas por OpenHTMLtoPDF.
- ✅ Prueba visual inicial del PDF de venta completada; el pie incluye el detalle de marca
  `Gracias por confiar en Majillo · Cada pedido cuenta.`.
- ✅ Respuestas de error de API normalizadas con código HTTP real y mensaje legible para el frontend.
- ✅ Rectificación parcial desde la interfaz con selección de cantidades por línea.
- ✅ Creación de abonos de proveedor desde la factura original con cantidades por línea.
- ✅ Creación de devoluciones desde pedidos servidos con cantidades y reposición por línea.
- ✅ Controles fiscales con estilos de tema compartidos.
- ✅ Recepción de compras con `ReceivePurchaseRequest`, sin validación directa de `Map`.

## Pendiente

### 🟥 Facturación y fiscalidad

- ❌ Validar el modelo fiscal definitivo conforme a la situación legal de Majillo con asesoría.
- ❌ Completar facturas de proveedor asociadas a compras.
- ✅ Base de factura de venta asociada a pedidos.
- ⚠️ Completar factura de venta con todos los documentos, estados y validaciones fiscales; el flujo de emisión y rectificación ya está disponible.
- ✅ Implementar bases imponibles, desglose de IVA y totales para las operaciones soportadas.
- ⚠️ Las exenciones y operaciones fiscales especiales requieren completar reglas y validación con
  asesoría antes de producción.
- ✅ Implementar series, numeración correlativa y prevención de duplicados en backend.
- ❌ Formalizar con asesoría los estados administrativos de anulaciones y abonos específicos.
- ✅ Añadir formulario de creación de devoluciones desde pedido servido; la recepción mantiene la actualización de stock separada.
- ✅ Generar PDF server-side desde administración con plantilla fiscal controlada.
- ✅ Revisar visualmente el PDF básico de venta y corregir su maquetación inicial.
- ⚠️ Validar con asesoría los requisitos fiscales definitivos antes de
  emitir documentos reales; OpenHTMLtoPDF no implica certificación legal ni envío a AEAT.
- ⏳ Bloquear la emisión cuando el perfil fiscal esté en `PREPARATION` o falten NIF/dirección del
  emisor. Se mantiene permitido para pruebas internas hasta preparar producción.
- ⏳ Incorporar la identidad visual definitiva, logo y una presentación más cuidada del documento.
- ⏳ Sustituir el pie provisional por la identidad visual definitiva, logo y posibles detalles
  comerciales, sin confundirlos con una firma electrónica cualificada ni alterar los requisitos fiscales.
- ✅ Las facturas emitidas quedan bloqueadas y las correcciones se realizan mediante rectificativas.
- ⚠️ La auditoría existe para cierres y acciones administrativas sensibles, pero falta ampliarla a
  todos los cambios fiscales, pagos, conciliaciones y devoluciones.

### 🟥 Proveedores y compras avanzadas

- ❌ Configurar el bucket privado de documentos en el entorno Supabase de despliegue.
- ❌ Ficha completa del proveedor con datos fiscales y bancarios.
- ❌ Histórico filtrable de compras por proveedor.
- ❌ Comparativa de ofertas, costes y condiciones.
- ❌ Devoluciones a proveedor.
- ✅ Adjuntar facturas y justificantes de proveedor.
- ❌ Adjuntar albaranes de proveedor.

### 🟥 Stock avanzado

- ❌ Inventarios físicos y conteos.
- ❌ Ajustes con motivo obligatorio y evidencias.
- ❌ Transferencias entre almacenes.
- ❌ Alertas de stock mínimo.
- ❌ Reservas y disponibilidad visibles por almacén.
- ❌ Historial avanzado de movimientos con filtros y exportación.

### 🟥 Ventas y clientes

- ❌ Completar ficha de cliente con datos fiscales y direcciones.
- ❌ Líneas de pedido con precios, descuentos e IVA histórico.
- ❌ Devoluciones y abonos.
- ❌ Códigos promocionales y reglas de descuento.
- ❌ Gestión de pagos y estados de cobro.

### 🟥 Web pública y tienda

- ❌ Landing pública definitiva de Majillo.
- ❌ Catálogo público optimizado.
- ❌ Contacto, presupuestos y solicitudes desde la web.
- ❌ Carrito y checkout cuando el negocio esté preparado.
- ❌ Dominios `majillo.com` y/o `majillo.es`.
- ❌ SEO, analítica, cookies y textos legales definitivos.

### 🟥 Usuarios, seguridad y operación

- ❌ Roles y permisos finos por módulo y acción.
- ❌ Auditoría consultable desde administración.
- ❌ Protección avanzada contra fuerza bruta y rate limiting.
- ❌ Gestión de documentos e imágenes con políticas definitivas.
- ❌ Despliegue de producción.
- ❌ Copias de seguridad y restauración probada.
- ❌ Observabilidad, alertas y logs de producción.
- ❌ Pipeline CI/CD.

### 🟥 Calidad y producto

- ❌ Pruebas de integración y contrato para los flujos principales.
- ❌ Revisión manual completa de escritorio y móvil.
- ⏳ Pruebas manuales del PDF rectificativo y de casos fiscales adicionales, incluyendo apertura
  del archivo y revisión visual.
- ❌ Identidad visual definitiva.
- ⏳ Diseño final del PDF fiscal con logo, identidad de Majillo y posibles elementos comerciales.
- ❌ Revisión legal y fiscal antes de emitir documentos reales.

## Orden recomendado para continuar

1. **Facturación y fiscalidad**, completando validaciones, auditoría y revisión legal.
2. **Pruebas de integración** de compras, stock, pedidos y facturación, incluido el PDF.
3. **Proveedores avanzados y documentos adjuntos**.
4. **Stock avanzado e inventarios físicos**.
5. **Pagos, descuentos y devoluciones**.
6. **Web pública y tienda**, cuando el backoffice sea estable.
7. **Producción, seguridad operativa y observabilidad**.
