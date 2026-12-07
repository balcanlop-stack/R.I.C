USE ric_db;

CREATE TABLE historial_alumnos (
                                   id_historial INT NOT NULL AUTO_INCREMENT,
                                   id_alumno INT NOT NULL,
                                   id_usuario INT NOT NULL,

                                   tipo_modificacion VARCHAR(50) NOT NULL,
                                   campo_modificado VARCHAR(50) NOT NULL,

                                   valor_anterior TEXT DEFAULT NULL,
                                   valor_nuevo TEXT DEFAULT NULL,

                                   motivo VARCHAR(255) NOT NULL,

                                   fecha_modificacion DATETIME NOT NULL
                                                       DEFAULT CURRENT_TIMESTAMP,

                                   PRIMARY KEY (id_historial),

                                   INDEX idx_historial_alumno (id_alumno),
                                   INDEX idx_historial_usuario (id_usuario),

                                   CONSTRAINT fk_historial_alumnos_alumno
                                       FOREIGN KEY (id_alumno)
                                           REFERENCES alumnos(id_alumno)
                                           ON DELETE RESTRICT
                                           ON UPDATE CASCADE,

                                   CONSTRAINT fk_historial_alumnos_usuario
                                       FOREIGN KEY (id_usuario)
                                           REFERENCES usuarios(id_usuario)
                                           ON DELETE RESTRICT
                                           ON UPDATE CASCADE

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;