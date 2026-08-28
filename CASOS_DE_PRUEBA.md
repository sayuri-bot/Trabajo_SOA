# Casos de prueba — Microservicios (vía Swagger UI)

Guía de casos de prueba manuales para verificar cada microservicio usando su Swagger UI. Incluye happy paths, validaciones y casos de negocio, y un flujo integrador para comprobar que `OrderMS` está correctamente vinculado a `CustomerMS`, `ProductMS` y `NotificationMS`.

## Antes de empezar

1. Levanta los servicios **en este orden** (OrderMS depende de que los otros tres respondan):
   `ProductMS` (8081) → `CustomerMS` (8082) → `NotificationMS` (8084) → `OrderMS` (8083)
   Desde cada carpeta: `.\mvnw.cmd spring-boot:run` (o `mvn spring-boot:run` si tienes Maven instalado globalmente).
2. Swagger UI de cada servicio:
   - ProductMS: http://localhost:8081/swagger-ui.html
   - CustomerMS: http://localhost:8082/swagger-ui.html
   - OrderMS: http://localhost:8083/swagger-ui.html
   - NotificationMS: http://localhost:8084/swagger-ui.html
3. Consola H2 de cada servicio (BD en memoria, se recrea en cada arranque): `http://localhost:<puerto>/h2-console` con JDBC URL `jdbc:h2:mem:<nombre>db` (`productdb`, `customerdb`, `orderdb`), usuario `sa`, sin password.
4. `NotificationMS` necesita las variables de entorno `MAIL_USERNAME` y `MAIL_APP_PASSWORD` para enviar correos reales. Sin ellas, el envío fallará con `502` — esto es esperado y **no** es un error del sistema (ver caso NOT-01).
5. `ProductMS` siembra automáticamente 10 categorías (id 1-10) y 10 marcas (id 1-10) vía `data.sql` en cada arranque, pero **no** siembra productos — hay que crearlos con los casos de PROD abajo antes de probar OrderMS.

---

## 1. ProductMS (puerto 8081)

### PROD-01 — Listar categorías y marcas sembradas (happy path)
- `GET /api/v1/categories` → `200`, 10 elementos (id 1 = "Procesadores", etc.)
- `GET /api/v1/brands` → `200`, 10 elementos (id 1 = "Intel", id 2 = "AMD", etc.)

### PROD-02 — Crear producto válido (happy path)
`POST /api/v1/products`
```json
{
  "sku": "123456789012",
  "name": "Procesador Ryzen 5",
  "description": "CPU AMD Ryzen 5 5600X",
  "categoryId": 1,
  "brandId": 2,
  "model": "5600X",
  "price": 850.50,
  "stock": 10,
  "warrantyMonths": 36,
  "active": true
}
```
Esperado: `201`, respuesta incluye `displayName` ("AMD 5600X — Procesador Ryzen 5"), `priceWithTax` (price × 1.18) y `available: true`. Anota el `id` devuelto — se usa en los casos de OrderMS.

### PROD-03 — SKU duplicado
Repite exactamente el mismo `POST` de PROD-02.
Esperado: `409 Conflict` (`DuplicateResourceException`).

### PROD-04 — Validaciones de formato
`POST /api/v1/products` con:
```json
{
  "sku": "123",
  "name": "A",
  "categoryId": null,
  "brandId": null,
  "model": "",
  "price": -5,
  "stock": -1,
  "warrantyMonths": 200,
  "active": null
}
```
Esperado: `400 Bad Request` con un `errors` map listando cada campo inválido (`sku` debe tener 12 dígitos, `name` mínimo 2 caracteres, `categoryId`/`brandId` obligatorios, `price` debe ser mayor a 0, `stock` no negativo, `warrantyMonths` máx. 120, `active` obligatorio).

### PROD-05 — Producto/categoría/marca inexistente
- `GET /api/v1/products/99999` → `404`
- `POST /api/v1/products` con `categoryId: 99999` (categoría inexistente) → verifica cómo responde el servicio (según la implementación, puede ser `404` si valida existencia, o error de integridad).

### PROD-06 — JSON malformado (regresión del fix aplicado)
`POST /api/v1/products` con un valor de enum/tipo inválido, por ejemplo `"price": "no-es-un-numero"`.
Esperado: `400 Bad Request` con mensaje `"El cuerpo de la petición es inválido o está mal formado"` (antes del fix devolvía `500`).

### PROD-07 — Producto inactivo / sin stock
Crea un segundo producto con `"active": false` o `"stock": 0`. Luego:
`GET /api/v1/products/active` → no debe incluirlo.
Consulta el producto por `GET /api/v1/products/{id}` y confirma `available: false`.

### PROD-08 — Actualizar y eliminar
- `PUT /api/v1/products/{id}` cambiando `price` y `stock` → `200`, valores actualizados.
- `DELETE /api/v1/products/{id}` → `204`. Luego `GET /api/v1/products/{id}` → `404`.

---

## 2. CustomerMS (puerto 8082)

