CREATE TABLE IF NOT EXISTS public.receipt (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	amount float8 NOT NULL,
	notes text NULL,
	payment_method varchar(255) NULL,
	receipt_date date NULL,
	receipt_number varchar(255) NOT NULL,
	reference_number varchar(255) NOT NULL,
	status varchar(255) NULL,
	invoice_id uuid NOT NULL,
	policy_id uuid NOT NULL,
	CONSTRAINT receipt_payment_method_check CHECK (((payment_method)::text = ANY ((ARRAY['BankTransfer'::character varying, 'Check'::character varying, 'Cash'::character varying, 'CreditCard'::character varying, 'DebitCard'::character varying])::text[]))),
	CONSTRAINT receipt_pkey PRIMARY KEY (id),
	CONSTRAINT receipt_status_check CHECK (((status)::text = ANY ((ARRAY['Allocated'::character varying, 'Pending'::character varying])::text[]))),
	CONSTRAINT uk5n6sgvu6e9jvtxctjac0ad445 UNIQUE (invoice_id),
	CONSTRAINT uktbqak8g0j5h1f1bbonfylcc06 UNIQUE (receipt_number)
);


-- public.receipt foreign keys

ALTER TABLE public.receipt ADD CONSTRAINT fk4rljok7h7j2x9v0p25bawd9d0 FOREIGN KEY (invoice_id) REFERENCES public.invoice(id);
ALTER TABLE public.receipt ADD CONSTRAINT fkge5q136ldwspx6wyi8o5mwumy FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);


CREATE OR REPLACE FUNCTION audit_trigger_receipt_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'receipt', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER receipt_trigger
AFTER INSERT OR UPDATE OR DELETE ON receipt
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_receipt_function();