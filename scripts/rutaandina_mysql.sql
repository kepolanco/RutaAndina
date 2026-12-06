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