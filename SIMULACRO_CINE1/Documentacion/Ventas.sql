CREATE DATABASE IF NOT EXISTS cine;
GRANT ALL PRIVILEGES ON cine.* TO 'jasper'@'%';
USE cine;
DROP TABLE IF EXISTS VENTAS;
CREATE TABLE VENTAS (
 ID INT PRIMARY KEY,
 PELICULA VARCHAR(100) NOT NULL,
 SALA INT NOT NULL,
 FECHA DATE NOT NULL,
 ENTRADAS INT NOT NULL,
 IMPORTE DECIMAL(10,2) NOT NULL
);
INSERT INTO VENTAS VALUES
(1, 'Viaje a Marte', 1, '2026-12-01', 40, 300.00),
(2, 'El faro', 2, '2026-12-01', 25, 187.50),
(3, 'La isla', 3, '2026-12-01', 18, 135.00),
(4, 'Viaje a Marte', 1, '2026-12-02', 55, 412.50),
(5, 'Risas en casa', 2, '2026-12-02', 30, 225.00),
(6, 'El faro', 3, '2026-12-02', 12, 90.00),
(7, 'La isla', 1, '2026-12-03', 22, 165.00),
(8, 'Risas en casa', 2, '2026-12-03', 35, 262.50),
(9, 'Viaje a Marte', 3, '2026-12-03', 28, 210.00),
(10, 'El faro', 2, '2026-12-04', 20, 150.00),
(11, 'Risas en casa', 1, '2026-12-04', 45, 337.50),
(12, 'La isla', 3, '2026-12-04', 16, 120.00);