### CUST-01 — Crear cliente válido (happy path)
`POST /api/v1/customers`
```json
{
  "documentType": "DNI",
  "documentNumber": "12345678",
  "customerType": "NATURAL",
  "firstName": "Juan",
  "lastName": "Perez",
  "email": "juan.perez@example.com",
  "phone": "999999999",
  "deliveryAddress": "Av. Siempre Viva 123",
  "active": true
}
```
Esperado: `201`, respuesta con `displayName: "Juan Perez"` y `documentDisplay: "DNI: 12345678"`. Anota el `id`.

### CUST-02 — Cliente jurídico
```json
{
  "documentType": "RUC",
  "documentNumber": "20123456789",
  "customerType": "JURIDICO",
  "companyName": "Distribuidora ACME S.A.C.",
  "email": "ventas@acme.com",
  "phone": "987654321",
  "deliveryAddress": "Jr. Comercio 456",
  "active": true
}
```
Esperado: `201`.

### CUST-03 — Documento duplicado
Repite el `POST` de CUST-01 con el mismo `documentNumber`.
Esperado: `409 Conflict`.

### CUST-04 — Validaciones de formato
```json
{
  "documentType": null,
  "documentNumber": "abc",
  "customerType": null,
  "email": "no-es-un-email",
  "phone": "abc123",
  "deliveryAddress": "1",
  "active": null
}
```
Esperado: `400` con errores para cada campo (`documentNumber` 8-15 caracteres mayúsculas/dígitos, `email` formato inválido, `phone` 7-15 dígitos, `deliveryAddress` mínimo 5 caracteres, campos `@NotNull` obligatorios).

### CUST-05 — Enum inválido (regresión del fix aplicado)
`POST /api/v1/customers` con `"customerType": "REGULAR"` (valor que no existe, solo `NATURAL`/`JURIDICO` son válidos).
Esperado: `400 Bad Request` (antes del fix devolvía `500`).

### CUST-06 — Búsquedas y filtros
- `GET /api/v1/customers/document/12345678` → `200`, el cliente de CUST-01.
- `GET /api/v1/customers/type/NATURAL` → incluye al cliente de CUST-01.
- `GET /api/v1/customers/active` → incluye clientes activos.
- `GET /api/v1/customers/check-document?documentNumber=12345678` → `true`.
- `GET /api/v1/customers/check-email?email=noexiste@x.com` → `false`.

### CUST-07 — Cliente inexistente
`GET /api/v1/customers/99999` → `404`.

### CUST-08 — Actualizar y eliminar
- `PUT /api/v1/customers/{id}` cambiando `deliveryAddress` → `200`.
- `DELETE /api/v1/customers/{id}` → `204`. Luego `GET` → `404`.
  ⚠️ No elimines el cliente que vayas a usar en las pruebas de OrderMS (sección 3).

---

## 3. NotificationMS (puerto 8084)

### NOT-01 — Envío simple sin credenciales SMTP configuradas (esperado en entorno local)
`POST /api/emails/simple`
```json
{
  "to": "prueba@example.com",
  "subject": "Correo de prueba",
  "body": "<p>Hola, esto es una prueba.</p>"
}
```
Si `MAIL_USERNAME`/`MAIL_APP_PASSWORD` **no** están configurados: esperado `502 Bad Gateway` con `{"success": false, "message": "No se pudo enviar el correo a prueba@example.com"}`. Esto confirma que `EmailServiceImpl` propaga el fallo SMTP correctamente.
Si las credenciales **sí** están configuradas: esperado `200` y el correo llega de verdad a la bandeja de `to`.

### NOT-02 — Envío con copia (CC)
`POST /api/emails/cc`
```json
{
  "to": "prueba@example.com",
  "cc": ["copia1@example.com", "copia2@example.com"],
  "subject": "Correo con copia",
  "body": "<p>Prueba de CC.</p>"
}
```
Esperado: mismo comportamiento que NOT-01 según credenciales (`200` o `502`).

### NOT-03 — Validaciones
`POST /api/emails/simple` con:
```json
{ "to": "no-es-email", "subject": "", "body": "" }
```
Esperado: `400 Bad Request` (violaciones de `@Email`/`@NotBlank`).

`POST /api/emails/cc` con `"cc": []` (lista vacía) → `400` (`@NotEmpty`).

### NOT-04 — Envío con adjunto
`POST /api/emails/attachment` (multipart/form-data) con campos `to`, `subject`, `body` y un archivo cualquiera en `attachment`.
Esperado: mismo comportamiento que NOT-01 según credenciales SMTP.

---

## 4. OrderMS (puerto 8083) — orquestación entre servicios

> Requiere que ProductMS y CustomerMS estén arriba y con datos (usa los `id` obtenidos en PROD-02 y CUST-01). Requiere NotificationMS arriba para probar el vínculo de notificación (aunque OrderMS no falla si NotificationMS está caído — ver ORD-08).

### ORD-01 — Crear orden válida (happy path + vínculo con NotificationMS)
`POST /api/v1/orders`
```json
{
  "customerId": 1,
  "notes": "Pedido de prueba",
  "details": [
    { "productId": 1, "quantity": 2 }
  ]
}
```
Esperado: `201`, con `orderNumber` generado (`ORD-YYYYMMDD-XXXXXXXX`), `status: "PENDIENTE"`, `totalAmount` = precio unitario × cantidad, y snapshot de `customerName`/`deliveryAddress`/`productName`/`productSku` copiado desde CustomerMS/ProductMS en el momento de la orden.

