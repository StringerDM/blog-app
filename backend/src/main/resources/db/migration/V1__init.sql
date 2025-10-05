create table if not exists users
(
    id            bigserial primary key,
    username      varchar(40)              not null unique,
    email         varchar(120)             not null unique,
    password_hash varchar(255)             not null,
    bio           text,
    avatar_url    varchar(255),
    created_at    timestamp with time zone not null default now()
);

create table if not exists posts
(
    id         bigserial primary key,
    author_id  bigint                   not null references users (id) on delete cascade,
    title      varchar(255)             not null,
    content    text                     not null,
    visibility varchar(20)              not null,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone,
    is_deleted boolean                  not null default false
);

create index if not exists ix_posts_author_created on posts (author_id, created_at desc);
create index if not exists ix_posts_visibility_created on posts (visibility, created_at desc);