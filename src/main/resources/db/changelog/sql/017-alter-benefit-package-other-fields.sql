-- Rename field
ALTER TABLE public.benefit_package RENAME monthly_premium TO cost;
ALTER TABLE public.benefit_package RENAME sum_assured TO cover_amount;
ALTER TABLE public.benefit_package RENAME waiting_period TO cover_percentage;