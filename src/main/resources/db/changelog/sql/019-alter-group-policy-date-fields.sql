-- Add field
ALTER TABLE public.group_policy DROP COLUMN effective_date;
ALTER TABLE public.group_policy ADD COLUMN start_date date;
ALTER TABLE public.group_policy ADD COLUMN end_date date;