**Para verificar el vínculo con NotificationMS:** revisa el log de consola de OrderMS — debe aparecer `Notificando a NotificationMS: POST http://localhost:8084/api/emails/simple (to=...)`. Si NotificationMS no tiene credenciales SMTP, verás además `No se pudo enviar la notificación por correo a ...` como `WARN`, pero la orden **sigue creada** (`201`), confirmando que el fallo de notificación no bloquea el flujo.

### ORD-02 — Cliente inexistente
`POST /api/v1/orders` con `"customerId": 99999`.
Esperado: `404`, mensaje `"No se encontró el cliente con ID: 99999 en CustomerMS"`.

### ORD-03 — Producto inexistente
`POST /api/v1/orders` con `"customerId": 1, "details":[{"productId": 99999, "quantity": 1}]`.
Esperado: `404`, mensaje `"No se encontró el producto con ID: 99999 en ProductMS"`.

### ORD-04 — Stock insuficiente
`POST /api/v1/orders` con una `quantity` mayor al `stock` disponible del producto (por ejemplo `9999`).
Esperado: `400`, mensaje `"Stock insuficiente para '<producto>'. Disponible: X, solicitado: 9999"`.

### ORD-05 — Cliente o producto inactivo
Crea/edita un cliente con `active: false` o un producto con `active: false` (o `stock: 0`) y úsalo en una nueva orden.
Esperado: `400`, mensaje `"El cliente '<nombre>' no está activo"` o `"El producto '<nombre>' no está disponible para la venta"`.

### ORD-06 — Validaciones de payload
`POST /api/v1/orders` con:
```json
{ "customerId": null, "details": [] }
```
Esperado: `400` (`customerId` obligatorio, `details` no puede estar vacío — `@NotEmpty`).

### ORD-07 — JSON malformado (regresión del fix aplicado)
`POST /api/v1/orders` con un tipo inválido, por ejemplo `"customerId": "abc"`.
Esperado: `400 Bad Request` (antes del fix devolvía `500`).

### ORD-08 — NotificationMS caído (llamada no crítica)
Apaga NotificationMS y repite ORD-01.
Esperado: la orden se crea igual (`201`); en el log de OrderMS aparece el `WARN` de fallo de notificación, pero **no** hay excepción propagada ni error HTTP.

### ORD-09 — CustomerMS o ProductMS caído (llamada crítica)
Apaga CustomerMS (o ProductMS) y repite ORD-01.
Esperado: `503 Service Unavailable`, mensaje `"CustomerMS no está disponible. Intente más tarde."` (o el equivalente de ProductMS). A diferencia de NotificationMS, esta sí bloquea la creación de la orden.

### ORD-10 — Cambiar estado de una orden (dispara segunda notificación)
`PATCH /api/v1/orders/{id}/status?status=CONFIRMADO`
Esperado: `200`, `status` actualizado. Revisa de nuevo el log de OrderMS: debe dispararse otra llamada a NotificationMS (`Actualización de tu pedido ...`).
Estados válidos: `PENDIENTE`, `CONFIRMADO`, `EN_PROCESO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`.

### ORD-11 — Transición de estado inválida
Lleva una orden a `ENTREGADO` o `CANCELADO` y luego intenta otro `PATCH .../status`.
Esperado: `400`, mensaje `"No se puede cambiar el estado de una orden ENTREGADO"` (o `CANCELADO`).

### ORD-12 — Eliminar orden
- Con una orden en `PENDIENTE`: `DELETE /api/v1/orders/{id}` → `204`.
- Con una orden en cualquier otro estado: `DELETE /api/v1/orders/{id}` → `400`, mensaje `"Solo se pueden eliminar órdenes en estado PENDIENTE"`.

### ORD-13 — Consultas y filtros
- `GET /api/v1/orders` → lista todas.
- `GET /api/v1/orders/number/{orderNumber}` → `200`.
- `GET /api/v1/orders/customer/{customerId}` → órdenes del cliente.
- `GET /api/v1/orders/status/PENDIENTE` → filtra por estado.

---

## 5. Checklist rápido de verificación

| # | Caso | Resultado esperado |
|---|------|---------------------|
| 1 | Crear producto, cliente y orden (happy path) | `201` en los tres, total calculado correctamente |
| 2 | Log de OrderMS tras crear una orden | Aparece llamada `POST .../api/emails/simple` a NotificationMS |
| 3 | Orden con cliente/producto inexistente | `404` |
| 4 | Orden con stock insuficiente | `400` |
| 5 | Apagar NotificationMS y crear orden | Orden se crea igual (`201`), solo `WARN` en log |
| 6 | Apagar CustomerMS/ProductMS y crear orden | `503 Service Unavailable` |
| 7 | JSON malformado en cualquiera de los 3 servicios con GlobalExceptionHandler | `400` (no `500`) |
| 8 | Transición de estado inválida / eliminar orden no-PENDIENTE | `400` |
