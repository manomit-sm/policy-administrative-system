CREATE TABLE IF NOT EXISTS public.benefit_package (
	id uuid NOT NULL,
	created_at timestamp(6) NOT NULL,
	updated_at timestamp(6) NOT NULL,
	user_id varchar(255) NULL,
	coverage_type varchar(255) NULL,
	monthly_premium float8 NOT NULL,
	sum_assured int8 NOT NULL,
	waiting_period int4 NOT NULL,
	benefit_id uuid NOT NULL,
	product_type_id uuid NOT NULL,
	CONSTRAINT benefit_package_coverage_type_check CHECK (((coverage_type)::text = ANY ((ARRAY['LifeInsurance'::character varying, 'HealthInsurance'::character varying, 'DisabilityInsurance'::character varying, 'Comprehensive'::character varying])::text[]))),
	CONSTRAINT benefit_package_pkey PRIMARY KEY (id)
);


-- public.benefit_package foreign keys

ALTER TABLE public.benefit_package ADD CONSTRAINT fk94hl6ibp0lnswcd9c3rm9i8b3 FOREIGN KEY (benefit_id) REFERENCES public.benefit(id);
ALTER TABLE public.benefit_package ADD CONSTRAINT fknoheed4r7nrivu3wc4nu84g0v FOREIGN KEY (product_type_id) REFERENCES public.product_types(id);

CREATE OR REPLACE FUNCTION audit_trigger_benefit_package_function()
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
                VALUES (gen_random_uuid(), TG_OP, CURRENT_TIMESTAMP, 'benefit_package', v_pk_id, v_old_data, v_new_data, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, v_user_id);

        -- Return the appropriate row for the operation
        IF TG_OP = 'DELETE' THEN
            RETURN OLD;
        ELSE
            RETURN NEW;
        END IF;
    END;
    $$ LANGUAGE plpgsql;


CREATE OR REPLACE TRIGGER benefit_package_trigger
AFTER INSERT OR UPDATE OR DELETE ON benefit_package
FOR EACH ROW
EXECUTE FUNCTION audit_trigger_benefit_package_function();