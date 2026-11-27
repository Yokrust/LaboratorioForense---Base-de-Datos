
-- 1. Estado_Cuerpo

CREATE TABLE Estado_Cuerpo (
    Id_Estado           INT          GENERATED ALWAYS AS IDENTITY,
    Nombre_Estado       VARCHAR(50)  NOT NULL,
    Descripcion_Estado  TEXT         NULL,
    CONSTRAINT PK_Estado_Cuerpo PRIMARY KEY (Id_Estado),
    CONSTRAINT UQ_Estado_Cuerpo_Nombre UNIQUE (Nombre_Estado)
);

-- 2. Cuerpo

CREATE TABLE Cuerpo (
    Id_Cuerpo                 INT           GENERATED ALWAYS AS IDENTITY,
    Id_Estado                 INT           NOT NULL,
    Autopsia_realizada        BOOLEAN       NOT NULL DEFAULT FALSE,
    Fecha_llegada             TIMESTAMP     NOT NULL,
    Fecha_dimision            TIMESTAMP     NULL,
    Fecha_estimada_defuncion  TIMESTAMP     NULL,
    Genero                    VARCHAR(20)   NULL,
    Peso                      DECIMAL(5,2)  NULL,
    Altura                    DECIMAL(4,2)  NULL,
    Descripcion_fisica        TEXT          NULL,
    Causa_muerte              VARCHAR(150)  NULL,
    Origen_cuerpo             VARCHAR(150)  NULL,
    Diagnostico               TEXT          NULL,
    Detalles_adicionales      TEXT          NULL,
    CONSTRAINT PK_Cuerpo PRIMARY KEY (Id_Cuerpo),
    CONSTRAINT FK_Cuerpo_Estado FOREIGN KEY (Id_Estado)
        REFERENCES Estado_Cuerpo (Id_Estado)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT CK_Cuerpo_Peso   CHECK (Peso > 0),
    CONSTRAINT CK_Cuerpo_Altura CHECK (Altura > 0)
);

-- 3. Puesto_Trabajo

CREATE TABLE Puesto_Trabajo (
    Id_Trabajo           INT           GENERATED ALWAYS AS IDENTITY,
    Nombre_Trabajo       VARCHAR(100)  NOT NULL,
    Descripcion_trabajo  TEXT          NULL,
    CONSTRAINT PK_Puesto_Trabajo PRIMARY KEY (Id_Trabajo),
    CONSTRAINT UQ_Puesto_Trabajo_Nombre UNIQUE (Nombre_Trabajo)
);

-- 4. Personal

CREATE TABLE Personal (
    Id_Personal           INT           GENERATED ALWAYS AS IDENTITY,
    Id_Trabajo            INT           NOT NULL,
    Nombre                VARCHAR(80)   NOT NULL,
    Apellido              VARCHAR(80)   NOT NULL,
    Genero                VARCHAR(20)   NULL,
    Fecha_nacimiento      DATE          NOT NULL,
    Fecha_alta            DATE          NOT NULL,
    Fecha_baja            DATE          NULL,
    Cualificacion         VARCHAR(150)  NOT NULL,
    Detalles_adicionales  TEXT          NULL,
    CONSTRAINT PK_Personal PRIMARY KEY (Id_Personal),
    CONSTRAINT FK_Personal_Trabajo FOREIGN KEY (Id_Trabajo)
        REFERENCES Puesto_Trabajo (Id_Trabajo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 5. Procedimiento

CREATE TABLE Procedimiento (
    Id_Procedimiento        INT           GENERATED ALWAYS AS IDENTITY,
    Categoria               VARCHAR(100)  NOT NULL,
    Detalles_procedimiento  TEXT          NULL,
    CONSTRAINT PK_Procedimiento PRIMARY KEY (Id_Procedimiento)
);

-- 6. Equipo

CREATE TABLE Equipo (
    Id_Equipo            INT          GENERATED ALWAYS AS IDENTITY,
    Detalles             TEXT         NOT NULL,
    Estado               VARCHAR(50)  NOT NULL,
    Cantidad_disponible  INT          NOT NULL,
    CONSTRAINT PK_Equipo PRIMARY KEY (Id_Equipo),
    CONSTRAINT CK_Equipo_Cantidad CHECK (Cantidad_disponible >= 0)
);

-- 7. Procedimiento_Equipo  (N:M Procedimiento - Equipo)

CREATE TABLE Procedimiento_Equipo (
    Id_Procedimiento  INT  NOT NULL,
    Id_Equipo         INT  NOT NULL,
    Cantidad_equipo   INT  NOT NULL,
    CONSTRAINT PK_Procedimiento_Equipo PRIMARY KEY (Id_Procedimiento, Id_Equipo),
    CONSTRAINT FK_ProcEquipo_Procedimiento FOREIGN KEY (Id_Procedimiento)
        REFERENCES Procedimiento (Id_Procedimiento)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT FK_ProcEquipo_Equipo FOREIGN KEY (Id_Equipo)
        REFERENCES Equipo (Id_Equipo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT CK_ProcEquipo_Cantidad CHECK (Cantidad_equipo > 0)
);

-- 8. Procedimiento_Cuerpo  (Cuerpo - Procedimiento - Personal)

CREATE TABLE Procedimiento_Cuerpo (
    Id_Cuerpo             INT   NOT NULL,
    Id_Procedimiento      INT   NOT NULL,
    Id_Personal           INT   NOT NULL,
    Resultados            TEXT  NULL,
    Detalles_adicionales  TEXT  NULL,
    CONSTRAINT PK_Procedimiento_Cuerpo PRIMARY KEY (Id_Cuerpo, Id_Procedimiento, Id_Personal),
    CONSTRAINT FK_ProcCuerpo_Cuerpo FOREIGN KEY (Id_Cuerpo)
        REFERENCES Cuerpo (Id_Cuerpo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT FK_ProcCuerpo_Procedimiento FOREIGN KEY (Id_Procedimiento)
        REFERENCES Procedimiento (Id_Procedimiento)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT FK_ProcCuerpo_Personal FOREIGN KEY (Id_Personal)
        REFERENCES Personal (Id_Personal)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Índices sobre claves foráneas

CREATE INDEX IX_Cuerpo_Estado            ON Cuerpo (Id_Estado);
CREATE INDEX IX_Personal_Trabajo         ON Personal (Id_Trabajo);
CREATE INDEX IX_ProcEquipo_Equipo        ON Procedimiento_Equipo (Id_Equipo);
CREATE INDEX IX_ProcCuerpo_Procedimiento ON Procedimiento_Cuerpo (Id_Procedimiento);
CREATE INDEX IX_ProcCuerpo_Personal      ON Procedimiento_Cuerpo (Id_Personal);