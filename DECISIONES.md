# Majillo - decisiones del proyecto

## Estado

Documento vivo del proyecto. Se actualiza cuando se valida una decisión funcional o técnica.

## Control de versiones

- Repositorio Git local inicializado en la raíz del proyecto.
- Rama principal: `main`.
- El backend se mantiene en `main` y los cambios funcionales se publican mediante commits de checkpoint.
- La documentación de trabajo y la colección Postman permanecen fuera del repositorio mediante `.gitignore`.
- Todos los archivos Markdown de la raíz y de `docs/` son documentación interna local y no se publican en Git.
- Los secretos locales, artefactos de compilación y registros generados quedan fuera del control de versiones.

## Objetivo

Crear Majillo como una plataforma independiente para:

- Web pública de la marca.
- Gestión privada de clientes, catálogo, costes, presupuestos, pedidos, stock, pagos y facturación.

No se mezclará código ni base de datos con Plantillero DTF Studio.

## Arquitectura inicial acordada

```text
React + Vite + TypeScript
              |
              v
Spring Boot REST API
              |
              v
PostgreSQL local / PostgreSQL gestionado
```

- El frontend no accederá directamente a datos sensibles.
- La API centralizará autenticación, autorización y reglas de negocio.
- La API se versionará desde el principio, inicialmente bajo `/api/v1`.
- La web pública y el panel privado tendrán layouts y permisos separados.

## Tecnologías base

- Java 21.
- Spring Boot 4.2.1; el proyecto compila correctamente.
- Spring Security.
- PostgreSQL.
- Flyway para migraciones.
- React, Vite y TypeScript.
- OpenAPI para documentar el contrato de la API.
- Docker para el entorno local.

Las versiones exactas se fijarán en los archivos de build al crear el proyecto y se validarán compilando.

## Base de datos local

- Se aprovechará el entorno PostgreSQL existente, sin reutilizar tablas del otro proyecto.
- Majillo tiene una base de datos independiente llamada `majillo`.
- Majillo usa un usuario técnico independiente llamado `majillo_app`.
- La conexión local se verifica contra PostgreSQL 17 en `localhost:5432`.
- Las migraciones serán la única fuente versionada de creación y modificación del esquema.
- Hibernate no creará ni actualizará tablas automáticamente; se usará validación contra Flyway.
- Las credenciales locales estarán fuera del código y de Git.
- No se copiarán credenciales ni secretos de `club-oropesa`.

## Seguridad mínima obligatoria

- Contraseñas almacenadas únicamente con un algoritmo adaptativo seguro.
- Se usará Argon2id para las contraseñas.
- Se usará un access token de vida corta y refresh token rotatorio en cookie HttpOnly.
- Los refresh tokens se almacenarán únicamente como hash y podrán revocarse.
- Tokens con expiración corta, rotación y revocación o invalidación controlada.
- Autorización por roles y permisos en backend, nunca solo en frontend.
- Validación de entrada y respuestas de error uniformes.
- CORS limitado a orígenes configurados.
- En local se permiten `http://localhost:5173` y `http://127.0.0.1:5173`; en otros entornos se configura `MAJILLO_ALLOWED_ORIGINS` sin usar comodines.
- Las imágenes de producto se almacenan en Supabase Storage y solo sus metadatos se guardan en PostgreSQL.
- El backend sube y elimina imágenes usando la service-role key, que solo puede existir en la configuración local/servidor y nunca en el frontend.
- El bucket inicial será `product-images`; deberá ser público para que el futuro catálogo pueda mostrar sus URLs públicas, mientras que las operaciones de escritura permanecen protegidas por el backend.
- Protección contra fuerza bruta en autenticación.
- Secretos mediante variables de entorno o gestor de secretos.
- Auditoría de acciones sensibles.
- Logs sin contraseñas, tokens ni datos innecesarios.
- HTTPS obligatorio fuera del entorno local.
- Pruebas específicas para autenticación, autorización y acceso indebido.

## Web pública inicial

Se creará la estructura definitiva de rutas, aunque el contenido inicial sea reducido:

- Inicio.
- Servicios.
- Catálogo.
- Presupuestos.
- Galería.
- Sobre Majillo.
- Contacto.
- Preguntas frecuentes.
- Privacidad, cookies y aviso legal.

Inicialmente será una landing informativa, no una tienda online.

