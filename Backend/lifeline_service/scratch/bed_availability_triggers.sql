USE lifeline_db;

-- ============================================================================
-- 1. ADD DRIVER LIVE STATUS
-- ============================================================================

ALTER TABLE drivers
ADD COLUMN status ENUM('ONLINE', 'BUSY', 'OFFLINE') NOT NULL DEFAULT 'OFFLINE' AFTER registration_status;


-- ============================================================================
-- 2. AUTOMATE BED LOCK & OCCUPANCY COUNTS
-- ============================================================================

DELIMITER $$

-- Increment counts when a new reservation is locked or occupied
CREATE TRIGGER trg_bedreservations_ai
AFTER INSERT ON bed_reservations
FOR EACH ROW
BEGIN
    IF NEW.status = 'locked' THEN
        UPDATE hospital_bed_availability
        SET locked_count = locked_count + 1
        WHERE organization_id = NEW.organization_id AND ward_type = NEW.ward_type;
    ELSEIF NEW.status = 'confirmed' THEN
        UPDATE hospital_bed_availability
        SET occupied_count = occupied_count + 1
        WHERE organization_id = NEW.organization_id AND ward_type = NEW.ward_type;
    END IF;
END$$

-- Update counts when a reservation status changes
CREATE TRIGGER trg_bedreservations_au
AFTER UPDATE ON bed_reservations
FOR EACH ROW
BEGIN
    -- Handle transition: locked -> released (released/cancelled trip)
    IF OLD.status = 'locked' AND NEW.status = 'released' THEN
        UPDATE hospital_bed_availability
        SET locked_count = GREATEST(0, locked_count - 1)
        WHERE organization_id = NEW.organization_id AND ward_type = NEW.ward_type;
        
    -- Handle transition: locked -> confirmed (patient admitted)
    ELSEIF OLD.status = 'locked' AND NEW.status = 'confirmed' THEN
        UPDATE hospital_bed_availability
        SET locked_count = GREATEST(0, locked_count - 1),
            occupied_count = occupied_count + 1
        WHERE organization_id = NEW.organization_id AND ward_type = NEW.ward_type;
        
    -- Handle transition: confirmed -> released (patient discharged)
    ELSEIF OLD.status = 'confirmed' AND NEW.status = 'released' THEN
        UPDATE hospital_bed_availability
        SET occupied_count = GREATEST(0, occupied_count - 1)
        WHERE organization_id = NEW.organization_id AND ward_type = NEW.ward_type;
    END IF;
END$$


-- ============================================================================
-- 3. AUTOMATE HOSPITAL REASSIGNMENTS (BED LOCKS SWAPPING)
-- ============================================================================

CREATE TRIGGER trg_trips_au_bed_reassign
AFTER UPDATE ON trips
FOR EACH ROW
BEGIN
    -- Case A: Hospital was reassigned (changed from Hospital A to Hospital B)
    IF OLD.hospital_organization_id IS NOT NULL 
       AND NEW.hospital_organization_id IS NOT NULL 
       AND OLD.hospital_organization_id <> NEW.hospital_organization_id THEN
       
        -- 1. Release the old hospital's locked bed reservation
        UPDATE bed_reservations
        SET status = 'released',
            released_at = CURRENT_TIMESTAMP,
            release_reason = 'Reassigned to another hospital'
        WHERE trip_id = NEW.trip_id 
          AND organization_id = OLD.hospital_organization_id 
          AND status = 'locked';
          
        -- 2. Lock a bed in the new hospital (defaulting to the emergency ward)
        INSERT INTO bed_reservations (trip_id, organization_id, ward_type, status, locked_at)
        VALUES (NEW.trip_id, NEW.hospital_organization_id, 'emergency', 'locked', CURRENT_TIMESTAMP);
        
    -- Case B: Hospital was assigned for the first time
    ELSEIF OLD.hospital_organization_id IS NULL AND NEW.hospital_organization_id IS NOT NULL THEN
        -- Lock a bed in the newly assigned hospital
        INSERT INTO bed_reservations (trip_id, organization_id, ward_type, status, locked_at)
        VALUES (NEW.trip_id, NEW.hospital_organization_id, 'emergency', 'locked', CURRENT_TIMESTAMP);
        
    -- Case C: Hospital assignment was removed (trip cancelled / cleared)
    ELSEIF OLD.hospital_organization_id IS NOT NULL AND NEW.hospital_organization_id IS NULL THEN
        -- Release the locked bed reservation
        UPDATE bed_reservations
        SET status = 'released',
            released_at = CURRENT_TIMESTAMP,
            release_reason = 'Hospital assignment removed'
        WHERE trip_id = NEW.trip_id 
          AND organization_id = OLD.hospital_organization_id 
          AND status = 'locked';
    END IF;
END$$

DELIMITER ;
