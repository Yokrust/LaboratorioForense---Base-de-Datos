BEGIN;

-- 1. Estado_Cuerpo
INSERT INTO Estado_Cuerpo (Nombre_Estado, Descripcion_Estado) VALUES
                                                                  ('En ingreso', 'Cuerpo recién recibido en el laboratorio, pendiente de registro completo.'),
                                                                  ('En análisis', 'Cuerpo en proceso de autopsia o estudios periciales.'),
                                                                  ('En refrigeración', 'Cuerpo almacenado en cámara frigorífica en espera de identificación o entrega.'),
                                                                  ('Entregado', 'Cuerpo liberado y entregado formalmente a familiares o autoridad competente.'),
                                                                  ('Bajo custodia judicial', 'Cuerpo retenido por orden ministerial para diligencias adicionales.');

-- 2. Puesto_Trabajo
INSERT INTO Puesto_Trabajo (Nombre_Trabajo, Descripcion_trabajo) VALUES
                                                                     ('Médico Forense', 'Responsable de realizar necropsias y emitir dictámenes de causa de muerte.'),
                                                                     ('Perito Químico', 'Encargado de análisis toxicológicos y pruebas de laboratorio clínico-forense.'),
                                                                     ('Técnico en Autopsias', 'Asistente técnico en sala de necropsias y manejo de instrumental.'),
                                                                     ('Odontólogo Forense', 'Especialista en identificación mediante registros dentales.'),
                                                                     ('Antropólogo Forense', 'Especialista en análisis óseo y determinación de características biológicas.');

-- 3. Personal (incluye personal activo y uno con Fecha_baja para probar filtros)
INSERT INTO Personal (
    Id_Trabajo, Nombre, Apellido, Genero,
    Fecha_nacimiento, Fecha_alta, Fecha_baja,
    Cualificacion, Detalles_adicionales
) VALUES
      (1, 'Carlos', 'Mendoza', 'Masculino', '1980-04-12', '2018-02-01', NULL,
       'Especialidad en Medicina Legal y Forense', 'Turno matutino, jefe de sala.'),
      (2, 'Laura', 'Salazar', 'Femenino', '1987-09-23', '2020-06-15', NULL,
       'Maestría en Toxicología Analítica', 'Responsable de cromatografía y alcoholemia.'),
      (3, 'Miguel', 'Torres', 'Masculino', '1992-01-30', '2021-03-10', NULL,
       'Técnico Superior en Anatomía Patológica', 'Apoyo directo en necropsias.'),
      (4, 'Sofía', 'Ramírez', 'Femenino', '1985-11-05', '2019-08-20', NULL,
       'Especialidad en Odontología Forense', 'Disponibilidad por interconsulta.'),
      (5, 'Andrés', 'Navarro', 'Masculino', '1978-07-18', '2015-01-12', '2025-11-30',
       'Doctorado en Antropología Física', 'Baja por jubilación anticipada.');

-- 4. Procedimiento
INSERT INTO Procedimiento (Categoria, Detalles_procedimiento) VALUES
                                                                  ('Necropsia médico-legal', 'Examen externo e interno completo para determinar causa y manera de muerte.'),
                                                                  ('Toxicología básica', 'Toma y análisis de muestras de sangre, orina y humor vítreo.'),
                                                                  ('Identificación odontológica', 'Comparación de carta dental ante-mortem y post-mortem.'),
                                                                  ('Radiología forense', 'Estudio radiográfico de cuerpo completo para localizar proyectiles o fracturas.'),
                                                                  ('Toma de huellas y ADN', 'Recolección de muestras biológicas y dactiloscopia para identificación.');

-- 5. Equipo
INSERT INTO Equipo (Detalles, Estado, Cantidad_disponible) VALUES
                                                               ('Sierra oscilante para autopsias', 'Disponible', 3),
                                                               ('Estuche de disección quirúrgica completo', 'Disponible', 6),
                                                               ('Cromatógrafo de gases con espectrómetro de masas', 'Disponible', 1),
                                                               ('Equipo portátil de rayos X forense', 'En mantenimiento', 1),
                                                               ('Cámara fotográfica macro con escala métrica', 'Disponible', 4),
                                                               ('Centrífuga clínica refrigerada', 'Fuera de servicio', 0);

