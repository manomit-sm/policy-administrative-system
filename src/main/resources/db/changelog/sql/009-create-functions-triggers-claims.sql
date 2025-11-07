CREATE TABLE IF NOT EXISTS public.claims (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	benefit_types varchar(255) NULL,
	claim_amount float8 NOT NULL,
	claim_date date NOT NULL,
	claim_status varchar(255) NULL,
	claim_type varchar(255) NULL,
	supporting_documents _varchar NULL,
	treatment_details text NOT NULL,
	dependent_id uuid NOT NULL,
	member_id uuid NOT NULL,
	policy_id uuid NOT NULL,
	CONSTRAINT claims_claim_type_check CHECK (((claim_type)::text = ANY ((ARRAY['DeathBenefit'::character varying, 'Disability'::character varying, 'MedicalExpenses'::character varying, 'Maternity'::character varying, 'Other'::character varying])::text[]))),
	CONSTRAINT claims_pkey PRIMARY KEY (id)
);


-- public.claims foreign keys

ALTER TABLE public.claims ADD CONSTRAINT fkaj6chxkiqyq4v5mxgcso8qm6q FOREIGN KEY (member_id) REFERENCES public."member"(id);
ALTER TABLE public.claims ADD CONSTRAINT fkbqyumcw7cuyc7sekepirc92xd FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);
ALTER TABLE public.claims ADD CONSTRAINT fkjdxnkadmfqwmqoct7rlyn0n88 FOREIGN KEY (dependent_id) REFERENCES public.dependents(id);

CREATE OR REPLACE FUNCTION audit_trigger_claims_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'claims', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER claims_trigger
AFTER INSERT OR UPDATE OR DELETE ON claims
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_claims_function();