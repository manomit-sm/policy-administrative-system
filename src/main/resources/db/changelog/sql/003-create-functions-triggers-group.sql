CREATE TABLE IF NOT EXISTS public."groups" (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	address text NULL,
	contact_email varchar(255) NOT NULL,
	contact_number varchar(255) NULL,
	contact_person varchar(255) NOT NULL,
	group_name varchar(255) NOT NULL,
	group_type varchar(255) NULL,
	CONSTRAINT groups_pkey PRIMARY KEY (id),
	CONSTRAINT uk7o859iyhxd19rv4hywgdvu2v4 UNIQUE (group_name),
	CONSTRAINT ukig91qf0xvmtobyp37tpdrpc22 UNIQUE (contact_email)
);
CREATE OR REPLACE FUNCTION audit_trigger_group_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'groups', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER group_trigger
AFTER INSERT OR UPDATE OR DELETE ON "groups"
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_group_function();