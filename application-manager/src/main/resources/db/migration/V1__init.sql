CREATE TABLE loan_application (
    id UUID PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    term INTEGER NOT NULL,
    income NUMERIC(19, 2) NOT NULL,
    current_load NUMERIC(19, 2) NOT NULL,
    rating INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL
);