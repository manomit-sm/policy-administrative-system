CREATE TABLE IF NOT EXISTS public.audit_log (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	action_timestamp timestamp(6) NULL,
	action_type varchar(255) NULL,
	affected_entity varchar(255) NULL,
	affected_entity_id varchar(255) NULL,
	new_values jsonb NULL,
	old_values jsonb NULL,
	CONSTRAINT audit_log_action_type_check CHECK (((action_type)::text = ANY ((ARRAY['INSERT'::character varying, 'UPDATE'::character varying, 'DELETE'::character varying])::text[]))),
	CONSTRAINT audit_log_pkey PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS public.product_types (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	description varchar(255) NULL,
	"name" varchar(255) NULL,
	CONSTRAINT product_types_pkey PRIMARY KEY (id),
	CONSTRAINT uk_product_types_name UNIQUE (name)
);

CREATE OR REPLACE FUNCTION audit_trigger_product_types_function()
    RETURNS TRIGGER AS $$
    DECLARE
        v_old_data JSONB;
        v_new_data JSONB;
        v_pk_id TEXT;
        v_user_id TEXT;
    BEGIN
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

        INSERT INTO audit_log (id,action_type, action_timestamp, affected_entity, affected_entity_id, old_values, new_values, created_at, updated_at, user_id)
        VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'product_types', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;



CREATE OR REPLACE TRIGGER product_types_trigger
AFTER INSERT OR UPDATE OR DELETE ON product_types
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_product_types_function();