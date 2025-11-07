-- Add field
ALTER TABLE public.agent DROP COLUMN policy_id;

CREATE TABLE IF NOT EXISTS policy_agent (
    policy_id uuid NOT NULL,
    agent_id uuid NOT NULL,
    PRIMARY KEY (policy_id, agent_id),
    FOREIGN KEY (policy_id) REFERENCES public.group_policy(id),
    FOREIGN KEY (agent_id) REFERENCES public.agent(id)
);