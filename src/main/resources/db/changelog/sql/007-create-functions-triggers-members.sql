CREATE TABLE IF NOT EXISTS public."member" (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	address varchar(255) NULL,
	dob date NULL,
	email varchar(255) NOT NULL,
	employer varchar(255) NULL,
	employment_status varchar(30) NOT NULL,
	first_name varchar(255) NULL,
	gender varchar(30) NOT NULL,
	id_number varchar(255) NOT NULL,
	job_title varchar(255) NULL,
	last_name varchar(255) NULL,
	passport_number varchar(255) NULL,
	phone_number varchar(255) NULL,
	status varchar(255) NULL,
	benefit_package_id uuid NOT NULL,
	group_id uuid NOT NULL,
	policy_id uuid NOT NULL,
	CONSTRAINT member_employment_status_check CHECK (((employment_status)::text = ANY ((ARRAY['Employed'::character varying, 'SelfEmployed'::character varying, 'Unemployed'::character varying, 'Retired'::character varying, 'Student'::character varying])::text[]))),
	CONSTRAINT member_gender_check CHECK (((gender)::text = ANY ((ARRAY['Male'::character varying, 'Female'::character varying, 'Other'::character varying])::text[]))),
	CONSTRAINT member_pkey PRIMARY KEY (id),
	CONSTRAINT uk49wwfpomieiw32mhw42ykjv8i UNIQUE (id_number),
	CONSTRAINT ukmbmcqelty0fbrvxp1q58dn57t UNIQUE (email)
);


-- public."member" foreign keys

ALTER TABLE public."member" ADD CONSTRAINT fke22wc34pj5dprodgcfx8yjkjm FOREIGN KEY (group_id) REFERENCES public."groups"(id);
ALTER TABLE public."member" ADD CONSTRAINT fkf1esmqyiafnvamwwe75pbnhh0 FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);
ALTER TABLE public."member" ADD CONSTRAINT fkr1q32i64v2av1f8qbydtf19fd FOREIGN KEY (benefit_package_id) REFERENCES public.benefit_package(id);

CREATE TABLE IF NOT EXISTS public.member_bulk_import (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	failure_records int4 NOT NULL,
	file_name varchar(255) NULL,
	status varchar(255) NULL,
	successful_records int4 NOT NULL,
	total_records int4 NOT NULL,
	CONSTRAINT member_bulk_import_pkey PRIMARY KEY (id)
);

CREATE OR REPLACE FUNCTION audit_trigger_member_function()
    RETURNS TRIGGER AS $$
    DECLARE
        v_old_data JSONB;
        v_new_data JSONB;
        v_pk_id TEXT;
        v_user_id TEXT;
    BEGIN
        -- Capture old and new data based on the operation type
        IF TG_OP = 'INSERT' THEN
            v_old_data := NULL;
            v_new_data := to_jsonb(NEW);
            v_pk_id := NEW.id::TEXT;
            v_user_id := NEW.user_id::TEXT;
        ELSIF TG_OP = 'UPDATE' THEN
            v_old_data := to_jsonb(OLD);
            v_new_data := to_jsonb(NEW);
            v_pk_id := OLD.id::TEXT;
            v_user_id := OLD.user_id::TEXT;
        ELSIF TG_OP = 'DELETE' THEN
            v_old_data := to_jsonb(OLD);
            v_new_data := NULL;
            v_pk_id := OLD.id::TEXT;
            v_user_id := OLD.user_id::TEXT;
        END IF;

        -- Insert into the audit_log table
        INSERT INTO audit_log (id,action_type, action_timestamp, affected_entity, affected_entity_id, old_values, new_values, created_at, updated_at, user_id)
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'member', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER member_trigger
AFTER INSERT OR UPDATE OR DELETE ON member
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_member_function();