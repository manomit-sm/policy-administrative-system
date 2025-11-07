-- Alter Constraint
 ALTER TABLE public.payments
    DROP CONSTRAINT payments_payment_method_check;

ALTER TABLE public.payments
    ADD CONSTRAINT payments_payment_method_check CHECK (((payment_method)::text = ANY ((ARRAY['BankTransfer'::character varying, 'Cheque'::character varying, 'Cash'::character varying, 'CreditCard'::character varying, 'DebitCard'::character varying])::text[])));