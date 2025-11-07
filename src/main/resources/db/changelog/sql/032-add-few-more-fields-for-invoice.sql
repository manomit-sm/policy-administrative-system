-- Add Sequence
ALTER TABLE public.invoice ADD COLUMN period_start date;
ALTER TABLE public.invoice ADD COLUMN period_end date;
ALTER TABLE public.invoice ADD COLUMN line_items jsonb;