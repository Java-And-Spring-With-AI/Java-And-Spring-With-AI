CREATE TABLE refunds (
    refund_id VARCHAR(7) PRIMARY KEY,
    status VARCHAR(20) NOT NULL
);

INSERT INTO refunds (refund_id, status) VALUES
    ('RF-1042', 'PROCESSING'),
    ('RF-1043', 'COMPLETED');