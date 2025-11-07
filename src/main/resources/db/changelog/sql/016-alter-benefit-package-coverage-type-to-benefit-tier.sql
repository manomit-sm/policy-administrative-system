-- Drop the existing constraint
ALTER TABLE public.benefit_package
    DROP CONSTRAINT benefit_package_coverage_type_check;

-- Rename field
ALTER TABLE public.benefit_package RENAME coverage_type TO benefit_tier;

-- Add the new constraint with the modified condition
ALTER TABLE public.benefit_package ADD CONSTRAINT benefit_package_tier_check CHECK
    (((benefit_tier)::text = ANY ((ARRAY['Individual'::character varying, 'Family'::character varying, 'Other'::character varying])::text[])))