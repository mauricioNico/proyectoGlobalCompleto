/*elimina todos los registros de una tabla forzando la no validación de clave foranea*/
SET FOREIGN_KEY_CHECKS = 0;
    TRUNCATE TABLE universitas.personas;
    SET FOREIGN_KEY_CHECKS = 1;