-- =====================================================================
-- Run ONCE on employeedata3 (in DBeaver: open this file, press Alt+X).
-- It only ADDS what the app needs. It does not delete or change your existing data.
-- =====================================================================

-- 1) Lookup tables for addresses (third normal form)
CREATE TABLE IF NOT EXISTS states (
    stateID INT AUTO_INCREMENT PRIMARY KEY,
    abbrev  CHAR(2) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS cities (
    cityID    INT AUTO_INCREMENT PRIMARY KEY,
    city_name VARCHAR(25) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS addresses (
    addressID INT AUTO_INCREMENT PRIMARY KEY,
    street    VARCHAR(100) NOT NULL,
    cityID    INT NOT NULL,
    stateID   INT NOT NULL,
    zip       VARCHAR(10) NOT NULL,
    CONSTRAINT uq_address UNIQUE (street, cityID, stateID, zip),
    FOREIGN KEY (cityID)  REFERENCES cities(cityID),
    FOREIGN KEY (stateID) REFERENCES states(stateID)
);

INSERT IGNORE INTO states (abbrev) VALUES
('AL'),('AK'),('AZ'),('AR'),('CA'),('CO'),('CT'),('DE'),('FL'),('GA'),('HI'),('ID'),('IL'),('IN'),('IA'),('KS'),('KY'),('LA'),('ME'),('MD'),('MA'),('MI'),('MN'),('MS'),('MO'),('MT'),('NE'),('NV'),('NH'),('NJ'),('NM'),('NY'),('NC'),('ND'),('OH'),('OK'),('OR'),('PA'),('RI'),('SC'),('SD'),('TN'),('TX'),('UT'),('VT'),('VA'),('WA'),('WV'),('WI'),('WY');

-- 2) New demographic columns on employees (existing rows get NULL; fill them in through the app)
ALTER TABLE employees
    ADD COLUMN DOB DATE NULL,
    ADD COLUMN mobile_phone VARCHAR(15) NULL,
    ADD COLUMN emergency_contact_name VARCHAR(60) NULL,
    ADD COLUMN emergency_contact_phone VARCHAR(15) NULL,
    ADD COLUMN addressID INT NULL,
    ADD CONSTRAINT fk_employees_address FOREIGN KEY (addressID) REFERENCES addresses(addressID);

-- 3) Logins for the app (instead of everyone using the MySQL root account)
CREATE TABLE IF NOT EXISTS users (
    userID        INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64)    NOT NULL,   -- salted PBKDF2-SHA256 hash, never the plain password
    salt          CHAR(32)    NOT NULL,
    role          ENUM('HR_ADMIN','EMPLOYEE') NOT NULL,
    empid         INT NULL,
    FOREIGN KEY (empid) REFERENCES employees(empid)
);

-- HR admin login:  admin / Admin@123
INSERT IGNORE INTO users (username, password_hash, salt, role, empid) VALUES
('admin', 'ed13b90190902ca051889cfca9c91ca6c2d1b8c486d7ace1e79e028019fdc27b', 'a3f1c29b7e4d5a6081f2c3d4e5f60718', 'HR_ADMIN', NULL);

-- Employee login:  employee1 / Pass@123, linked to empid 1.
-- Change the 1 at the end to a real empid; copy the line (with a new username) for more employees.
INSERT IGNORE INTO users (username, password_hash, salt, role, empid) VALUES
('employee1', 'ffe3a881cf3898b70fd4857c82d7f33302a4d71757c702b9eb17f70971d3826b', 'a3f1c29b7e4d5a6081f2c3d4e5f60718', 'EMPLOYEE', 1);
