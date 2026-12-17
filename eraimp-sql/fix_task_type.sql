USE eraimp;
ALTER TABLE task_definition ADD COLUMN task_type VARCHAR(32) NOT NULL DEFAULT 'inspection' COMMENT 'task type' AFTER task_name;
