SELECT 'CREATE DATABASE dataflare'
WHERE NOT EXISTS (
  SELECT 1
  FROM pg_database
  WHERE datname = 'dataflare'
)\gexec