## Panel privado inicial

La navegación se preparará para:

- Dashboard.
- Clientes.
- Catálogo.
- Proveedores.
- Costes.
- Presupuestos.
- Pedidos.
- Stock.
- Compras.
- Pagos.
- Facturación.
- Documentos.
- Configuración.
- Usuarios y permisos.

Las pantallas podrán empezar vacías, pero tendrán estados reales de carga, error y ausencia de datos. No se usarán datos falsos permanentes.

El panel será responsive y mobile-first. Las operaciones de catálogo, stock, compras y pedidos deberán poder realizarse cómodamente desde un teléfono, con tablas adaptadas a tarjetas y controles táctiles.

## Estado actual del backend

- Autenticación JWT con access token corto y refresh token rotatorio en cookie HttpOnly.
- El login por email y contraseña usa la cuenta administradora de bootstrap configurada localmente.
- Google OAuth valida el ID token, reutiliza el usuario por email y crea cuentas nuevas con rol `USER`.
- Una cuenta Google puede ser administradora si su email coincide con `MAJILLO_BOOTSTRAP_ADMIN_EMAIL`; el bootstrap asigna `ADMIN` también si ese usuario ya existía.
- Google nunca asigna `ADMIN` por sí solo a una cuenta cuyo email no esté configurado como administrador.
- En local, los secretos se mantienen en `config/majillo.local.properties`, fuera de Git, y Spring Boot los carga mediante `spring.config.additional-location`.
- IntelliJ debe pasar `--spring.profiles.active=local --spring.config.additional-location=optional:file:../../config/majillo.local.properties` como argumentos del programa cuando el directorio de trabajo sea `backend/majillo-backend`.
- Catálogo normalizado: productos, variantes, tallas, colores, categorías y marcas.
- Ofertas por proveedor con SKU, coste y moneda propios.
- Los almacenes representan ubicaciones físicas controladas por Majillo
  (almacén propio, taller, oficina o futura ubicación logística), no proveedores.
  Los proveedores se gestionan como partners independientes y sus ofertas se vinculan
  a las variantes de producto.
- Stock físico y movimientos auditables por almacén y variante.
- Compras con flujo `DRAFT -> ORDERED -> PARTIALLY_RECEIVED -> RECEIVED`; cada recepción
  actualiza únicamente las unidades realmente recibidas y aumenta el stock de forma incremental.
- Pedidos con flujo `DRAFT -> CONFIRMED -> FULFILLED` o `CANCELLED`.
- Confirmar un pedido reserva stock; despacharlo descuenta stock físico y consume la reserva.
- Cancelar un pedido libera las reservas activas.
- Presupuestos convertibles en pedidos.
- IVA configurable, series de facturación y emisión de facturas base.
- La fundación fiscal se prepara para España peninsular/Baleares, Canarias, operaciones
  intracomunitarias y exportaciones fuera de la UE. El territorio, régimen y tipo de impuesto
  se configuran por datos, no por constantes del código.
- La configuración inicial de empresa se crea como perfil provisional editable de Majillo. El
  perfil permanece en modo `PREPARATION` hasta completar los datos reales del empresario y validar
  la emisión con asesoría.
- El sistema se orientará a cumplir los requisitos de SIF/VERI*FACTU, incluyendo trazabilidad,
  eventos y registros preparados para hash, pero no realizará envíos reales a la AEAT durante esta
  fase.
- La emisión fiscal real se separará de la preparación comercial. Presupuestos, proformas, pedidos
  y albaranes no se tratarán como facturas fiscales.
- Una factura conserva snapshots propios del emisor, destinatario, territorio, fecha de operación,
  moneda, líneas, bases, descuentos, impuestos y total. Los cambios posteriores en clientes,
  productos, precios o IVA no alteran una factura ya emitida.
- Las facturas emitidas no se editan ni se borran. Las correcciones futuras se realizarán mediante
  documentos rectificativos enlazados a la factura original.
- La primera rectificativa implementada es de diferencias: crea una nueva factura rectificativa
  con serie propia, motivo obligatorio, referencia a la factura original e importes inversos.
  La factura original conserva su estado y contenido.
- Las rectificaciones admiten selección de líneas y cantidades parciales. Cada línea rectificativa
  conserva la referencia a la línea fiscal original para impedir superar acumulativamente la
  cantidad facturada. Se admiten los modos DIFFERENCE, PARTIAL y RETURN, además de una referencia
  opcional de devolución; el ajuste de stock seguirá siendo un proceso separado del documento fiscal.
