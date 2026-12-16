SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS veterinaria;
GRANT ALL PRIVILEGES ON veterinaria.* TO 'jasper'@'%';
USE veterinaria;
DROP TABLE IF EXISTS CONSULTAS;
CREATE TABLE CONSULTAS (
 ID INT PRIMARY KEY,
 MASCOTA VARCHAR(50) NOT NULL,
 ESPECIE VARCHAR(30) NOT NULL,
 FECHA DATE NOT NULL,
 TRATAMIENTO VARCHAR(50) NOT NULL,
 IMPORTE DECIMAL(10,2) NOT NULL
);
INSERT INTO CONSULTAS VALUES
(1, 'Toby', 'Perro', '2026-12-01', 'Vacuna', 35.00),
(2, 'Misi', 'Gato', '2026-12-01', 'Consulta', 25.00),
(3, 'Copo', 'Conejo', '2026-12-02', 'Consulta', 25.00),
(4, 'Luna', 'Perro', '2026-12-02', 'Limpieza dental', 80.00),
(5, 'Nala', 'Gato', '2026-12-03', 'Vacuna', 35.00),
(6, 'Rocky', 'Perro', '2026-12-03', 'Consulta', 25.00),
(7, 'Bolita', 'Conejo', '2026-12-04', 'Vacuna', 30.00),
(8, 'Simba', 'Gato', '2026-12-04', 'Limpieza dental', 75.00),
(9, 'Max', 'Perro', '2026-12-05', 'Vacuna', 35.00),
(10, 'Kira', 'Gato', '2026-12-05', 'Consulta', 25.00),
(11, 'Tambor', 'Conejo', '2026-12-09', 'Limpieza dental', 60.00),
(12, 'Bruno', 'Perro', '2026-12-09', 'Consulta', 25.00);
