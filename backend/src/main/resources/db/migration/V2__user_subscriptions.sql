create table if not exists user_subscriptions
(
    id           bigserial primary key,
    follower_id  bigint                   not null references users (id) on delete cascade,
    followee_id  bigint                   not null references users (id) on delete cascade,
    created_at   timestamp with time zone not null default now(),
    constraint uq_follower_followee unique (follower_id, followee_id),
    constraint chk_not_self_follow check (follower_id <> followee_id)
);

create index if not exists ix_user_subscriptions_follower on user_subscriptions (follower_id);
create index if not exists ix_user_subscriptions_followee on user_subscriptions (followee_id);
