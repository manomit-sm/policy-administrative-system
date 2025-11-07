-- Add field
ALTER TABLE public.agent ADD CONSTRAINT unique_email UNIQUE(email);