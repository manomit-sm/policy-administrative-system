-- Add Sequence
CREATE SEQUENCE invoice_seq START 1;
ALTER TABLE public.invoice ADD COLUMN invoice_number varchar(100) NOT NULL;