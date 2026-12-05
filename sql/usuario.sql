CREATE DATABASE IF NOT EXISTS rutalimpia
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'alumno_java_rutalimpia'@'localhost'
    IDENTIFIED BY 'duoc2026';

GRANT SELECT, INSERT, UPDATE, DELETE
ON rutalimpia.*
TO 'alumno_java_rutalimpia'@'localhost';

SHOW GRANTS FOR 'alumno_java_rutalimpia'@'localhost';