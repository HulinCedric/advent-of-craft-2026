-- Tidy rules for the Chimney Registry.
--
-- Each rule starts with a line "-- rule: <name>" followed by one SELECT that returns
-- the ids of the chimneys to remove.
--
--   dotnet run --project src/ChimneyRegistry -- tidy --dry-run   shows what each rule would remove
--   dotnet run --project src/ChimneyRegistry -- tidy             removes it
--
-- Example:
--   -- rule: chimneys surveyed before 1900
--   SELECT id FROM chimney WHERE surveyed_in < 1900;

-- rule: duplicates (same address + same flue)
SELECT id FROM (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY address, flue ORDER BY surveyed_in DESC, id) AS n
  FROM chimney WHERE deleted_at IS NULL
) WHERE n > 1;
