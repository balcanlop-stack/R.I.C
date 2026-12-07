USE ric_db;

CREATE TABLE criterios_evaluacion (
                                      id_criterio INT NOT NULL AUTO_INCREMENT,
                                      id_configuracion INT NOT NULL,

                                      nombre VARCHAR(100) NOT NULL,
                                      ponderacion DECIMAL(5,2) NOT NULL,
                                      descripcion VARCHAR(255) DEFAULT NULL,

                                      PRIMARY KEY (id_criterio),

                                      UNIQUE KEY uq_criterio_configuracion_nombre (
                                          id_configuracion,
                                          nombre
                                          ),

                                      INDEX idx_criterio_configuracion (id_configuracion),

                                      CONSTRAINT fk_criterio_configuracion
                                          FOREIGN KEY (id_configuracion)
                                              REFERENCES configuraciones_evaluacion(id_configuracion)
                                              ON DELETE RESTRICT
                                              ON UPDATE CASCADE,

                                      CONSTRAINT chk_criterio_ponderacion
                                          CHECK (ponderacion >= 0 AND ponderacion <= 100)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;