# Liaqaty database setup

## First run on each teammate's computer
1. Install and start MySQL Server.
2. Make sure the MySQL account can create databases.
3. Set the environment variables `DB_USERNAME` and `DB_PASSWORD`, or update the local values in `application.properties` (do not commit real passwords).
4. Run the Spring Boot application. `createDatabaseIfNotExist=true` creates `liaqaty_db`; Hibernate creates/updates tables from the Java entities; `data.sql` inserts the shared roles, achievements, exercises and workouts.
5. Register a new account from the website. User accounts and personal activity are not included in the shared seed data.

## Included starter data
- 2 roles: `ROLE_USER` and `ROLE_ADMIN`
- 5 achievements
- 26 exercises: 18 `Workout` and 8 `Warm-up`
- 26 workout catalog records

The seed script is safe to run on each startup: it ignores already-present primary keys and checks role names before inserting. It does not drop tables or insert user accounts, workout logs, user achievements, achievement awards, or workout-exercise links.

## Important
- MySQL Server must be installed and running; the application does not install MySQL itself.
- Each teammate must use their own local MySQL credentials.
- Do not share a SQL dump containing personal accounts or passwords.
