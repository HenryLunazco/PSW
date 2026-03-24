-- Database script for TechTrend Pagos microservice
-- Enriched version with UUID for IDs

CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    cart_id UUID NOT NULL,
    total_amount NUMERIC(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(30),
    transaction_code VARCHAR(50) UNIQUE,
    currency CHAR(3) DEFAULT 'PEN',
    failure_reason TEXT
);


-- Comments to identify fields:
-- status: APROBADO | PENDIENTE | RECHAZADO
-- payment_method: TARJETA | TRANSFERENCIA | EFECTIVO
-- currency: PEN | USD
