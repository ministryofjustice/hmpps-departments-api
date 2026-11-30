ALTER TABLE establishment_departments ADD CONSTRAINT establishment_departments_department_establishment_key UNIQUE (department_id, establishment_id);

CREATE TABLE IF NOT EXISTS staff_departments (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    department_id uuid NOT NULL,
    establishment_id varchar(255) NOT NULL,
    staff_id bigint NOT NULL,
    CONSTRAINT staff_departments_pkey PRIMARY KEY (id),
    CONSTRAINT staff_departments_staff_department_establishment_key UNIQUE (staff_id, department_id, establishment_id),
    CONSTRAINT staff_departments_establishment_department_fk FOREIGN KEY (department_id, establishment_id) REFERENCES establishment_departments (department_id, establishment_id)
);

CREATE INDEX IF NOT EXISTS staff_departments_establishment_department_idx ON staff_departments (establishment_id, department_id);
