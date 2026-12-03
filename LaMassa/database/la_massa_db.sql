/*
 * Base de datos: la_massa_db
Creo que asi se hacía lo del profe en la rpueba que nos puso el script sql
 este script sigue siendo provisorio tengo entendido que no tira errores
 no como los primeros.

 está ordenado pero creo que cambiará por si queremos simplificar uhn poco
 el codigo para explicarlo mejor y más rapido.

 */

DROP DATABASE IF EXISTS la_massa_db;
CREATE DATABASE la_massa_db;
USE la_massa_db;

-- Tabla cliente (lado 1 de la relación)
CREATE TABLE clientes (
                          rut VARCHAR(12) PRIMARY KEY,
                          nombre_completo VARCHAR(100) NOT NULL,
                          telefono VARCHAR(9) NOT NULL,
                          direccion_entrega VARCHAR(150) NOT NULL
);

-- Tabla pedidos (lado N de la relación 1:N)
CREATE TABLE pedidos (
                         codigo VARCHAR(10) PRIMARY KEY,
                         rut_cliente VARCHAR(12) NOT NULL,
                         tipo_pedido VARCHAR(30) NOT NULL,
                         tamano VARCHAR(20) NOT NULL,
                         tipo_masa VARCHAR(25) NOT NULL,
                         cantidad INT NOT NULL,
                         estado VARCHAR(20) NOT NULL DEFAULT 'Recibido',
                         precio_total INT NOT NULL DEFAULT 0,
                         tiempo_preparacion INT NOT NULL DEFAULT 0,
                         ingrediente_principal VARCHAR(50),
                         porciones_queso_extra INT DEFAULT 0,
                         especialidad_autor VARCHAR(60),
                         salsa_especial BOOLEAN DEFAULT FALSE,
                         CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
                             ON UPDATE CASCADE
                             ON DELETE RESTRICT
);