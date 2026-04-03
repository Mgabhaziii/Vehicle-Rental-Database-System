-- ============================================================
--  Vehicle Rental Management System 
-- ============================================================

DROP DATABASE IF EXISTS vrms;
CREATE DATABASE vrms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vrms;

-- ============================================================
-- 1. REGION
-- ============================================================
CREATE TABLE REGION (
    RegionID       INT AUTO_INCREMENT PRIMARY KEY,
    RegionName     VARCHAR(100) NOT NULL,
    Country        VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    Cities         TEXT         NOT NULL,
    CONSTRAINT chk_region_name CHECK (CHAR_LENGTH(RegionName) >= 2)
);

-- ============================================================
-- 2. BRANCH
-- ============================================================
CREATE TABLE BRANCH (
    BranchID       INT AUTO_INCREMENT PRIMARY KEY,
    RegionID       INT          NOT NULL,
    Location       VARCHAR(255) NOT NULL,
    ContactNumber  VARCHAR(20)  NOT NULL,
    NumEmployees   INT          NOT NULL DEFAULT 0,
    CONSTRAINT chk_employees CHECK (NumEmployees >= 0),
    CONSTRAINT fk_branch_region FOREIGN KEY (RegionID)
        REFERENCES REGION(RegionID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 3. RENTAL_AGENT
-- ============================================================
CREATE TABLE RENTAL_AGENT (
    AgentID    INT AUTO_INCREMENT PRIMARY KEY,
    BranchID   INT          NOT NULL,
    Name       VARCHAR(100) NOT NULL,
    Email      VARCHAR(100) NOT NULL UNIQUE,
    Phone      VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_agent_branch FOREIGN KEY (BranchID)
        REFERENCES BRANCH(BranchID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 4. SUPPLIER
-- ============================================================
CREATE TABLE SUPPLIER (
    SupplierID     INT AUTO_INCREMENT PRIMARY KEY,
    Name           VARCHAR(150) NOT NULL,
    Address        VARCHAR(255) NOT NULL,
    ContactDetails VARCHAR(100) NOT NULL
);

-- ============================================================
-- 5. FLEET_MANAGER
-- ============================================================
CREATE TABLE FLEET_MANAGER (
    FleetManagerID INT AUTO_INCREMENT PRIMARY KEY,
    Name           VARCHAR(100) NOT NULL,
    HireDate       DATE         NOT NULL,
    FleetSize      INT          NOT NULL DEFAULT 0,
    CONSTRAINT chk_fleet_size CHECK (FleetSize >= 0)
);

-- ============================================================
-- 6. MAINTENANCE_STAFF
-- ============================================================
CREATE TABLE MAINTENANCE_STAFF (
    StaffID   INT AUTO_INCREMENT PRIMARY KEY,
    Name      VARCHAR(100) NOT NULL,
    Role      VARCHAR(50)  NOT NULL DEFAULT 'Technician',
    HireDate  DATE         NOT NULL
);

-- ============================================================
-- 7. CUSTOMER (Supertype)
-- ============================================================
CREATE TABLE CUSTOMER (
    CustomerID   INT AUTO_INCREMENT PRIMARY KEY,
    Name         VARCHAR(100) NOT NULL,
    Phone        VARCHAR(20)  NOT NULL,
    Email        VARCHAR(100) NOT NULL UNIQUE,
    Address      VARCHAR(255) NOT NULL,
    RegDateTime  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CustomerType ENUM('Individual','Corporate','VIP') NOT NULL,
    CONSTRAINT chk_email CHECK (Email LIKE '%@%.%')
);

-- ============================================================
-- 8. INDIVIDUAL_CUSTOMER (Subtype)
-- ============================================================
CREATE TABLE INDIVIDUAL_CUSTOMER (
    IndividualID INT AUTO_INCREMENT PRIMARY KEY,
    CustomerID   INT  NOT NULL UNIQUE,
    DOB          DATE NOT NULL,
    CONSTRAINT chk_dob CHECK (DOB < '2100-01-01'),  -- DOB must be a valid past/present date
    CONSTRAINT fk_indiv_cust FOREIGN KEY (CustomerID)
        REFERENCES CUSTOMER(CustomerID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 9. CORPORATE_CUSTOMER (Subtype)
-- ============================================================
CREATE TABLE CORPORATE_CUSTOMER (
    CorporateID INT AUTO_INCREMENT PRIMARY KEY,
    CustomerID  INT          NOT NULL UNIQUE,
    CompanyName VARCHAR(150) NOT NULL,
    TaxID       VARCHAR(50)  NOT NULL UNIQUE,
    CONSTRAINT fk_corp_cust FOREIGN KEY (CustomerID)
        REFERENCES CUSTOMER(CustomerID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 10. VIP_CUSTOMER (Subtype)
-- ============================================================
CREATE TABLE VIP_CUSTOMER (
    VIPID           INT AUTO_INCREMENT PRIMARY KEY,
    CustomerID      INT  NOT NULL UNIQUE,
    MembershipLevel ENUM('Silver','Gold','Platinum') NOT NULL DEFAULT 'Silver',
    CONSTRAINT fk_vip_cust FOREIGN KEY (CustomerID)
        REFERENCES CUSTOMER(CustomerID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 11. LOYALTY_PROGRAM
-- ============================================================
CREATE TABLE LOYALTY_PROGRAM (
    LoyaltyID        INT AUTO_INCREMENT PRIMARY KEY,
    VIPID            INT            NOT NULL UNIQUE,
    MembershipLevel  ENUM('Silver','Gold','Platinum') NOT NULL DEFAULT 'Silver',
    PointsAccumulated INT           NOT NULL DEFAULT 0,
    RewardsRedeemed  DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_points    CHECK (PointsAccumulated >= 0),
    CONSTRAINT chk_rewards   CHECK (RewardsRedeemed >= 0),
    CONSTRAINT fk_loyalty_vip FOREIGN KEY (VIPID)
        REFERENCES VIP_CUSTOMER(VIPID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 12. VEHICLE (Supertype)
-- ============================================================
CREATE TABLE VEHICLE (
    VehicleID       INT AUTO_INCREMENT PRIMARY KEY,
    Brand           VARCHAR(50)  NOT NULL,
    Model           VARCHAR(50)  NOT NULL,
    LicensePlate    VARCHAR(20)  NOT NULL UNIQUE,
    DailyRate       DECIMAL(10,2) NOT NULL,
    YearOfManuf     YEAR         NOT NULL,
    VehicleType     ENUM('Car','Motorcycle','Van','Truck') NOT NULL,
    SupplierID      INT          DEFAULT NULL,
    FleetManagerID  INT          DEFAULT NULL,
    CONSTRAINT chk_daily_rate  CHECK (DailyRate > 0),
    CONSTRAINT chk_year        CHECK (YearOfManuf >= 1990),
    CONSTRAINT fk_veh_supplier FOREIGN KEY (SupplierID)
        REFERENCES SUPPLIER(SupplierID) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_veh_fleet    FOREIGN KEY (FleetManagerID)
        REFERENCES FLEET_MANAGER(FleetManagerID) ON DELETE SET NULL ON UPDATE CASCADE
);

-- ============================================================
-- 13. CAR (Subtype)
-- ============================================================
CREATE TABLE CAR (
    CarID      INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID  INT NOT NULL UNIQUE,
    NumSeats   TINYINT NOT NULL DEFAULT 5,
    FuelType   ENUM('Petrol','Diesel','Electric','Hybrid') NOT NULL DEFAULT 'Petrol',
    CONSTRAINT chk_seats CHECK (NumSeats > 0),
    CONSTRAINT fk_car_veh FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 14. MOTORCYCLE (Subtype)
-- ============================================================
CREATE TABLE MOTORCYCLE (
    MotorcycleID   INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID      INT           NOT NULL UNIQUE,
    EngineCapacity DECIMAL(6,2)  NOT NULL,
    CONSTRAINT chk_engine CHECK (EngineCapacity > 0),
    CONSTRAINT fk_moto_veh FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 15. VAN (Subtype)
-- ============================================================
CREATE TABLE VAN (
    VanID        INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID    INT          NOT NULL UNIQUE,
    StorageSpace DECIMAL(8,2) NOT NULL,
    CONSTRAINT chk_storage CHECK (StorageSpace > 0),
    CONSTRAINT fk_van_veh FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 16. TRUCK (Subtype)
-- ============================================================
CREATE TABLE TRUCK (
    TruckID      INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID    INT           NOT NULL UNIQUE,
    LoadCapacity DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_load CHECK (LoadCapacity > 0),
    CONSTRAINT fk_truck_veh FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 17. MAINTENANCE
-- ============================================================
CREATE TABLE MAINTENANCE (
    MaintenanceID   INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID       INT           NOT NULL,
    MaintenanceDate DATE          NOT NULL,
    Cost            DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    Description     TEXT          NOT NULL,
    CONSTRAINT chk_maint_cost CHECK (Cost >= 0),
    CONSTRAINT fk_maint_veh FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 18. INSPECTION
-- ============================================================
CREATE TABLE INSPECTION (
    InspectionID    INT AUTO_INCREMENT PRIMARY KEY,
    VehicleID       INT  NOT NULL,
    StaffID         INT  NOT NULL,
    InspectionDate  DATE NOT NULL,
    ConditionReport TEXT NOT NULL,
    CONSTRAINT fk_insp_veh   FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_insp_staff FOREIGN KEY (StaffID)
        REFERENCES MAINTENANCE_STAFF(StaffID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 19. PROMOTION
-- ============================================================
CREATE TABLE PROMOTION (
    PromoID        INT AUTO_INCREMENT PRIMARY KEY,
    PromoType      ENUM('Seasonal','Loyalty','Corporate','Referral') NOT NULL DEFAULT 'Seasonal',
    StartDate      DATE          NOT NULL,
    EndDate        DATE          NOT NULL,
    DiscountAmount DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_promo_dates    CHECK (EndDate >= StartDate),
    CONSTRAINT chk_promo_discount CHECK (DiscountAmount BETWEEN 0 AND 100)
);

-- ============================================================
-- 20. RENTAL
-- ============================================================
CREATE TABLE RENTAL (
    RentalID   INT AUTO_INCREMENT PRIMARY KEY,
    CustomerID INT            NOT NULL,
    AgentID    INT            NOT NULL,
    StartDate  DATE           NOT NULL,
    EndDate    DATE           NOT NULL,
    Status     ENUM('Active','Completed','Cancelled','Overdue') NOT NULL DEFAULT 'Active',
    TotalCost  DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_rental_dates CHECK (EndDate >= StartDate),
    CONSTRAINT chk_total_cost   CHECK (TotalCost >= 0),
    CONSTRAINT fk_rental_cust  FOREIGN KEY (CustomerID)
        REFERENCES CUSTOMER(CustomerID) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_rental_agent FOREIGN KEY (AgentID)
        REFERENCES RENTAL_AGENT(AgentID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 21. RENTAL_VEHICLE (M:N Associative)
-- ============================================================
CREATE TABLE RENTAL_VEHICLE (
    RentalID  INT NOT NULL,
    VehicleID INT NOT NULL,
    PRIMARY KEY (RentalID, VehicleID),
    CONSTRAINT fk_rv_rental  FOREIGN KEY (RentalID)
        REFERENCES RENTAL(RentalID) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rv_vehicle FOREIGN KEY (VehicleID)
        REFERENCES VEHICLE(VehicleID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 22. PAYMENT
-- ============================================================
CREATE TABLE PAYMENT (
    PaymentID       INT AUTO_INCREMENT PRIMARY KEY,
    RentalID        INT           NOT NULL,
    Amount          DECIMAL(12,2) NOT NULL,
    PaymentDate     DATE          NOT NULL,
    ReferenceNumber VARCHAR(50)   NOT NULL UNIQUE,
    PaymentType     ENUM('Upfront','Installment') NOT NULL DEFAULT 'Upfront',
    CONSTRAINT chk_payment_amt CHECK (Amount > 0),
    CONSTRAINT fk_pay_rental FOREIGN KEY (RentalID)
        REFERENCES RENTAL(RentalID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- 23. LATE_RETURN
-- ============================================================
CREATE TABLE LATE_RETURN (
    LateReturnID     INT AUTO_INCREMENT PRIMARY KEY,
    RentalID         INT           NOT NULL UNIQUE,
    ActualReturnDate DATE          NOT NULL,
    DaysOverdue      INT           NOT NULL,
    PenaltyAmount    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_days_overdue CHECK (DaysOverdue > 0),
    CONSTRAINT chk_penalty      CHECK (PenaltyAmount >= 0),
    CONSTRAINT fk_late_rental  FOREIGN KEY (RentalID)
        REFERENCES RENTAL(RentalID) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- 24. RENTAL_PROMOTION (Associative)
-- ============================================================
CREATE TABLE RENTAL_PROMOTION (
    RentalPromoID   INT AUTO_INCREMENT PRIMARY KEY,
    RentalID        INT  NOT NULL,
    CustomerID      INT  NOT NULL,
    PromoID         INT  NOT NULL,
    ApplicationDate DATE NOT NULL,
    CONSTRAINT fk_rp_rental   FOREIGN KEY (RentalID)
        REFERENCES RENTAL(RentalID) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rp_customer FOREIGN KEY (CustomerID)
        REFERENCES CUSTOMER(CustomerID) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_rp_promo    FOREIGN KEY (PromoID)
        REFERENCES PROMOTION(PromoID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
--  STORED PROCEDURE 1: sp_create_rental
--  Creates a new rental, links vehicles, and calculates
--  initial total cost based on vehicle daily rates.
-- ============================================================
DELIMITER $$

CREATE PROCEDURE sp_create_rental(
    IN p_customerID   INT,
    IN p_agentID      INT,
    IN p_startDate    DATE,
    IN p_endDate      DATE,
    IN p_vehicleIDs   TEXT   -- comma-separated vehicle IDs
)
BEGIN
    DECLARE v_rentalID   INT;
    DECLARE v_totalCost  DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_days       INT;
    DECLARE v_rate       DECIMAL(10,2);
    DECLARE v_vid        INT;
    DECLARE v_pos        INT DEFAULT 1;
    DECLARE v_token      VARCHAR(20);
    DECLARE v_remaining  TEXT;

    SET v_days = DATEDIFF(p_endDate, p_startDate);
    IF v_days <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'End date must be after start date.';
    END IF;

    INSERT INTO RENTAL (CustomerID, AgentID, StartDate, EndDate, Status, TotalCost)
    VALUES (p_customerID, p_agentID, p_startDate, p_endDate, 'Active', 0.00);
    SET v_rentalID = LAST_INSERT_ID();

    -- Parse comma-separated vehicle IDs
    SET v_remaining = CONCAT(p_vehicleIDs, ',');
    WHILE LOCATE(',', v_remaining) > 0 DO
        SET v_token = TRIM(SUBSTRING_INDEX(v_remaining, ',', 1));
        SET v_remaining = SUBSTRING(v_remaining, LOCATE(',', v_remaining) + 1);
        IF v_token != '' THEN
            SET v_vid = CAST(v_token AS UNSIGNED);
            SELECT DailyRate INTO v_rate FROM VEHICLE WHERE VehicleID = v_vid;
            INSERT INTO RENTAL_VEHICLE (RentalID, VehicleID) VALUES (v_rentalID, v_vid);
            SET v_totalCost = v_totalCost + (v_rate * v_days);
        END IF;
    END WHILE;

    UPDATE RENTAL SET TotalCost = v_totalCost WHERE RentalID = v_rentalID;

    SELECT v_rentalID AS NewRentalID, v_totalCost AS CalculatedCost;
END$$

-- ============================================================
--  STORED PROCEDURE 2: sp_process_late_return
--  Records a late vehicle return, calculates penalty, and
--  updates rental status to Overdue/Completed accordingly.
-- ============================================================
CREATE PROCEDURE sp_process_late_return(
    IN p_rentalID        INT,
    IN p_actualReturnDate DATE
)
BEGIN
    DECLARE v_endDate      DATE;
    DECLARE v_daysOverdue  INT;
    DECLARE v_penalty      DECIMAL(10,2);
    DECLARE v_dailyRate    DECIMAL(10,2);
    DECLARE v_penaltyRate  DECIMAL(4,2) DEFAULT 1.5; -- 1.5x daily rate per day

    SELECT EndDate INTO v_endDate FROM RENTAL WHERE RentalID = p_rentalID;

    IF p_actualReturnDate <= v_endDate THEN
        UPDATE RENTAL SET Status = 'Completed' WHERE RentalID = p_rentalID;
        SELECT 0 AS DaysOverdue, 0.00 AS PenaltyAmount, 'On time — no penalty.' AS Message;
    ELSE
        SET v_daysOverdue = DATEDIFF(p_actualReturnDate, v_endDate);

        -- Average daily rate from all vehicles in the rental
        SELECT AVG(v.DailyRate) INTO v_dailyRate
        FROM RENTAL_VEHICLE rv
        JOIN VEHICLE v ON rv.VehicleID = v.VehicleID
        WHERE rv.RentalID = p_rentalID;

        SET v_penalty = v_dailyRate * v_penaltyRate * v_daysOverdue;

        INSERT INTO LATE_RETURN (RentalID, ActualReturnDate, DaysOverdue, PenaltyAmount)
        VALUES (p_rentalID, p_actualReturnDate, v_daysOverdue, v_penalty)
        ON DUPLICATE KEY UPDATE
            ActualReturnDate = p_actualReturnDate,
            DaysOverdue = v_daysOverdue,
            PenaltyAmount = v_penalty;

        UPDATE RENTAL SET Status = 'Completed',
            TotalCost = TotalCost + v_penalty
        WHERE RentalID = p_rentalID;

        SELECT v_daysOverdue AS DaysOverdue, v_penalty AS PenaltyAmount,
               'Late return penalty applied.' AS Message;
    END IF;
END$$

-- ============================================================
--  TRIGGER 1: trg_after_rental_insert
--  After a rental is created, if the customer is VIP,
--  award loyalty points (1 point per R10 estimated cost).
-- ============================================================
CREATE TRIGGER trg_after_rental_insert
AFTER INSERT ON RENTAL
FOR EACH ROW
BEGIN
    DECLARE v_vipID     INT DEFAULT NULL;
    DECLARE v_points    INT;

    SELECT v.VIPID INTO v_vipID
    FROM VIP_CUSTOMER v
    WHERE v.CustomerID = NEW.CustomerID
    LIMIT 1;

    IF v_vipID IS NOT NULL THEN
        SET v_points = FLOOR(NEW.TotalCost / 10);
        UPDATE LOYALTY_PROGRAM
        SET PointsAccumulated = PointsAccumulated + v_points
        WHERE VIPID = v_vipID;
    END IF;
END$$

-- ============================================================
--  TRIGGER 2: trg_before_vehicle_delete
--  Prevents deletion of a vehicle that has active rentals.
-- ============================================================
CREATE TRIGGER trg_before_vehicle_delete
BEFORE DELETE ON VEHICLE
FOR EACH ROW
BEGIN
    DECLARE v_count INT;

    SELECT COUNT(*) INTO v_count
    FROM RENTAL_VEHICLE rv
    JOIN RENTAL r ON rv.RentalID = r.RentalID
    WHERE rv.VehicleID = OLD.VehicleID
      AND r.Status = 'Active';

    IF v_count > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cannot delete vehicle: it is currently on an active rental.';
    END IF;
END$$

DELIMITER ;

-- ============================================================
--  SAMPLE DATA
-- ============================================================

-- Regions
INSERT INTO REGION (RegionName, Country, Cities) VALUES
('KwaZulu-Natal', 'South Africa', 'Durban, Pietermaritzburg, Richards Bay'),
('Gauteng',        'South Africa', 'Johannesburg, Pretoria, Sandton'),
('Western Cape',   'South Africa', 'Cape Town, Stellenbosch, George');

-- Branches
INSERT INTO BRANCH (RegionID, Location, ContactNumber, NumEmployees) VALUES
(1, '123 Smith Street, Durban CBD, 4001',         '031-555-0101', 12),
(1, '45 Pine Street, Pietermaritzburg, 3200',      '033-555-0202', 7),
(2, '7 Sandton Drive, Sandton, 2196',              '011-555-0303', 18),
(3, 'Shop 5, V&A Waterfront, Cape Town, 8001',     '021-555-0404', 10);

-- Fleet Managers
INSERT INTO FLEET_MANAGER (Name, HireDate, FleetSize) VALUES
('James Nkosi',    '2015-03-10', 25),
('Priya Pillay',   '2018-07-22', 18),
('Andre van Wyk',  '2020-01-05', 12);

-- Suppliers
INSERT INTO SUPPLIER (Name, Address, ContactDetails) VALUES
('AutoNation SA',       '10 Industrial Rd, Durban',     'autonation@sa.co.za'),
('FleetPro Distributors','22 Commerce St, Johannesburg','fleetpro@jp.co.za'),
('Cape Vehicles Ltd',   '5 Harbour Rd, Cape Town',      'capeveh@ct.co.za');

-- Maintenance Staff
INSERT INTO MAINTENANCE_STAFF (Name, Role, HireDate) VALUES
('Sipho Dlamini',   'Technician',   '2019-06-01'),
('Fatima Moosa',    'Inspector',    '2021-02-14'),
('Lebogang Sithole','Senior Tech',  '2017-09-30');

-- Rental Agents
INSERT INTO RENTAL_AGENT (BranchID, Name, Email, Phone) VALUES
(1, 'Thabo Molefe',    'thabo.molefe@rosedrive.co.za',  '082-111-2233'),
(1, 'Zanele Khumalo',  'zanele.khumalo@rosedrive.co.za','083-222-3344'),
(3, 'Ravi Naidoo',     'ravi.naidoo@rosedrive.co.za',   '071-333-4455'),
(4, 'Megan Pretorius', 'megan.pretorius@rosedrive.co.za','072-444-5566');

-- Customers
INSERT INTO CUSTOMER (Name, Phone, Email, Address, RegDateTime, CustomerType) VALUES
('John Smith',       '082-100-0001', 'john.smith@email.com',     '10 Oak Ave, Durban',        '2023-01-15 09:30:00', 'Individual'),
('Sarah Johnson',    '083-100-0002', 'sarah.j@email.com',        '5 Rose St, Johannesburg',   '2023-03-20 11:00:00', 'Individual'),
('Acme Corp',        '011-800-0003', 'fleet@acmecorp.co.za',     '1 Business Park, Sandton',  '2022-11-01 08:00:00', 'Corporate'),
('TechStart Ltd',    '021-800-0004', 'admin@techstart.co.za',    '22 Innovation Dr, CT',      '2023-05-10 10:00:00', 'Corporate'),
('Emily Dlamini',    '071-100-0005', 'emily.d@email.com',        '3 Berea Rd, Durban',        '2021-06-05 14:00:00', 'VIP'),
('Mark Williams',    '072-100-0006', 'mark.w@email.com',         '7 Golf Estate, Pretoria',   '2020-09-18 09:00:00', 'VIP');

-- Subtypes
INSERT INTO INDIVIDUAL_CUSTOMER (CustomerID, DOB) VALUES (1,'1990-04-12'),(2,'1985-08-23');
INSERT INTO CORPORATE_CUSTOMER  (CustomerID, CompanyName, TaxID) VALUES (3,'Acme Corporation','9876543210'),(4,'TechStart (Pty) Ltd','1234567890');
INSERT INTO VIP_CUSTOMER (CustomerID, MembershipLevel) VALUES (5,'Gold'),(6,'Platinum');
INSERT INTO LOYALTY_PROGRAM (VIPID, MembershipLevel, PointsAccumulated, RewardsRedeemed) VALUES
(1,'Gold',    450,  50.00),
(2,'Platinum',1200, 200.00);

-- Vehicles
INSERT INTO VEHICLE (Brand,Model,LicensePlate,DailyRate,YearOfManuf,VehicleType,SupplierID,FleetManagerID) VALUES
('Toyota',    'Corolla',   'KZN 123 GP', 450.00, 2021, 'Car',        1, 1),
('Honda',     'Civic',     'GP 456 WP',  480.00, 2022, 'Car',        2, 2),
('BMW',       'GS 1250',   'WP 789 KZN', 600.00, 2020, 'Motorcycle', 3, 1),
('Ford',      'Transit',   'GP 321 KZN', 750.00, 2019, 'Van',        1, 2),
('Volkswagen','Crafter',   'KZN 654 GP', 820.00, 2021, 'Van',        2, 3),
('Mercedes',  'Actros',    'GP 987 WP',  1200.00,2020, 'Truck',      3, 1),
('Hyundai',   'Tucson',    'WP 147 GP',  520.00, 2023, 'Car',        1, 2),
('Yamaha',    'MT-07',     'KZN 258 WP', 550.00, 2022, 'Motorcycle', 2, 3);

INSERT INTO CAR (VehicleID,NumSeats,FuelType) VALUES (1,5,'Petrol'),(2,5,'Petrol'),(7,5,'Hybrid');
INSERT INTO MOTORCYCLE (VehicleID,EngineCapacity) VALUES (3,1254.00),(8,689.00);
INSERT INTO VAN (VehicleID,StorageSpace) VALUES (4,8.50),(5,12.00);
INSERT INTO TRUCK (VehicleID,LoadCapacity) VALUES (6,15000.00);

-- Maintenance
INSERT INTO MAINTENANCE (VehicleID,MaintenanceDate,Cost,Description) VALUES
(1,'2024-01-10',  1500.00,'Full service: oil change, filters, brake inspection'),
(3,'2024-02-20',   800.00,'Tyre replacement and chain adjustment'),
(6,'2024-03-05',  5500.00,'Engine overhaul and cooling system flush'),
(2,'2024-04-15',   350.00,'Air conditioning regas and cabin filter replacement');

-- Inspections
INSERT INTO INSPECTION (VehicleID,StaffID,InspectionDate,ConditionReport) VALUES
(1, 1,'2024-01-11','Vehicle in excellent condition. All systems functional. No bodywork damage.'),
(3, 2,'2024-02-21','Minor scuff on left fairing. Tyres new. Engine running smoothly.'),
(6, 3,'2024-03-06','Post-service inspection passed. Engine pressure normal. Brakes responsive.');

-- Promotions
INSERT INTO PROMOTION (PromoType,StartDate,EndDate,DiscountAmount) VALUES
('Seasonal',  '2024-06-01','2024-08-31', 15.00),
('Loyalty',   '2024-01-01','2024-12-31', 10.00),
('Corporate', '2024-03-01','2024-09-30', 20.00);

-- Rentals
INSERT INTO RENTAL (CustomerID,AgentID,StartDate,EndDate,Status,TotalCost) VALUES
(1, 1,'2024-05-01','2024-05-05','Completed', 2250.00),
(3, 3,'2024-05-10','2024-05-20','Completed',10500.00),
(5, 2,'2024-06-01','2024-06-07','Completed', 3780.00),
(2, 4,'2024-07-15','2024-07-20','Active',    2400.00),
(6, 1,'2024-08-01','2024-08-10','Overdue',   7200.00);

INSERT INTO RENTAL_VEHICLE (RentalID,VehicleID) VALUES
(1,1),(2,4),(2,6),(3,7),(4,2),(5,6),(5,4);

-- Payments
INSERT INTO PAYMENT (RentalID,Amount,PaymentDate,ReferenceNumber,PaymentType) VALUES
(1, 2250.00,'2024-05-01','PAY-2024-001','Upfront'),
(2, 5000.00,'2024-05-10','PAY-2024-002','Installment'),
(2, 5500.00,'2024-05-15','PAY-2024-003','Installment'),
(3, 3780.00,'2024-06-01','PAY-2024-004','Upfront'),
(5, 3600.00,'2024-08-01','PAY-2024-005','Installment');

-- Late Return
INSERT INTO LATE_RETURN (RentalID,ActualReturnDate,DaysOverdue,PenaltyAmount) VALUES
(5,'2024-08-15', 5, 9000.00);

-- Rental Promotions
INSERT INTO RENTAL_PROMOTION (RentalID,CustomerID,PromoID,ApplicationDate) VALUES
(3, 5, 2,'2024-06-01'),
(2, 3, 3,'2024-05-10');

-- Loyalty points update for completed VIP rental
UPDATE LOYALTY_PROGRAM SET PointsAccumulated = PointsAccumulated + 378
WHERE VIPID = (SELECT VIPID FROM VIP_CUSTOMER WHERE CustomerID = 5);

-- ============================================================
--  VERIFICATION QUERIES
-- ============================================================
SELECT 'Tables created:' AS Info;
SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'vrms' ORDER BY TABLE_NAME;
