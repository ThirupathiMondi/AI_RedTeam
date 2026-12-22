-- Bootstrap only the private migration login. Application DDL belongs to Flyway.
DO $$
BEGIN
    EXECUTE format('CREATE ROLE migration_owner LOGIN PASSWORD %L',
                   trim(pg_read_file('/run/secrets/db_password')));
END $$;
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO migration_owner;