-- 6. Cuerpo (Peso > 0 en kg, Altura > 0 en metros para DECIMAL(4,2))
INSERT INTO Cuerpo (
    Id_Estado, Autopsia_realizada, Fecha_llegada, Fecha_dimision, Fecha_estimada_defuncion,
    Genero, Peso, Altura, Descripcion_fisica, Causa_muerte, Origen_cuerpo, Diagnostico, Detalles_adicionales
) VALUES
      (2, TRUE, '2026-11-28 08:30:00', NULL, '2026-11-28 03:00:00',
       'Masculino', 76.40, 1.75, 'Complexión media, tatuaje en antebrazo derecho, cabello corto oscuro.',
       'Traumatismo craneoencefálico severo', 'Vía pública, Col. Centro',
       'Hematoma subdural agudo compatible con impacto de alta energía.', 'Caso abierto con carpeta de investigación.'),

      (3, FALSE, '2026-11-29 14:15:00', NULL, '2026-11-29 09:00:00',
       'Femenino', 61.20, 1.62, 'Complexión delgada, cicatriz quirúrgica en rodilla izquierda.',
       'Pendiente de necropsia', 'Hospital General',
       'En espera de resultados toxicológicos.', 'Familiares notificados para reconocimiento.'),

      (4, TRUE, '2026-11-20 10:00:00', '2026-11-25 16:45:00', '2026-11-19 22:30:00',
       'Masculino', 82.10, 1.80, 'Complexión robusta, barba recortada, sin señas particulares visibles.',
       'Infarto agudo de miocardio', 'Domicilio particular, Zona Norte',
       'Oclusión coronaria completa, muerte natural.', 'Entregado con acta de defunción y oficio de liberación.'),

      (1, FALSE, '2026-12-01 21:10:00', NULL, '2026-12-01 18:00:00',
       'No especificado', 54.00, 1.58, 'Estado de conservación inicial adecuado, vestimenta oscura.',
       'Por determinar', 'Carretera estatal km 14',
       NULL, 'Ingresado como no identificado.'),

      (5, TRUE, '2026-11-24 11:20:00', NULL, '2026-11-22 15:00:00',
       'Femenino', 68.50, 1.68, 'Cabello castaño largo, lunar visible en mejilla derecha.',
       'Intoxicación aguda por monóxido de carbono', 'Inmueble incendiado, Col. Industrial',
       'Niveles elevados de carboxihemoglobina en sangre.', 'Retenido por solicitud de fiscalía.');

-- 7. Procedimiento_Equipo (N:M Procedimiento - Equipo)
INSERT INTO Procedimiento_Equipo (Id_Procedimiento, Id_Equipo, Cantidad_equipo) VALUES
                                                                                    (1, 1, 1), -- Necropsia -> Sierra oscilante
                                                                                    (1, 2, 1), -- Necropsia -> Estuche de disección
                                                                                    (1, 5, 1), -- Necropsia -> Cámara fotográfica
                                                                                    (2, 3, 1), -- Toxicología -> Cromatógrafo
                                                                                    (3, 5, 1), -- Odontológica -> Cámara fotográfica
                                                                                    (4, 4, 1); -- Radiología -> Rayos X

-- 8. Procedimiento_Cuerpo (Cuerpo - Procedimiento - Personal)
INSERT INTO Procedimiento_Cuerpo (Id_Cuerpo, Id_Procedimiento, Id_Personal, Resultados, Detalles_adicionales) VALUES
                                                                                                                  (1, 1, 1, 'Se confirma traumatismo craneoencefálico como causa directa de muerte.', 'Asistido en sala 1.'),
                                                                                                                  (1, 5, 3, 'Huellas dactilares levantadas e ingresadas al sistema.', 'Calidad óptima para cotejo.'),
                                                                                                                  (2, 2, 2, 'Muestras procesadas; resultados preliminares negativos a etanol.', 'Pendiente panel de fármacos.'),
                                                                                                                  (3, 1, 1, 'Hallazgos compatibles con cardiopatía isquémica aguda.', 'Sin signos de violencia externa.'),
                                                                                                                  (5, 2, 2, 'Carboxihemoglobina al 62%.', 'Muestra de sangre periférica conservada.');

COMMIT;