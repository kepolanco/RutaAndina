# RutaAndina - Examen final POO (DSY1102)

Integrantes: Kevin Polanco y Blanca Mancilla

Aplicación de escritorio para la **Agencia de turismo RutaAndina**, que ofrece tours de trekking y tours
gastronómicos. Permite registrar los pasajeros y sus reservas, seguir el estado de cada reserva y calcular
el precio total de cada tour.

**Variante asignada:** R1 (Avance de estado) + I4 (Indicadores permanentes).

## Tecnologías

- Java 21
- JavaFX 21 (FXML)
- MySQL 8 con JDBC (mysql-connector-j 9.5.0)
- Maven

## Cómo ejecutar

1. Ejecutar el script `scripts/rutaandina_mysql.sql` en MySQL Workbench. Crea la base de datos
   `rutaandina`, sus tablas y datos de prueba.
2. Revisar el usuario y la clave de MySQL en `bbdd/ConexionBD.java`.
3. (Opcional) Ejecutar `bbdd/PruebaConexion` para comprobar la conexión.
4. Ejecutar la clase `Launcher` desde IntelliJ, o desde la terminal: `./mvnw clean javafx:run`.
5. Usar el menú **Administrar > Pasajeros** o **Administrar > Reservas**.

## Estructura

```
src/main/java/cl/duoc/rutaandina
├── Launcher, RutaAndinaApplication   Inicio de la aplicación
├── model/        Reserva, Trekking, Gastronomico, IncluyeTraslado, EstadoReserva, Pasajero
├── dao/          ReservaDAO, ReservaDAOImpl, PasajeroDAO, PasajeroDAOImpl (todo el SQL)
├── bbdd/         ConexionBD, DataException, PruebaConexion
└── controller/   MainController, PasajerosController, ReservasController
src/main/resources/cl/duoc/rutaandina/view
└── main-view.fxml, pasajeros-view.fxml, reservas-view.fxml
scripts/rutaandina_mysql.sql
```

Los controladores acceden a los datos solo a través de las interfaces DAO; ninguna vista contiene SQL.

## Modelo

| Elemento | Detalle |
|---|---|
| **Reserva** (abstracta) | Código, nombre (3 a 60 caracteres), fecha (hoy o futura), cantidad de personas (1 a 15), pasajero y estado |
| **Trekking** | Dificultad (Baja, Media o Alta) y distancia (3 a 30 km) |
| **Gastronomico** | Degustaciones (3 a 10) e incluye maridaje con vino (sí o no) |
| **IncluyeTraslado** (interfaz) | `calcularCostoTraslado()`, implementada por Trekking y Gastronomico |
| **Pasajero** | RUT (formato 12345678-9, no se repite), nombre completo, teléfono de 9 dígitos y correo válido |
| **EstadoReserva** (enum) | Reservada → Pagada → En curso → Realizada |

- **Código de reserva:** una R seguida de 3 dígitos (R001, R245). No se repite y no se modifica una vez registrado.
- Un pasajero puede tener varias reservas; cada reserva tiene un pasajero titular.

## Precio total

| Tipo | Cálculo |
|---|---|
| Trekking | $25.000 por persona; +$8.000 por persona si es Media o +$15.000 si es Alta; + traslado de $7.000 por persona |
| Gastronómico | $18.000 por persona + $3.000 por degustación; +$7.000 por persona con vino; + traslado de $4.000 por persona |

Ejemplos:

- Trekking, 2 personas, Media: (25.000 + 8.000) × 2 + 7.000 × 2 = **$80.000**
- Gastronómico, 4 personas, 5 degustaciones, con vino: 72.000 + 15.000 + 28.000 + 16.000 = **$131.000**

## Reglas de la variante

**R1 - Avance de estado:** toda reserva se registra en estado Reservada. El botón **AVANZAR ESTADO** la cambia
solo al estado siguiente, en el orden definido. Una reserva **Realizada** no se puede editar ni eliminar.

**I4 - Indicadores permanentes:** la ventana de reservas muestra siempre la cantidad de reservas registradas y
la suma de sus precios totales. Los valores se actualizan después de cada operación.

## Otras funciones

- Mantenedores de pasajeros y reservas: crear, editar, eliminar y limpiar el formulario.
- Búsqueda de reservas por código, nombre o pasajero.
- No se puede eliminar un pasajero que tiene reservas asociadas.
- Mensajes de éxito, información y error en cada ventana.
