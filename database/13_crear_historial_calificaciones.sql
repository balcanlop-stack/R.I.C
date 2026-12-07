USE ric_db;

CREATE TABLE historial_calificaciones (
                                          id_historial INT NOT NULL AUTO_INCREMENT,

                                          id_calificacion INT NOT NULL,
                                          id_usuario INT NOT NULL,

                                          valor_anterior DECIMAL(6,2) DEFAULT NULL,
                                          valor_nuevo DECIMAL(6,2) DEFAULT NULL,

                                          motivo VARCHAR(255) NOT NULL,

                                          fecha_modificacion DATETIME NOT NULL
                                                                      DEFAULT CURRENT_TIMESTAMP,

                                          PRIMARY KEY (id_historial),

                                          INDEX idx_historial_calificacion (id_calificacion),
                                          INDEX idx_historial_calificacion_usuario (id_usuario),

                                          CONSTRAINT fk_historial_calificacion_registro
                                              FOREIGN KEY (id_calificacion)
                                                  REFERENCES calificaciones(id_calificacion)
                                                  ON DELETE RESTRICT
                                                  ON UPDATE CASCADE,

                                          CONSTRAINT fk_historial_calificacion_usuario
                                              FOREIGN KEY (id_usuario)
                                                  REFERENCES usuarios(id_usuario)
                                                  ON DELETE RESTRICT
                                                  ON UPDATE CASCADE

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;