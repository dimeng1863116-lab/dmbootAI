-- pgvector 可用性验证（Day 1，meng 本机在 dm_boot_ai 库执行）
-- 期望：extname=vector 一行；'[1,2,3]'::vector 正常返回；embedding 列类型为 vector(1024)
SELECT version();
CREATE EXTENSION IF NOT EXISTS vector;
SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';
SELECT '[1,2,3]'::vector;
SELECT column_name, data_type, udt_name
FROM information_schema.columns
WHERE table_name = 'ai_knowledge_chunk' AND column_name = 'embedding';
SELECT indexname, indexdef FROM pg_indexes
WHERE tablename = 'ai_knowledge_chunk' AND indexname = 'idx_ai_knowledge_chunk_embedding';
-- 若 CREATE EXTENSION 报 "extension \"vector\" is not available"：
--   把报错原文 + SELECT version() 结果回给 Muse；建表脚本已自动退化 REAL[]，
--   Day 7 改走应用内余弦检索（见 03-pgvector-fallback.sql）。