- Las devoluciones de clientes son documentos operativos independientes. Se registran contra un
  pedido servido con líneas, cantidades y una decisión explícita de reponer stock. Al recibir una
  devolución, solo las líneas marcadas para reposición generan movimientos positivos de inventario;
  la rectificación fiscal se crea de forma separada y justificable.
- Las facturas recibidas de proveedores tienen un modelo separado de las facturas emitidas por
  Majillo. Conservan un snapshot del proveedor, número externo, fechas, compra asociada,
  líneas, bases, impuestos y total. Una factura recibida registrada no se edita ni se borra;
  futuras correcciones se modelarán mediante abonos o rectificaciones del proveedor.
- Los abonos de proveedor se representan como nuevas facturas recibidas de tipo CREDIT_NOTE,
  enlazadas al documento original, con importes negativos, motivo obligatorio y líneas parciales.
  Los pagos se registran como movimientos independientes, actualizan el saldo acumulado y no
  modifican el snapshot ni eliminan el histórico de la factura.
- La conciliación bancaria no se considera un pago nuevo: es una marca auditable sobre un pago
  existente, con referencia de operación, cuenta bancaria, fecha y notas. No se conectará todavía
  a un banco de forma automática.
- Los movimientos de inventario incorporan el coste unitario cuando proceden de una recepción de
  compra. Los despachos calculan el coste de mercancía vendida a partir del coste medio de entradas
  trazables; los movimientos históricos sin coste no se convierten silenciosamente en cero y se
  muestran como pendientes de regularización.
- Los cierres fiscales son fotografías inmutables de un intervalo. No se sobrescriben ni se cierran
  dos veces con las mismas fechas. Las acciones sensibles se registran en una auditoría con actor,
  fecha, entidad, acción y detalle, como paso previo a sustituir borrados administrativos por
  anulaciones auditables.
- Los justificantes de factura y pago se almacenan en Supabase Storage privado, nunca como datos
  binarios en PostgreSQL. Se guarda la ruta, nombre, MIME, tamaño y hash SHA-256 para verificar
  integridad; el bucket se configura mediante `SUPABASE_SUPPLIER_DOCUMENTS_BUCKET`.
- La asignación de números de serie se realiza dentro de una transacción con bloqueo de la serie
  para evitar duplicados cuando haya emisiones concurrentes.
- OpenAPI es el contrato fuente de la API versionada bajo `/api/v1`.
- El backend Java se formatea de manera uniforme con Google Java Format.
- Los imports Java son explícitos; no se permiten imports wildcard.
- Lombok se usa para reducir código repetitivo sin exponer setters indiscriminados.
  Los mutadores que representan reglas de negocio permanecen como métodos de dominio.
- La suite de pruebas del backend se valida con JDK 21 mediante `mvnw clean test`.
- La navegación administrativa se organiza en grupos desplegables de Catálogo, Operaciones,
  Facturación y Datos maestros. Los grupos se abren con hover o clic y se cierran al seleccionar
  una ruta, hacer clic fuera o pulsar Escape.
- La configuración fiscal se administra desde el frontend mediante los endpoints existentes de
  tipos impositivos y series; se mantiene la validación definitiva y la emisión real fuera de
  esta fase hasta completar la revisión con asesoría.
- La pantalla de facturas emitidas descarga el PDF desde `GET /api/v1/invoices/{id}/pdf`.
  La factura se genera server-side con OpenHTMLtoPDF/PDFBox desde una plantilla controlada,
  usando únicamente datos fiscales persistidos y textos escapados, sin aceptar HTML arbitrario
  del frontend. Las rectificativas muestran el número exacto de la factura original y su motivo.
  Este documento formal no implica envío a AEAT ni certifica por sí solo el cumplimiento legal
  definitivo; antes de emitir oficialmente se revisarán requisitos SIF/VERI*FACTU con asesoría.
- El listado de facturas se carga con sus líneas fiscales dentro de la consulta y no serializa
  relaciones internas lazy como el pedido o la serie; así se evita exponer el grafo comercial
  completo y se mantiene estable la respuesta JSON.
- Las respuestas de emisión y rectificación recargan la factura con líneas y serie inicializadas
  antes de serializarse; las entidades JPA no se devuelven directamente con relaciones lazy sin
  preparar.
