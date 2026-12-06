DROP DATABASE IF EXISTS rutaandina;
CREATE DATABASE rutaandina CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE rutaandina;

CREATE TABLE tipo_reserva (
                              id_tipo      INT          NOT NULL,
                              descripcion  VARCHAR(30)  NOT NULL,
                              CONSTRAINT pk_tipo_reserva PRIMARY KEY (id_tipo),
                              CONSTRAINT uq_tipo_reserva_descripcion UNIQUE (descripcion)
);

CREATE TABLE pasajero (
                          rut              VARCHAR(10)   NOT NULL,
                          nombre_completo  VARCHAR(80)   NOT NULL,
                          telefono         CHAR(9)       NOT NULL,
                          correo           VARCHAR(80)   NOT NULL,
                          CONSTRAINT pk_pasajero PRIMARY KEY (rut)
);

CREATE TABLE reserva (
                         codigo             CHAR(4)       NOT NULL,
                         id_tipo            INT           NOT NULL,
                         nombre             VARCHAR(60)   NOT NULL,
                         fecha              DATE          NOT NULL,
                         cantidad_personas  INT           NOT NULL,
                         estado             VARCHAR(20)   NOT NULL DEFAULT 'RESERVADA',
                         rut_pasajero       VARCHAR(10)   NOT NULL,
                         dificultad         VARCHAR(10)   NULL,
                         distancia_km       DECIMAL(5,2)  NULL,
                         degustaciones      INT           NULL,
                         incluye_vino       BOOLEAN       NULL,
                         CONSTRAINT pk_reserva PRIMARY KEY (codigo),
                         CONSTRAINT fk_reserva_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_reserva (id_tipo),
                         CONSTRAINT fk_reserva_pasajero FOREIGN KEY (rut_pasajero) REFERENCES pasajero (rut),
                         CONSTRAINT ck_reserva_personas CHECK (cantidad_personas BETWEEN 1 AND 15),
                         CONSTRAINT ck_reserva_estado CHECK (estado IN ('RESERVADA', 'PAGADA', 'EN_CURSO', 'REALIZADA'))
);

INSERT INTO tipo_reserva (id_tipo, descripcion) VALUES (1, 'Trekking');
INSERT INTO tipo_reserva (id_tipo, descripcion) VALUES (2, 'Gastronómico');

INSERT INTO pasajero (rut, nombre_completo, telefono, correo) VALUES
                                                                  ('12345678-5', 'Camila Rojas Pérez', '912345678', 'camila.rojas@correo.cl'),
                                                                  ('9876543-K', 'Diego Soto Muñoz', '987654321', 'diego.soto@correo.cl');

INSERT INTO reserva (codigo, id_tipo, nombre, fecha, cantidad_personas, estado, rut_pasajero,
                     dificultad, distancia_km, degustaciones, incluye_vino) VALUES
                                                                                ('R001', 1, 'Laguna del Inca', CURDATE() + INTERVAL 10 DAY, 2, 'RESERVADA', '12345678-5', 'Media', 12.5, NULL, NULL),
                                                                                ('R002', 2, 'Ruta del vino Casablanca', CURDATE() + INTERVAL 20 DAY, 4, 'PAGADA', '9876543-K', NULL, NULL, 5, TRUE);

INSERT INTO pasajero (rut, nombre_completo, telefono, correo) VALUES
    ('15678234-2', 'Valentina Muñoz Araya', '956781234', 'valentina.munoz@correo.cl'),
    ('18234567-9', 'Matías González Pino', '934567812', 'matias.gonzalez@correo.cl'),
    ('20345678-1', 'Fernanda Castro Vidal', '978123456', 'fernanda.castro@correo.cl'),
    ('11222333-4', 'Joaquín Fuentes Lagos', '965432187', 'joaquin.fuentes@correo.cl'),
    ('7654321-6', 'Isidora Reyes Tapia', '945678123', 'isidora.reyes@correo.cl');

INSERT INTO reserva (codigo, id_tipo, nombre, fecha, cantidad_personas, estado, rut_pasajero,
                     dificultad, distancia_km, degustaciones, incluye_vino) VALUES
    ('R003', 1, 'Cajón del Maipo', CURDATE() + INTERVAL 5 DAY, 3, 'RESERVADA', '15678234-2', 'Baja', 8.0, NULL, NULL),
    ('R004', 2, 'Sabores del Valle de Colchagua', CURDATE() + INTERVAL 15 DAY, 2, 'RESERVADA', '18234567-9', NULL, NULL, 6, FALSE),
    ('R005', 1, 'Cerro La Campana', CURDATE(), 5, 'EN_CURSO', '20345678-1', 'Alta', 14.0, NULL, NULL),
    ('R006', 2, 'Picadas de Valparaíso', CURDATE() - INTERVAL 10 DAY, 6, 'REALIZADA', '9876543-K', NULL, NULL, 4, FALSE),
    ('R007', 1, 'Glaciar El Morado', CURDATE() - INTERVAL 20 DAY, 4, 'REALIZADA', '12345678-5', 'Alta', 16.0, NULL, NULL),
    ('R008', 2, 'Ruta del vino Maipo Alto', CURDATE() + INTERVAL 30 DAY, 8, 'PAGADA', '11222333-4', NULL, NULL, 8, TRUE),
    ('R009', 1, 'Santuario El Cañi', CURDATE() + INTERVAL 40 DAY, 1, 'RESERVADA', '11222333-4', 'Baja', 9.5, NULL, NULL),
    ('R010', 2, 'Cocina mapuche en Temuco', CURDATE() + INTERVAL 25 DAY, 3, 'PAGADA', '15678234-2', NULL, NULL, 3, FALSE),
    ('R011', 1, 'Valle de la Luna', CURDATE() + INTERVAL 12 DAY, 10, 'PAGADA', '18234567-9', 'Media', 6.0, NULL, NULL),
    ('R012', 2, 'Mariscos de Quintay', CURDATE(), 2, 'EN_CURSO', '20345678-1', NULL, NULL, 5, TRUE);