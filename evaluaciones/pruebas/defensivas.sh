#!/usr/bin/env bash
# Pruebas defensivas D-01..D-16 (versión Linux/bash del plan del instructor, que estaba en
# PowerShell). SOLO LOCAL: corre contra http://localhost:8080 y la base de desarrollo.
# Requisitos: la app levantada en :8080 y psql apuntando a la base de pruebas.
#
#   bash evaluaciones/pruebas/defensivas.sh
#
# Variables opcionales: BASE (URL), DB (nombre base), PGUSER/PGPASSWORD/PGHOST.
set -u
BASE="${BASE:-http://localhost:8080}"
DB="${DB:-velorent_test}"
export PGPASSWORD="${PGPASSWORD:-postgres}"
PGU="${PGUSER:-postgres}"; PGH="${PGHOST:-localhost}"
psql() { command psql -h "$PGH" -U "$PGU" -d "$DB" "$@"; }
code() { curl -s -o /dev/null -w "%{http_code}" "$@"; }

echo "== D-01 rate limit formulario público (límite por minuto) =="
for i in $(seq 1 15); do printf '%s ' "$(code "$BASE/api/public/available-vehicles?startDate=2027-04-01&endDate=2027-04-05")"; done; echo

echo "== D-02 mass assignment (id/status/totalAmount deben ignorarse) =="
curl -s -X POST "$BASE/api/reservations" -H 'Content-Type: application/json' \
  -d '{"id":9999,"status":"CONFIRMED","totalAmount":1,"vehicleId":1,"customerId":1,"startDate":"2028-01-20","endDate":"2028-01-22"}'; echo

echo "== D-05 doble reserva solapada vía API (409 esperado) =="
echo "1a: $(code -X POST "$BASE/api/reservations" -H 'Content-Type: application/json' -d '{"vehicleId":3,"customerId":1,"startDate":"2028-07-01","endDate":"2028-07-05"}')"
echo "2a: $(code -X POST "$BASE/api/reservations" -H 'Content-Type: application/json' -d '{"vehicleId":3,"customerId":2,"startDate":"2028-07-03","endDate":"2028-07-07"}')"

echo "== D-08 validación (400 esperado en los tres) =="
echo "precio<0:  $(code -X POST "$BASE/api/vehicles" -H 'Content-Type: application/json' -d '{"licensePlate":"ZZ900ZZ","brand":"T","model":"X","year":2020,"type":"Economico","pricePerDay":-5}')"
echo "año 1800:  $(code -X POST "$BASE/api/vehicles" -H 'Content-Type: application/json' -d '{"licensePlate":"ZZ901ZZ","brand":"T","model":"X","year":1800,"type":"Economico","pricePerDay":100}')"
echo "fechas <>: $(code -X POST "$BASE/api/reservations" -H 'Content-Type: application/json' -d '{"vehicleId":1,"customerId":1,"startDate":"2028-03-10","endDate":"2028-03-05"}')"

echo "== D-12 cabeceras de seguridad =="
curl -s -D - -o /dev/null "$BASE/api/vehicles" | grep -iE "X-Content-Type-Options|X-Frame-Options|Referrer-Policy|Content-Security-Policy"

echo "== D-13/D-14/D-15/D-16 a nivel base (ERROR esperado en cada uno) =="
psql -c "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date) VALUES (1,1,'2029-05-10','2029-05-01');" 2>&1 | grep -i ERROR
psql -c "INSERT INTO vehicles(license_plate,brand,model,year,type,price_per_day) VALUES ('RR900RR','X','Y',1800,'Economico',-500);" 2>&1 | grep -i ERROR
psql -c "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date,status) VALUES (5,1,'2029-06-01','2029-06-10','CONFIRMED');" >/dev/null 2>&1
psql -c "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date,status) VALUES (5,2,'2029-06-05','2029-06-12','CONFIRMED');" 2>&1 | grep -i ERROR
psql -c "DELETE FROM reservations WHERE id=(SELECT min(id) FROM reservations);" 2>&1 | grep -i ERROR

echo "== fin =="
