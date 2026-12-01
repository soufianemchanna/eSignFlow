ALTER TABLE signers
    ADD civility VARCHAR(255);

ALTER TABLE signers
    ADD first_name VARCHAR(255);

ALTER TABLE signers
    ADD last_name VARCHAR(255);

ALTER TABLE signers
    ALTER COLUMN civility SET NOT NULL;

ALTER TABLE users
    ADD civility VARCHAR(255);

ALTER TABLE users
    ALTER COLUMN civility SET NOT NULL;

ALTER TABLE signers
    ALTER COLUMN first_name SET NOT NULL;

ALTER TABLE signers
    ALTER COLUMN last_name SET NOT NULL;

ALTER TABLE signers
    DROP COLUMN name;