USE ric_db;

CREATE TABLE configuraciones_evaluacion (
                                            id_configuracion INT NOT NULL AUTO_INCREMENT,
                                            id_materia_asignada INT NOT NULL,
                                            id_periodo INT NOT NULL,
                                            version INT NOT NULL DEFAULT 1,

                                            estado ENUM('VIGENTE', 'HISTORICA')
        NOT NULL DEFAULT 'VIGENTE',

                                            fecha_creacion DATETIME NOT NULL
                                                                 DEFAULT CURRENT_TIMESTAMP,

                                            id_usuario_creacion INT NOT NULL,

                                            PRIMARY KEY (id_configuracion),

                                            UNIQUE KEY uq_configuracion_version (
                                                id_materia_asignada,
                                                id_periodo,
                                                version
                                                ),

                                            INDEX idx_configuracion_periodo (id_periodo),
                                            INDEX idx_configuracion_usuario (id_usuario_creacion),

                                            CONSTRAINT fk_configuracion_materia_asignada
                                                FOREIGN KEY (id_materia_asignada)
                                                    REFERENCES materias_asignadas(id_materia_asignada)
                                                    ON DELETE RESTRICT
                                                    ON UPDATE CASCADE,

                                            CONSTRAINT fk_configuracion_periodo
                                                FOREIGN KEY (id_periodo)
                                                    REFERENCES periodos(id_periodo)
                                                    ON DELETE RESTRICT
                                                    ON UPDATE CASCADE,

                                            CONSTRAINT fk_configuracion_usuario
                                                FOREIGN KEY (id_usuario_creacion)
                                                    REFERENCES usuarios(id_usuario)
                                                    ON DELETE RESTRICT
                                                    ON UPDATE CASCADE,

                                            CONSTRAINT chk_configuracion_version
                                                CHECK (version > 0)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;