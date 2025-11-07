CREATE TABLE IF NOT EXISTS public.refund (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	amount float8 NOT NULL,
	notes text NOT NULL,
	refund_date date NULL,
	refund_method varchar(255) NOT NULL,
	refund_reason varchar(255) NOT NULL,
	member_id uuid NOT NULL,
	policy_id uuid NOT NULL,
	receipt_id uuid NOT NULL,
	CONSTRAINT refund_pkey PRIMARY KEY (id),
	CONSTRAINT refund_refund_method_check CHECK (((refund_method)::text = ANY ((ARRAY['BankTransfer'::character varying, 'EFT'::character varying, 'Cheque'::character varying, 'CreditNote'::character varying])::text[]))),
	CONSTRAINT refund_refund_reason_check CHECK (((refund_reason)::text = ANY ((ARRAY['PolicyCancellation'::character varying, 'Overpayment'::character varying, 'ProRataRefund'::character varying, 'DuplicatePayment'::character varying, 'Other'::character varying])::text[])))
);


-- public.refund foreign keys

ALTER TABLE public.refund ADD CONSTRAINT fk69ypmyh8ptu504ubgkaox5hyc FOREIGN KEY (policy_id) REFERENCES public.group_policy(id);
ALTER TABLE public.refund ADD CONSTRAINT fk8qlwgu4m8uan43j01i4vf08j3 FOREIGN KEY (receipt_id) REFERENCES public.receipt(id);
ALTER TABLE public.refund ADD CONSTRAINT fkmcckt44488trlfgxvstjp8cry FOREIGN KEY (member_id) REFERENCES public."member"(id);

CREATE OR REPLACE FUNCTION audit_trigger_refund_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'refund', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER refund_trigger
AFTER INSERT OR UPDATE OR DELETE ON refund
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_refund_function();