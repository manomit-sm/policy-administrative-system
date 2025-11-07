-- Add field
ALTER TABLE public.claims DROP COLUMN benefit_types;
ALTER TABLE public.claims ADD benefit_id uuid NOT NULL;
ALTER TABLE public.claims ADD CONSTRAINT fk_benefit_types FOREIGN KEY (benefit_id) REFERENCES public.benefit(id);