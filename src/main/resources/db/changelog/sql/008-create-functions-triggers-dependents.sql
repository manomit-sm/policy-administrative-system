CREATE TABLE IF NOT EXISTS public.dependents (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	dob date NULL,
	first_name varchar(255) NULL,
	gender varchar(255) NULL,
	id_number varchar(255) NULL,
	last_name varchar(255) NULL,
	relationship varchar(255) NULL,
	status varchar(255) NULL,
	member_id uuid NOT NULL,
	CONSTRAINT dependents_gender_check CHECK (((gender)::text = ANY ((ARRAY['Male'::character varying, 'Female'::character varying, 'Other'::character varying])::text[]))),
	CONSTRAINT dependents_pkey PRIMARY KEY (id),
	CONSTRAINT dependents_relationship_check CHECK (((relationship)::text = ANY ((ARRAY['Spouse'::character varying, 'Child'::character varying, 'Mother'::character varying, 'Father'::character varying])::text[])))
);


-- public.dependents foreign keys

ALTER TABLE public.dependents ADD CONSTRAINT fkg5f5jrf004hvnt8897ujmjha6 FOREIGN KEY (member_id) REFERENCES public."member"(id);

CREATE OR REPLACE FUNCTION audit_trigger_dependents_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'dependents', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER dependents_trigger
AFTER INSERT OR UPDATE OR DELETE ON dependents
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_dependents_function();