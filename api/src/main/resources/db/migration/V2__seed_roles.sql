-- =====================================================================
-- WildCore - V2: Roles base del sistema (RBAC - RNF03)
-- =====================================================================
INSERT INTO rol (nombre, descripcion)
SELECT 'ADMINISTRADOR', 'Supervisa personal, roles, catalogos, inventario, reportes, indicadores y auditoria'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'ADMINISTRADOR');

INSERT INTO rol (nombre, descripcion)
SELECT 'RESCATISTA', 'Atiende alertas de rescate y registra capturas de fauna silvestre en campo'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'RESCATISTA');

INSERT INTO rol (nombre, descripcion)
SELECT 'VETERINARIO', 'Gestiona admision, historia clinica, evolucion, tratamientos, traslados y desenlaces'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'VETERINARIO');

INSERT INTO rol (nombre, descripcion)
SELECT 'CUIDADOR', 'Registra alimentacion y cuidados diarios y consulta tratamientos pendientes'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'CUIDADOR');
