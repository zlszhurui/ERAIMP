USE eraimp;
INSERT INTO task_definition (task_code, task_name, task_type, dag_json, description, status, priority) VALUES ('TASK_SQL_003', 'SQL Test', 'inspection', '{"nodes":[],"edges":[]}', 'Test', 'draft', 1);
SELECT LAST_INSERT_ID() as new_id;
