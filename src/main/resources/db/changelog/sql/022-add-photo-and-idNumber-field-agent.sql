-- Add field
ALTER TABLE public.agent ADD COLUMN id_number varchar(100) UNIQUE;
ALTER TABLE public.agent ADD COLUMN photo varchar(150);