-- The official MariaDB entrypoint runs this only on first data-directory setup,
-- with MARIADB_DATABASE selected. Existing volumes are checked by the app.
DELIMITER //
BEGIN NOT ATOMIC
    DECLARE expected_collation VARCHAR(64);
    IF DATABASE() IS NULL OR EXISTS (
        SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE()
    ) OR EXISTS (
        SELECT 1 FROM information_schema.ROUTINES WHERE ROUTINE_SCHEMA = DATABASE()
    ) OR EXISTS (
        SELECT 1 FROM information_schema.EVENTS WHERE EVENT_SCHEMA = DATABASE()
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'BeautyShop init requires an empty selected schema';
    END IF;
    SET expected_collation = COLLATION(CONVERT('' USING utf8mb4));
    IF expected_collation NOT REGEXP '^utf8mb4_[a-z0-9_]+$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Could not determine MariaDB utf8mb4 collation';
    END IF;
    EXECUTE IMMEDIATE CONCAT('ALTER DATABASE CHARACTER SET utf8mb4 COLLATE ', expected_collation);
END//
DELIMITER ;
