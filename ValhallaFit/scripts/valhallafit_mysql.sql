-- =====================================================================
-- Valhalla Fit - Base de datos (MySQL 8)
-- Crea la base de datos valhallafit, sus tablas y los datos iniciales (catálogos).
-- Ejecuta el script completo. Si la base ya existe, la reemplaza (se pierden sus datos).
-- =====================================================================

DROP DATABASE IF EXISTS valhallafit;
CREATE DATABASE valhallafit CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE valhallafit;

-- Catálogo de tipos de plan
CREATE TABLE tipo_plan (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_plan PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_plan_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados, en orden (1 = primero, 3 = último)
CREATE TABLE estado_plan (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_plan PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_plan_descripcion UNIQUE (descripcion)
);

-- Socios del gimnasio (el RUT es el identificador: sin puntos y con guion)
CREATE TABLE socio (
    rut              VARCHAR(10)  NOT NULL,
    nombre_completo  VARCHAR(80)  NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (rut),
    CONSTRAINT ck_socio_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Planes contratados. Un socio puede tener varios planes (relación 1 a N).
-- horario y dias_por_semana se usan solo en Plan Libre (id_tipo = 1);
-- disciplina y clases_por_semana se usan solo en Plan Clases (id_tipo = 2).
CREATE TABLE plan_contratado (
    codigo             CHAR(7)      NOT NULL,
    id_tipo            INT          NOT NULL,
    rut_socio          VARCHAR(10)  NOT NULL,
    fecha_inicio       DATE         NOT NULL,
    duracion_meses     INT          NOT NULL,
    id_estado          INT          NOT NULL,
    horario            VARCHAR(15)  NULL,
    dias_por_semana    INT          NULL,
    disciplina         VARCHAR(15)  NULL,
    clases_por_semana  INT          NULL,
    CONSTRAINT pk_plan_contratado PRIMARY KEY (codigo),
    CONSTRAINT fk_plan_tipo   FOREIGN KEY (id_tipo)   REFERENCES tipo_plan (id_tipo),
    CONSTRAINT fk_plan_socio  FOREIGN KEY (rut_socio) REFERENCES socio (rut),
    CONSTRAINT fk_plan_estado FOREIGN KEY (id_estado) REFERENCES estado_plan (id_estado),
    CONSTRAINT ck_plan_codigo CHECK (codigo REGEXP '^(PL|PC)-[0-9]{4}$'),
    CONSTRAINT ck_plan_duracion CHECK (duracion_meses BETWEEN 1 AND 12),
    CONSTRAINT ck_plan_horario CHECK (horario IN ('Mañana', 'Tarde', 'Todo el día')),
    CONSTRAINT ck_plan_dias CHECK (dias_por_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_plan_disciplina CHECK (disciplina IN ('Spinning', 'Yoga', 'Zumba')),
    CONSTRAINT ck_plan_clases CHECK (clases_por_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_plan_datos_por_tipo CHECK (
        (id_tipo = 1 AND horario IS NOT NULL AND dias_por_semana IS NOT NULL
                     AND disciplina IS NULL AND clases_por_semana IS NULL)
        OR
        (id_tipo = 2 AND disciplina IS NOT NULL AND clases_por_semana IS NOT NULL
                     AND horario IS NULL AND dias_por_semana IS NULL)
    )
);

-- Datos iniciales (catálogos)
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (1, 'Plan Libre');
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (2, 'Plan Clases');

INSERT INTO estado_plan (id_estado, descripcion) VALUES (1, 'Pendiente de pago');
INSERT INTO estado_plan (id_estado, descripcion) VALUES (2, 'Activo');
INSERT INTO estado_plan (id_estado, descripcion) VALUES (3, 'Finalizado');
