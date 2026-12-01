-- Extension fields for staff work locks. DatabaseInitializer applies all schema*.sql files.
ALTER TABLE orders ADD COLUMN IF NOT EXISTS locked_at DATETIME NULL;
