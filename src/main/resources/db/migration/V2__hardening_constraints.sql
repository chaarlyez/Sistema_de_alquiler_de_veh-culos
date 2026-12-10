-- V2 — Endurecimiento del esquema. Resuelve hallazgos de la auditoria del 2026-12-09:
--   DBA-01  no solapamiento de reservas garantizado por la base (no solo por el servicio).
--   DBA-03  indices faltantes para filtros frecuentes por cliente/estado.
--   DBA-05  sin CHECK de precio positivo ni ano razonable.
--   DBA-06  el borrado fisico era posible pese a RN15 (borrado logico).

-- DBA-05: precio estrictamente positivo y ano en un rango razonable.
ALTER TABLE vehicles ADD CONSTRAINT chk_vehicles_price_positive CHECK (price_per_day > 0);
ALTER TABLE vehicles ADD CONSTRAINT chk_vehicles_year_range CHECK (year BETWEEN 1950 AND 2100);

-- DBA-03: filtros frecuentes de reservas por cliente y por estado.
CREATE INDEX idx_reservations_customer ON reservations (customer_id);
CREATE INDEX idx_reservations_status ON reservations (status);

-- DBA-01: RN12 (no sobreventa) garantizada por la base. Dos reservas NO canceladas del mismo
-- vehiculo no pueden tener rangos de fechas que se solapen. daterange con limites '[)' hace que
-- una reserva que termina el mismo dia que empieza otra NO cuente como solapada (fin exclusivo),
-- coherente con la consulta del servicio (startDate < endDate AND endDate > startDate).
CREATE EXTENSION IF NOT EXISTS btree_gist;
ALTER TABLE reservations ADD CONSTRAINT no_overlap_reservation
    EXCLUDE USING gist (
        vehicle_id WITH =,
        daterange(start_date, end_date, '[)') WITH &&
    ) WHERE (status <> 'CANCELLED');

-- DBA-06: prohibir el borrado fisico a nivel de base (RN15). Todo se da de baja logicamente;
-- ningun DELETE debe destruir historial. El trigger BEFORE DELETE no se dispara con TRUNCATE,
-- que queda disponible solo para limpiar bases de prueba.
CREATE OR REPLACE FUNCTION block_physical_delete() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'borrado fisico prohibido (RN15): usar baja logica en %', TG_TABLE_NAME
        USING ERRCODE = 'raise_exception';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_block_delete_vehicles     BEFORE DELETE ON vehicles     FOR EACH ROW EXECUTE FUNCTION block_physical_delete();
CREATE TRIGGER trg_block_delete_customers    BEFORE DELETE ON customers    FOR EACH ROW EXECUTE FUNCTION block_physical_delete();
CREATE TRIGGER trg_block_delete_reservations BEFORE DELETE ON reservations FOR EACH ROW EXECUTE FUNCTION block_physical_delete();
CREATE TRIGGER trg_block_delete_rentals      BEFORE DELETE ON rentals      FOR EACH ROW EXECUTE FUNCTION block_physical_delete();
