-- Optional compatibility routine required by leaderboard queries in Manager.java.
-- Check first: SHOW FUNCTION STATUS WHERE Db = DATABASE() AND Name = 'SPLIT_STR';
-- Run this file only when SPLIT_STR is not already defined in the selected database.
DELIMITER //
CREATE FUNCTION SPLIT_STR(
    input_string TEXT,
    delimiter_string VARCHAR(16),
    item_position INT
)
RETURNS TEXT
DETERMINISTIC
NO SQL
BEGIN
    IF input_string IS NULL OR delimiter_string IS NULL
       OR delimiter_string = '' OR item_position IS NULL OR item_position < 1 THEN
        RETURN NULL;
    END IF;

    RETURN SUBSTRING_INDEX(
        SUBSTRING_INDEX(input_string, delimiter_string, item_position),
        delimiter_string,
        -1
    );
END//
DELIMITER ;
