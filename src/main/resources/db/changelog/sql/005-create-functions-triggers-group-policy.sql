CREATE TABLE IF NOT EXISTS public.group_policy (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	description varchar(255) NULL,
	effective_date date NULL,
	policy_number varchar(255) NOT NULL,
	status varchar(255) NULL,
	"type" varchar(255) NULL,
	benefit_package_id uuid NOT NULL,
	group_id uuid NOT NULL,
	CONSTRAINT group_policy_pkey PRIMARY KEY (id),
	CONSTRAINT ukc8xo99rq46ql87870axgh3e6y UNIQUE (policy_number)
);


-- public.group_policy foreign keys

ALTER TABLE public.group_policy ADD CONSTRAINT fk3sl2o30mnms9bu2h0xs9hn9ty FOREIGN KEY (benefit_package_id) REFERENCES public.benefit_package(id);
ALTER TABLE public.group_policy ADD CONSTRAINT fkbr306tlvfa907tlhtg8w00l13 FOREIGN KEY (group_id) REFERENCES public."groups"(id);

CREATE TABLE IF NOT EXISTS public.policy_documents (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	bucket varchar(255) NULL,
	content_type varchar(255) NULL,
	file_name varchar(255) NULL,
	"size" int8 NOT NULL,
	policy_id uuid NOT NULL,
	CONSTRAINT policy_documents_pkey PRIMARY KEY (id)
);


-- public.policy_documents foreign keys

ALTER TABLE public.policy_documents ADD CONSTRAINT fknj1jrkhd7ls1l3u1g9kv61hxg FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);

CREATE OR REPLACE FUNCTION audit_trigger_group_policy_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'group_policy', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER group_policy_trigger
AFTER INSERT OR UPDATE OR DELETE ON group_policy
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_group_policy_function();