/*
    TABLE: weekly_availability_confirmations
    CHANGES:
        create table holding when each user last confirmed their weekly availability,
        one row per user (the unique constraint also indexes user_id)
 */

CREATE TABLE weekly_availability_confirmations
(
    id BIGSERIAL NOT NULL,
    user_id UUID NOT NULL,
    confirmed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL,
    CONSTRAINT weekly_availability_confirmations_pkey PRIMARY KEY (id),
    CONSTRAINT fk_weekly_availability_confirmations_users FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT uq_weekly_availability_confirmations_user_id UNIQUE (user_id)
);
