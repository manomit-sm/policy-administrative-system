CREATE TABLE IF NOT EXISTS public.premium (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	amount float8 NOT NULL,
	due_date timestamp(6) NULL,
	payment_scheduled timestamp(6) NULL,
	status varchar(255) NULL,
	member_id uuid NOT NULL,
	policy_id uuid NOT NULL,
	CONSTRAINT premium_pkey PRIMARY KEY (id)
);


-- public.premium foreign keys

ALTER TABLE public.premium ADD CONSTRAINT fk26kikovtv22dlmi6so61v56ii FOREIGN KEY (member_id) REFERENCES public."member"(id);
ALTER TABLE public.premium ADD CONSTRAINT fk8b0u48bcbje2i9d9h75j3us3q FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);


CREATE OR REPLACE FUNCTION audit_trigger_premium_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'premium', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER premium_trigger
AFTER INSERT OR UPDATE OR DELETE ON premium
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_premium_function();