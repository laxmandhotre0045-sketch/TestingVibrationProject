-- Migration script to remove fixed channel columns from vibration_data table
-- Execute this script manually on your MySQL database after backing up the data

-- First, verify that all data has been migrated to vibration_channel_data table
-- Check if there are any non-null values in the old columns
SELECT
    COUNT(*) as total_rows,
    SUM(CASE WHEN ch0 IS NOT NULL THEN 1 ELSE 0 END) as ch0_count,
    SUM(CASE WHEN ch1 IS NOT NULL THEN 1 ELSE 0 END) as ch1_count,
    SUM(CASE WHEN ch2 IS NOT NULL THEN 1 ELSE 0 END) as ch2_count,
    SUM(CASE WHEN ch3 IS NOT NULL THEN 1 ELSE 0 END) as ch3_count,
    SUM(CASE WHEN ch4 IS NOT NULL THEN 1 ELSE 0 END) as ch4_count,
    SUM(CASE WHEN ch5 IS NOT NULL THEN 1 ELSE 0 END) as ch5_count,
    SUM(CASE WHEN ch6 IS NOT NULL THEN 1 ELSE 0 END) as ch6_count,
    SUM(CASE WHEN ch7 IS NOT NULL THEN 1 ELSE 0 END) as ch7_count
FROM vibration_data;

-- If all counts are 0, then it's safe to drop the columns
-- Otherwise, you need to migrate the data first

-- Drop the fixed channel columns
ALTER TABLE vibration_data DROP COLUMN ch0;
ALTER TABLE vibration_data DROP COLUMN ch1;
ALTER TABLE vibration_data DROP COLUMN ch2;
ALTER TABLE vibration_data DROP COLUMN ch3;
ALTER TABLE vibration_data DROP COLUMN ch4;
ALTER TABLE vibration_data DROP COLUMN ch5;
ALTER TABLE vibration_data DROP COLUMN ch6;
ALTER TABLE vibration_data DROP COLUMN ch7;

-- Verify the table structure
DESCRIBE vibration_data;