- Los precios introducidos en pedidos se interpretan como importes unitarios sin IVA. La interfaz
  muestra la base, el IVA y el total antes de guardar para evitar confundir precio de venta con
  total fiscal. El panel fiscal calcula por defecto el trimestre natural actual, pero sus importes
  son una estimación de gestión y no una liquidación oficial.
- Los gastos operativos se registran como documentos administrativos separados, con base, IVA,
  total y marca de deducibilidad. El panel fiscal los utiliza para estimar el IVA y el resultado,
  pero la deducibilidad final requiere conservar la factura y validarla según el criterio fiscal
  aplicable.
- Los documentos privados se descargan únicamente mediante URLs firmadas de Supabase con
  expiración corta; el frontend nunca recibe la service-role key ni una ruta utilizable de forma
  permanente.
- El PDF fiscal traduce los códigos internos de territorio a etiquetas legibles. Cuando el snapshot
  no contiene NIF o dirección del emisor, muestra un aviso de perfil fiscal provisional en lugar de
  ocultar la carencia; esos datos deben completarse antes de utilizar el documento oficialmente.
- La plantilla PDF utiliza únicamente CSS compatible con el motor server-side (modelo de cajas y
  tablas), no `flex`, `grid`, `gap` o unidades `fr` propias del navegador. La identidad visual,
  logo y cualquier firma o detalle comercial se incorporarán en una iteración posterior sin
  presentarlos como firma electrónica cualificada.
- El PDF incluye temporalmente el mensaje de marca `Gracias por confiar en Majillo · Cada pedido
  cuenta.` en el pie. Se sustituirá o integrará con la identidad visual definitiva cuando estén
  disponibles el logo, tipografías y colores de marca.

## Referencia revisada

`club-oropesa` aporta ideas reutilizables:

- Organización frontend/backend separada.
- Spring Boot con Java 25.
- PostgreSQL en Docker.
- Flyway.
- OpenAPI.
- API REST versionada.
- React con Vite y Tailwind.

No se copiarán automáticamente sus decisiones de seguridad, configuración ni modelo de datos. Se revisarán y adaptarán a Majillo.

## Pendientes posteriores

- Completar roles y permisos finos.
- Completar la facturación fiscal conforme a los requisitos legales aplicables y validarla con
  asesoría antes de producción.
- Añadir pagos, tienda pública y promociones cuando el negocio esté preparado.
- Definir almacenamiento de imágenes y documentos.
- Definir despliegue, copias de seguridad y observabilidad.
- Definir identidad visual definitiva de Majillo.

## Primer administrador

- Se creará mediante configuración local controlada, sin registro público.
- Los datos identificativos se mantienen fuera de la documentación versionada.
- La contraseña será introducida localmente y nunca se compartirá por chat.
- Para usar también Google como acceso administrativo, `MAJILLO_BOOTSTRAP_ADMIN_EMAIL` debe ser exactamente el mismo email verificado de la cuenta Google administradora.
- El inicio de sesión con email y el inicio de sesión con Google son dos métodos de autenticación distintos, pero convergen en el mismo usuario Majillo cuando utilizan el mismo email normalizado.

## Estado actual del frontend

- La web pública y el login usan layouts separados del área privada.
- El login está centrado en una tarjeta única responsive con email, contraseña y Google.
- El panel administrativo exige sesión válida y rol `ADMIN` tanto en frontend como en backend.
- El dashboard ya consume los endpoints reales de productos, pedidos, compras y almacenes.
- Catálogo dispone de creación de productos y subida de imágenes a Supabase Storage.
- Productos dispone de ficha de gestión con clasificación, proveedor principal, coste sin IVA,
  precio base, IVA, stock mínimo, notas, imágenes, edición, activación/desactivación y filtros.
- Catálogo es una vista visual separada de los productos activos; no sustituye la pantalla
  interna de gestión de Productos.
- Stock dispone de consulta por almacén y variante, ajustes de cantidad, creación de almacenes
  y consulta de movimientos auditables.
- Compras dispone de creación, selección de ofertas de proveedor, transición
  `DRAFT -> ORDERED -> PARTIALLY_RECEIVED -> RECEIVED` y recepción ajustable por cantidades.
