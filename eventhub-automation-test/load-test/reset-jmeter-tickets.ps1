param(
    [int]$Tickets = 1000,
    [ValidateSet("docker", "local")]
    [string]$Mode = "docker"
)

$ErrorActionPreference = "Stop"
$sql = @"
DELETE FROM booking_items
WHERE ticket_types_id = 62
  AND bookings_id IN (SELECT id FROM bookings WHERE status = 'PENDING' AND events_id = 21);

DELETE FROM bookings
WHERE status = 'PENDING' AND events_id = 21;

UPDATE ticket_types
SET quantity = GREATEST(quantity, $Tickets),
    remaining_quantity = $Tickets,
    reserved_quantity = 0
WHERE id = 62;

SELECT e.id AS event_id, e.name AS event_name, tt.id AS ticket_type_id, tt.name AS ticket_name,
       tt.quantity, tt.remaining_quantity, tt.reserved_quantity
FROM events e
JOIN ticket_types tt ON tt.events_id = e.id
WHERE tt.id = 62;
"@

if ($Mode -eq "docker") {
    docker exec eventhub-postgres-1 psql -U postgres -d eventhub_db -c $sql
} else {
    $env:PGPASSWORD = "30032004"
    psql -h localhost -p 5432 -U postgres -d eventhub_db -c $sql
}

