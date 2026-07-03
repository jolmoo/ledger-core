INSERT INTO accounts (account_id, iban, balance, currency, status)
VALUES ('acc_11111', 'ES2111111111111111111111', 1000.00, 'EUR', 'ACTIVE')
    ON CONFLICT (account_id) DO NOTHING;

INSERT INTO accounts (account_id, iban, balance, currency, status)
VALUES ('acc_22222', 'ES2122222222222222222222', 500.00, 'EUR', 'ACTIVE')
    ON CONFLICT (account_id) DO NOTHING;