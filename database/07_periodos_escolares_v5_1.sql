-- R.I.C. - Script 07 (corrección v5.1): periodos escolares e historial
-- Compatible con MySQL 8.0.45.
-- Agrega las tablas periodos e historial_periodos; no modifica tablas existentes.
-- pueda aplicar chk_historial_origen sobre id_usuario_responsable.

USE ric_db;

CREATE TABLE IF NOT EXISTS periodos (
  id_periodo INT NOT NULL AUTO_INCREMENT,
  id_nivel INT NOT NULL,
  id_ciclo INT NOT NULL,
  numero_periodo INT NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  fecha_inicio DATE DEFAULT NULL,
  fecha_fin DATE DEFAULT NULL,
  fecha_limite_captura DATE DEFAULT NULL,
  version_fecha_limite INT NOT NULL DEFAULT 1,
  estado ENUM('PLANIFICADO','PROGRAMADO','ABIERTO','CERRADO','ELIMINADO')
    NOT NULL DEFAULT 'PLANIFICADO',
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_usuario_creacion INT NOT NULL,
  PRIMARY KEY (id_periodo),
  UNIQUE KEY uq_periodo_nivel_ciclo_numero
    (id_nivel, id_ciclo, numero_periodo),
  KEY idx_periodo_ciclo_nivel (id_ciclo, id_nivel),
  KEY idx_periodo_estado_inicio (estado, fecha_inicio),
  CONSTRAINT fk_periodo_nivel FOREIGN KEY (id_nivel)
    REFERENCES niveles_educativos(id_nivel)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_periodo_ciclo FOREIGN KEY (id_ciclo)
    REFERENCES ciclos_escolares(id_ciclo)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_periodo_usuario_creacion FOREIGN KEY (id_usuario_creacion)
    REFERENCES usuarios(id_usuario)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_periodo_numero_positivo CHECK (numero_periodo > 0),
  CONSTRAINT chk_periodo_version_positiva CHECK (version_fecha_limite > 0),
  CONSTRAINT chk_periodo_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT chk_periodo_fechas CHECK (
    fecha_inicio IS NULL OR fecha_fin IS NULL OR fecha_fin >= fecha_inicio
  ),
  -- La fecha limite puede ser igual o posterior a la fecha de termino.
  CONSTRAINT chk_periodo_limite CHECK (
    fecha_inicio IS NULL OR fecha_limite_captura IS NULL
    OR fecha_limite_captura >= fecha_inicio
  ),
  -- Los estados operativos requieren las tres fechas completas.
  CONSTRAINT chk_periodo_estado_fechas CHECK (
    estado IN ('PLANIFICADO','ELIMINADO') OR (
      fecha_inicio IS NOT NULL AND fecha_fin IS NOT NULL
      AND fecha_limite_captura IS NOT NULL
    )
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS historial_periodos (
  id_historial_periodo INT NOT NULL AUTO_INCREMENT,
  id_periodo INT NOT NULL,
  tipo_movimiento ENUM(
    'CREACION',
    'MODIFICACION_NOMBRE',
    'MODIFICACION_FECHAS',
    'ACTIVACION_AUTOMATICA',
    'VENCIMIENTO_CAPTURA',
    'CIERRE',
    'REAPERTURA',
    'ELIMINACION'
  ) NOT NULL,
  nombre_anterior VARCHAR(100) DEFAULT NULL,
  nombre_nuevo VARCHAR(100) DEFAULT NULL,
  fecha_inicio_anterior DATE DEFAULT NULL,
  fecha_inicio_nueva DATE DEFAULT NULL,
  fecha_fin_anterior DATE DEFAULT NULL,
  fecha_fin_nueva DATE DEFAULT NULL,
  fecha_limite_anterior DATE DEFAULT NULL,
  fecha_limite_nueva DATE DEFAULT NULL,
  version_fecha_limite INT DEFAULT NULL,
  estado_anterior ENUM('PLANIFICADO','PROGRAMADO','ABIERTO','CERRADO','ELIMINADO')
    DEFAULT NULL,
  estado_nuevo ENUM('PLANIFICADO','PROGRAMADO','ABIERTO','CERRADO','ELIMINADO')
    DEFAULT NULL,
  motivo VARCHAR(500) NOT NULL,
  fecha_modificacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_usuario_responsable INT DEFAULT NULL,
  origen_movimiento ENUM('DIRECTOR','SISTEMA') NOT NULL,
  PRIMARY KEY (id_historial_periodo),
  KEY idx_historial_periodo_fecha (id_periodo, fecha_modificacion),
  KEY idx_historial_usuario (id_usuario_responsable),
  -- La version se informa en este campo para VENCIMIENTO_CAPTURA.
  -- Los NULL permiten multiples movimientos de los demas tipos.
  UNIQUE KEY uq_vencimiento_version
    (id_periodo, tipo_movimiento, version_fecha_limite),
  CONSTRAINT fk_historial_periodo FOREIGN KEY (id_periodo)
    REFERENCES periodos(id_periodo)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario_responsable)
    REFERENCES usuarios(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_historial_origen CHECK (
    (origen_movimiento = 'DIRECTOR' AND id_usuario_responsable IS NOT NULL)
    OR (origen_movimiento = 'SISTEMA' AND id_usuario_responsable IS NULL)
  ),
  CONSTRAINT chk_historial_motivo CHECK (CHAR_LENGTH(TRIM(motivo)) > 0),
  CONSTRAINT chk_historial_version_vencimiento CHECK (
    (tipo_movimiento = 'VENCIMIENTO_CAPTURA' AND version_fecha_limite IS NOT NULL
      AND version_fecha_limite > 0)
    OR (tipo_movimiento <> 'VENCIMIENTO_CAPTURA' AND version_fecha_limite IS NULL)
  ),
  CONSTRAINT chk_historial_nombres CHECK (
    (tipo_movimiento = 'CREACION' AND nombre_anterior IS NULL
      AND nombre_nuevo IS NOT NULL AND CHAR_LENGTH(TRIM(nombre_nuevo)) > 0)
    OR
    (tipo_movimiento = 'MODIFICACION_NOMBRE' AND nombre_anterior IS NOT NULL
      AND nombre_nuevo IS NOT NULL
      AND CHAR_LENGTH(TRIM(nombre_anterior)) > 0
      AND CHAR_LENGTH(TRIM(nombre_nuevo)) > 0
      AND nombre_anterior <> nombre_nuevo)
    OR
    (tipo_movimiento NOT IN ('CREACION','MODIFICACION_NOMBRE')
      AND nombre_anterior IS NULL AND nombre_nuevo IS NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- REGLAS DE IMPLEMENTACION OBLIGATORIAS EN JAVA (PeriodoService)
-- -----------------------------------------------------------------
-- 1) ESTADOS Y TRANSICIONES
--    PLANIFICADO -> PROGRAMADO: el Director completa la configuracion con
--      fechas completas y una fecha de inicio futura.
--    PLANIFICADO -> ABIERTO: al completar la configuracion, si la fecha de
--      inicio ya llego o paso.
--    PROGRAMADO -> ABIERTO: activacion automatica al llegar la fecha de inicio.
--    PROGRAMADO -> PROGRAMADO: modificaciones permitidas de nombre/fechas.
--    ABIERTO -> ABIERTO: modificaciones permitidas; el vencimiento de captura
--      no cambia el estado administrativo.
--    ABIERTO -> CERRADO: cierre formal del Director.
--    CERRADO -> CERRADO: se permiten cambios administrativos de nombre y fechas;
--      deben conservar el estado CERRADO y generar su movimiento historico.
--    CERRADO -> ABIERTO: solamente mediante reapertura explicita del Director.
--    PLANIFICADO o PROGRAMADO -> ELIMINADO: baja logica, si cumple las reglas.
--    ELIMINADO es terminal; no se restaura ni se reutiliza su numero.
--    Una modificacion de fecha de inicio de PROGRAMADO a una fecha ya alcanzada
--    debe guardar MODIFICACION_FECHAS y ACTIVACION_AUTOMATICA en la misma
--    transaccion, dejando el periodo en ABIERTO.
--
-- 2) NOMBRES E HISTORIAL
--    El nombre puede modificarse despues de la creacion, incluso si el periodo
--    esta CERRADO, excepto si esta ELIMINADO. Un cambio de nombre en estado
--    CERRADO conserva ese estado. Cada cambio inserta MODIFICACION_NOMBRE con
--    nombre anterior, nombre nuevo y motivo obligatorio. CREACION guarda el
--    nombre en nombre_nuevo. Para los demas movimientos, ambos campos quedan NULL.
--
-- 3) VERSION DEL PLAZO
--    version_fecha_limite inicia en 1. Cada cambio efectivo de
--    fecha_limite_captura incrementa la version. Cambios de otras fechas no la
--    incrementan. Actualizacion e historial se guardan en una transaccion.
--
-- 4) VENCIMIENTO SIN DUPLICADOS
--    Al vencer la fecha limite inclusiva, insertar VENCIMIENTO_CAPTURA con la
--    version vigente. UNIQUE (id_periodo, tipo_movimiento, version_fecha_limite)
--    evita duplicar el vencimiento de esa version. Un conflicto duplicado se
--    trata como movimiento ya registrado. El chequeo/insercion debe ser seguro
--    ante ejecuciones simultaneas.
--
-- 5) CAPTURA ORDINARIA
--    Se permite unicamente si estado = 'ABIERTO' y la fecha institucional actual
--    es menor o igual a fecha_limite_captura. La fecha limite es inclusiva.
--    Si vence el plazo, se bloquea captura ordinaria sin cambiar el estado.
--    Ampliar a una fecha limite aun vigente habilita captura si el periodo sigue
--    ABIERTO. Si esta CERRADO, cambiar fechas conserva CERRADO y no habilita
--    captura; se requiere REAPERTURA explicita del Director.
--
-- 6) FECHAS Y ZONA HORARIA
--    Inicio y fin son inclusivos. Periodos consecutivos pueden comenzar el dia
--    siguiente al fin del anterior. La zona horaria institucional debe
--    configurarse de forma consistente en la aplicacion y en la conexion MySQL;
--    no se fija una zona horaria en este DDL.
--
-- 7) CREACION Y VALIDACION DE SOLAPAMIENTOS
--    PeriodoService determina el estado inicial: PLANIFICADO si falta alguna
--    fecha; PROGRAMADO si las fechas estan completas y el inicio es futuro;
--    ABIERTO si las fechas estan completas y el inicio ya llego. Validar que no
--    haya rangos inclusivos superpuestos para el mismo nivel y ciclo. Serializar
--    la validacion/escritura para evitar altas concurrentes incompatibles.
--
-- 8) ELIMINACION LOGICA
--    No ejecutar DELETE fisico. Cambiar a ELIMINADO e insertar ELIMINACION en la
--    misma transaccion. Solo permitir si el periodo no ha comenzado y no tiene
--    calificaciones, actividades ni otros movimientos academicos relacionados.
--    La consulta de eliminados sera exclusiva del flujo autorizado del Director.
--    Las dependencias academicas se verificaran cuando sus tablas sean aprobadas
--    y existan fisicamente; no se asume que ya estan creadas.
--
-- 9) HISTORIAL Y PERMISOS
--    Todo movimiento exige motivo no vacio. DIRECTOR requiere usuario responsable;
--    SISTEMA requiere responsable NULL. La cuenta JDBC tendra SELECT e INSERT en
--    historial_periodos, sin UPDATE ni DELETE. Preparar GRANT por separado cuando
--    se conozca el usuario MySQL real de la aplicacion.
--
-- 10) AUTORIZACION Y TRANSACCIONES
--    PeriodoService verifica rol/permisos antes de operaciones administrativas.
--    Solo este servicio modifica el estado. Los cambios de nombre/fechas en
--    CERRADO conservan CERRADO; no son una reapertura. Cada cambio de periodo
--    y su historial se guardan en una misma transaccion; ante error, ROLLBACK.
--    Los modulos consumidores consultan el servicio; no modifican estas tablas
--    directamente. Calificaciones y Asistencia deben asociar id_periodo a sus
--    registros academicos relacionados, conforme al diseno aprobado de sus tablas.
--
-- 11) PROCESOS AUTOMATICOS
--    Revisar periodos PROGRAMADO al iniciar y periodicamente. La transicion y su
--    ACTIVACION_AUTOMATICA se guardan juntas; solo procesar filas que sigan
--    PROGRAMADO para evitar duplicados tras reinicios.
--    Registrar el vencimiento una vez por version de fecha limite.
--
-- 12) LIMITACIONES DE ESTE DDL
--    CREATE TABLE IF NOT EXISTS no actualiza tablas existentes. Antes de ejecutar,
--    comprobar que periodos e historial_periodos no existan o preparar migracion.
--    MySQL DDL puede hacer commit implicito; validar el esquema y las FKs antes.
--    La proteccion de historial contra UPDATE/DELETE depende de los permisos de
--    la cuenta JDBC; un administrador MySQL con privilegios superiores puede
--    modificarlo.
--
-- FIN - propuesta v5; pendiente de revision final y aprobacion para ejecucion.
