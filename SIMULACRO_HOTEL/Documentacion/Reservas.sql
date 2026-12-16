SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS hotel;
GRANT ALL PRIVILEGES ON hotel.* TO 'jasper'@'%';
USE hotel;
DROP TABLE IF EXISTS RESERVAS;
CREATE TABLE RESERVAS (
 ID INT PRIMARY KEY,
 CLIENTE VARCHAR(60) NOT NULL,
 PLANTA INT NOT NULL,
 TIPO VARCHAR(20) NOT NULL,
 FECHA DATE NOT NULL,
 NOCHES INT NOT NULL,
 IMPORTE DECIMAL(10,2) NOT NULL
);
INSERT INTO RESERVAS VALUES
(1, 'Ana Ruiz', 1, 'Individual', '2026-12-01', 2, 120.00),
(2, 'Luis Gil', 2, 'Doble', '2026-12-01', 3, 270.00),
(3, 'Marta Sanz', 3, 'Suite', '2026-12-02', 2, 360.00),
(4, 'Pablo Mora', 1, 'Doble', '2026-12-02', 4, 360.00),
(5, 'Sara Vega', 2, 'Individual', '2026-12-03', 1, 60.00),
(6, 'Jorge Paz', 3, 'Doble', '2026-12-03', 2, 180.00),
(7, 'Elena Cano', 1, 'Individual', '2026-12-04', 3, 180.00),
(8, 'Iván Ríos', 2, 'Suite', '2026-12-04', 1, 180.00),
(9, 'Lucía Toro', 3, 'Suite', '2026-12-05', 3, 540.00),
(10, 'Raúl León', 2, 'Doble', '2026-12-05', 2, 180.00),
(11, 'Nuria Pino', 1, 'Doble', '2026-12-06', 1, 90.00),
(12, 'Diego Mar', 3, 'Individual', '2026-12-06', 4, 240.00);