- Pedidos dispone de creación, líneas, confirmación con reserva de stock, cancelación y despacho
  con descuento físico y consumo de reservas.
- Las pantallas administrativas mantienen estados de carga, error y ausencia de datos y consumen
  exclusivamente los endpoints reales de la API.

## Decisiones actuales de productos, variantes e imágenes

- El producto base representa la identidad comercial: nombre, referencia, categoría, marca y
  descripción.
- Una variante representa una combinación vendible de talla y color. El SKU identifica la
  variante y no debe confundirse con la talla, el color o el nombre del producto.
- El precio, IVA, proveedor informativo, almacén predeterminado y stock mínimo pertenecen a la
  variante. Cambiar el nombre o la referencia crea un producto distinto; cambiar talla o color
  crea una variante del mismo producto.
- El stock real pertenece a una variante y a un almacén. El stock mínimo solo sirve para alertas
  y no sustituye a la existencia física. Las entradas y salidas posteriores se registran mediante
  movimientos auditables.
- Las variantes nuevas pueden quitarse del formulario antes de guardar. Las variantes ya guardadas
  no se eliminan físicamente desde el formulario: se desactivan para conservar histórico, stock y
  trazabilidad.
- Compras se mantiene como módulo independiente de Stock. Compras registra proveedor, almacén de
  destino, líneas, cantidades, costes y estado; Stock refleja posteriormente los movimientos que
  genera la recepción.
- El flujo de compras es `DRAFT -> ORDERED -> PARTIALLY_RECEIVED -> RECEIVED`. Cada recepción
  permite indicar las unidades recibidas por línea, actualiza las existencias por diferencia y crea
  movimientos auditables con referencia a la compra. Una recepción ya marcada como completa puede
  corregirse para reflejar faltantes, ajustando el stock y conservando la trazabilidad.
- La recepción se transporta mediante `ReceivePurchaseRequest` con un campo opcional
  `quantities`, evitando validar directamente un `Map` en el contrato OpenAPI.
- La emisión de facturas se realiza desde un pedido servido y una serie fiscal activa. La vista
  administrativa permite imprimir el detalle mediante el diálogo del navegador y guardarlo como PDF.
- El coste de compra se conserva como dato de adquisición. El tratamiento fiscal del IVA de
  compras no se calcula todavía en este módulo: se abordará junto con facturación, series fiscales
  y requisitos legales.
- Las líneas de compra no obligan a tener una oferta de proveedor previamente registrada. Una
  línea puede referenciar una variante del catálogo o ser un artículo libre.
- Las líneas libres distinguen entre uso interno y nuevo artículo para catálogo. El uso interno se
  registra en la compra, pero no incrementa stock vendible. Un nuevo artículo puede iniciar la
  creación de una ficha de producto con el nombre y la referencia de proveedor precargados.
- `supplier_offers` queda reservado para la futura comparación de precios y condiciones; no es un
  requisito para registrar una compra real.
- El proveedor mostrado en la variante es referencial. La comparación de costes y condiciones de
  distintos proveedores se realizará mediante ofertas de proveedor en una sección independiente.
- Las imágenes se seleccionan desde cada fila de variante para permitir preparar un producto con
  muchas variantes en una sola operación. En persistencia se asocian al producto y, cuando
  procede, al color para que puedan reutilizarse entre tallas del mismo color.
- Si varias variantes comparten color y archivo, el frontend evita subir duplicados durante el
  guardado. El detalle del producto muestra la miniatura correspondiente junto a cada variante.

## Responsive y detalle de producto

- Los formularios y el detalle de producto deben ser utilizables en escritorio y móvil.
- En escritorio, las variantes del detalle se distribuyen en dos columnas para aprovechar el
  ancho disponible; en móvil pasan a una sola columna.
- El popup de detalle tiene una altura limitada al viewport. La lista de variantes dispone de
  scroll interno, mientras que el fondo queda bloqueado y la cabecera y las acciones permanecen
  accesibles.
- Las etiquetas del detalle deben identificar explícitamente SKU, talla, color, precio, stock
  real, stock mínimo, almacén y proveedor.
- **Devoluciones desde administración**: solo se pueden iniciar sobre pedidos `FULFILLED`. La interfaz carga sus líneas mediante `GET /orders/{id}/items`, limita la cantidad devuelta a la vendida y conserva por línea la decisión de reponer stock; la recepción sigue siendo un paso separado.
