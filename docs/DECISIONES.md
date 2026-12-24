# Majillo - decisiones del proyecto

## Estado

Documento vivo del Sprint 0. Se actualizará cuando se valide cada decisión.

## Control de versiones

- Repositorio Git local inicializado en la raíz del proyecto.
- Rama principal: `main`.
- No se ha creado todavía ningún commit.
- El repositorio remoto se creará como privado cuando se confirme la cuenta u organización de destino.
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

- Java 25; verificado con JDK 25.0.2.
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

## Pendientes del Sprint 0

- Confirmar nombre de la base de datos y usuario local.
- Definir roles iniciales: administrador y usuario.
- Definir modelo de usuarios y sesiones.
- Diseñar entidades y relaciones iniciales.
- Definir ciclo de vida del stock.
- Definir contrato inicial de autenticación.
- Decidir almacenamiento de documentos e imágenes en local.
- Definir estrategia futura para Supabase Storage y despliegue.
- Definir identidad visual básica de Majillo.

## Primer administrador

- Se creará mediante configuración local controlada, sin registro público.
- Los datos identificativos se mantienen fuera de la documentación versionada.
- La contraseña será introducida localmente y nunca se compartirá por chat.
