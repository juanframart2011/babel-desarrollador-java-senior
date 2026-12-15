CREATE TABLE employees (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    first_name       VARCHAR(50)  NOT NULL,
    middle_name      VARCHAR(50),
    last_name        VARCHAR(50)  NOT NULL,
    second_last_name VARCHAR(50),
    age              INT          NOT NULL,
    gender           VARCHAR(10)  NOT NULL,
    birth_date       DATE         NOT NULL,
    position         VARCHAR(100) NOT NULL,
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NULL,
    active           BOOLEAN      NOT NULL,
    version          BIGINT       NOT NULL,
    CONSTRAINT pk_employees PRIMARY KEY (id),
    CONSTRAINT ck_employees_age CHECK (age BETWEEN 18 AND 100),
    CONSTRAINT ck_employees_gender CHECK (gender IN ('MALE', 'FEMALE'))
);

CREATE INDEX idx_employees_first_name ON employees (first_name);
CREATE INDEX idx_employees_last_name ON employees (last_name);
