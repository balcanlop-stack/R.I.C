USE ric_db;

CREATE TABLE asistencias (
                             id_asistencia INT NOT NULL AUTO_INCREMENT,

                             id_alumno_grupo INT NOT NULL,

                             fecha DATE NOT NULL,

                             estado ENUM(
        'ASISTENCIA',
        'FALTA',
        'RETARDO'
    ) NOT NULL,

                             observaciones VARCHAR(255) DEFAULT NULL,

                             id_usuario_registro INT NOT NULL,

                             fecha_registro DATETIME NOT NULL
                                                        DEFAULT CURRENT_TIMESTAMP,

                             PRIMARY KEY (id_asistencia),

                             UNIQUE KEY uq_asistencia_alumno_fecha (
                                 id_alumno_grupo,
                                 fecha
                                 ),

                             INDEX idx_asistencia_fecha (fecha),
                             INDEX idx_asistencia_usuario (id_usuario_registro),

                             CONSTRAINT fk_asistencia_alumno_grupo
                                 FOREIGN KEY (id_alumno_grupo)
                                     REFERENCES alumnos_grupos(id_alumno_grupo)
                                     ON DELETE RESTRICT
                                     ON UPDATE CASCADE,

                             CONSTRAINT fk_asistencia_usuario
                                 FOREIGN KEY (id_usuario_registro)
                                     REFERENCES usuarios(id_usuario)
                                     ON DELETE RESTRICT
                                     ON UPDATE CASCADE

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;