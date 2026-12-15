
CREATE TABLE establecimiento (
    codigo  VARCHAR2(20)  CONSTRAINT pk_establecimiento PRIMARY KEY,
    nombre  VARCHAR2(100) NOT NULL
);


CREATE TABLE actividad (
    codigo                 VARCHAR2(8)   CONSTRAINT pk_actividad PRIMARY KEY,
    tipo                   VARCHAR2(15)  NOT NULL
                           CONSTRAINT ck_act_tipo CHECK (tipo IN ('VISITA_GUIADA', 'TALLER')),
    descripcion            VARCHAR2(200) NOT NULL,
    fecha_registro         DATE          NOT NULL,
    participantes          NUMBER(2)     NOT NULL
                           CONSTRAINT ck_act_part CHECK (participantes BETWEEN 1 AND 40),
    duracion_horas         NUMBER(1)     NOT NULL
                           CONSTRAINT ck_act_dur CHECK (duracion_horas BETWEEN 1 AND 6),
    estado                 VARCHAR2(15)  NOT NULL
                           CONSTRAINT ck_act_estado CHECK (estado IN ('REGISTRADO', 'EN_PROCESO', 'LISTO', 'CERRADO')),
    -- Propios de Visita guiada
    dificultad             VARCHAR2(10)
                           CONSTRAINT ck_act_dif CHECK (dificultad IN ('BAJA', 'MEDIA', 'ALTA')),
    longitud_km            NUMBER(3,1)
                           CONSTRAINT ck_act_km CHECK (longitud_km BETWEEN 1 AND 5),
    -- Propios de Taller
    tema                   VARCHAR2(15)
                           CONSTRAINT ck_act_tema CHECK (tema IN ('SEMILLAS', 'COMPOSTAJE', 'AGUA')),
    kit                    VARCHAR2(10)
                           CONSTRAINT ck_act_kit CHECK (kit IN ('BASICO', 'COMPLETO')),
    -- Clave foranea: aqui se materializa la relacion uno a muchos
    codigo_establecimiento VARCHAR2(20)  NOT NULL
                           CONSTRAINT fk_act_establecimiento REFERENCES establecimiento (codigo),
    CONSTRAINT ck_act_atributos_tipo CHECK (
        (tipo = 'VISITA_GUIADA' AND dificultad IS NOT NULL AND longitud_km IS NOT NULL
            AND tema IS NULL AND kit IS NULL)
        OR (tipo = 'TALLER' AND tema IS NOT NULL AND kit IS NOT NULL
            AND dificultad IS NULL AND longitud_km IS NULL)
    ),
    CONSTRAINT ck_act_formato CHECK (REGEXP_LIKE(codigo, '^AMB-[0-9]{4}$'))
);

-- Datos ficticios de ejemplo (C8)
INSERT INTO establecimiento VALUES ('EST-001', 'Escuela Rural Los Arrayanes');
INSERT INTO establecimiento VALUES ('EST-002', 'Liceo Bosque Nativo');
INSERT INTO establecimiento VALUES ('EST-003', 'Club Scout Halcones del Valle');

INSERT INTO actividad VALUES ('AMB-0001', 'VISITA_GUIADA', 'Recorrido por el sendero del estero',
    DATE '2026-12-01', 20, 2, 'REGISTRADO', 'MEDIA', 3, NULL, NULL, 'EST-001');
INSERT INTO actividad VALUES ('AMB-0002', 'TALLER', 'Huerto escolar con semillas nativas',
    DATE '2026-12-02', 15, 3, 'EN_PROCESO', NULL, NULL, 'SEMILLAS', 'COMPLETO', 'EST-001');
INSERT INTO actividad VALUES ('AMB-0003', 'VISITA_GUIADA', 'Ascenso al mirador de la quebrada',
    DATE '2026-12-03', 12, 4, 'LISTO', 'ALTA', 5, NULL, NULL, 'EST-002');
INSERT INTO actividad VALUES ('AMB-0004', 'TALLER', 'Compostaje domiciliario',
    DATE '2026-12-04', 25, 2, 'CERRADO', NULL, NULL, 'COMPOSTAJE', 'BASICO', 'EST-003');

COMMIT;
