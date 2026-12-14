# Resultados de las pruebas de Query Sales y Create Sale

Fecha de ejecución: 14/12/2026. Código probado: commit `6aafd1c` más la corrección de D1 en `QuerySales.xhtml`, todavía sin commit.

Entorno: copia del proyecto compilada con Maven y desplegada en un Tomcat 10.1.62 aparte (puerto 8081, JDK 17), con una base de datos ObjectDB vacía e `initialize="true"`. Las capturas se tomaron con Playwright y Chrome. La franja gris «[anotación] URL» la añade el script de captura; no forma parte de la aplicación.

Salvo que se indique otra cosa, los datos de Create Sale son: descripción «nueva, sin usar», estado Nuevo, precio 10, fecha 14/12/2026 y email `seller1@gmail.com`.

| Código | Entrada | Esperado | Obtenido | Resultado |
|---|---|---|---|---|
| J01 | Abrir `/MarketJSF/` | Pantalla inicial de consulta | Se muestra Query Sales | OK |
| J02 | Buscar con el campo vacío | Ventas iniciales | 8 ventas, todas con fecha 14/12/2026 | OK |
| J03 | Buscar «iphone» | Solo la venta del iPhone | «iphone 17», 400.0, 14/12/2026, Ane Gaztañaga | OK |
| J04 | Buscar «zzz» | Aviso de que no hay resultados | `No hay ofertas para "zzz"` | OK |
| J05 | Rellenar «camisa blanca», sin enviar | Formulario completo | Formulario completo | OK |
| J06 | Pulsar Crear venta | Venta creada | `Venta creada: camisa blanca` | OK |
| J07 | Buscar «camisa» | Una venta con fecha 14/12/2026 | Una venta con fecha 14/12/2026 | OK (D1 corregido) |
| J08 | Repetir la venta de J05 | Rechazo por duplicada | `ERROR, La oferta ya existe` | OK |
| J09 | «pantalon negro», fecha 13/12/2026 | Rechazo por fecha pasada | `ERROR, la fecha debe ser mayor que hoy` | OK en el rechazo; ver O1 |
| J10 | «pantalon negro», email `noexiste@x.com` | Rechazo por vendedor inexistente | `No existe ningun vendedor con el correo "noexiste@x.com"` | OK |
| J11a | «pantalon negro», precio 0 | Rechazo del precio | `El precio debe ser mayor que 0` | OK |
| J11b | «pantalon negro», precio «abc» | Rechazo del precio | `El precio debe ser un número` | OK |
| J12 | Enviar con los campos de texto vacíos | Un mensaje por campo obligatorio | Cinco mensajes: título, descripción, precio, fecha y email | OK |
| J13 | Buscar «camisa» tras los rechazos | Sigue habiendo una sola venta | Una sola venta, con fecha 14/12/2026 | OK |
| J14a | «bicicleta futura», fecha 15/12/2026 | Venta creada | `Venta creada: bicicleta futura` | OK |
| J14b | Buscar «bicicleta» | No aparece hasta su fecha | `No hay ofertas para "bicicleta"` | OK |
| J15 | Reiniciar con `initialize="false"` y buscar «camisa» | La venta sigue disponible | La venta sigue disponible, con fecha 14/12/2026 | OK |

## Defecto encontrado y corregido

**D1. La consulta mostraba la fecha con un día menos.** En la primera ejecución, la venta creada con fecha 14/12/2026 aparecía como 13/12/2026.

- Causa: en `QuerySales.xhtml`, `<f:convertDateTime pattern="dd/MM/yyyy" />` no indicaba zona horaria, y JSF usa GMT por defecto. Las 00:00 del 14/12 en España son las 23:00 del 13/12 en GMT.
- Corrección: `<f:convertDateTime pattern="dd/MM/yyyy" timeZone="Europe/Madrid" />`.
- Comprobación: se repitió toda la prueba con una base de datos nueva. La fecha esperada y la obtenida son 14/12/2026 en J07, J13 y J15.

## Observaciones

- **O1. Mensaje impreciso.** El texto dice «mayor que hoy», pero se acepta la fecha de hoy (J06). El mensaje procede de la lógica de negocio (`market.jar`).
- **O2. Posible conexión sin cerrar.** En J08 y J09, cuando `createSale` termina en excepción, la consola no muestra `DataAcess closed`. En las demás operaciones sí aparece. Indica que la conexión podría quedar abierta; no se ha comprobado en el código fuente.
- **O3. Configuración de la entrega.** J15 se hizo con `initialize="false"`. El proyecto tiene `initialize="true"`: al reiniciar con ese valor, la venta «camisa blanca» desaparece (`No hay ofertas para "camisa"`). Esta comprobación no tiene captura.

## Nota sobre las capturas

J02, J03, J07, J13, J15 y los dos archivos de consola son de la segunda ejecución, con D1 corregido. Las demás capturas son de la primera; en la segunda se obtuvieron los mismos mensajes.

En la primera ejecución, J05 se repitió después de J14b porque el calendario tapaba el formulario. Los datos son los mismos que se enviaron en J06, y en la repetición no se pulsó Crear venta.
