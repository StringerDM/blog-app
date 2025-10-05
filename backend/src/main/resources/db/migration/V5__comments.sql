create table if not exists comments
(
    id         bigserial primary key,
    post_id    bigint                   not null references posts (id) on delete cascade,
    author_id  bigint                   not null references users (id) on delete cascade,
    content    text                     not null,
    created_at timestamp with time zone not null default now()
);

create index if not exists ix_comments_post_created on comments (post_id, created_at);
