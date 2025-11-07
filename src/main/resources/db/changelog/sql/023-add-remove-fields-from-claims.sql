-- Add field
ALTER TABLE public.claims DROP COLUMN dependent_id;
ALTER TABLE public.claims ADD COLUMN incident_date date;
ALTER TABLE public.claims ADD COLUMN notification_date date;
ALTER TABLE public.claims ADD COLUMN incident_description text;
ALTER TABLE public.claims ADD COLUMN diagnosis_conditions varchar;
ALTER TABLE public.claims ADD COLUMN facility_name varchar;
ALTER TABLE public.claims ADD COLUMN doctor_name varchar;