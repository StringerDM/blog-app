insert into users (username, email, password_hash, bio, avatar_url, created_at)
values
    ('alex', 'alex@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Coffee aficionado and weekend blogger.', null, now() - interval '40 days'),
    ('bella', 'bella@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Designer sharing stories from the road.', null, now() - interval '35 days'),
    ('carlos', 'carlos@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Tech lead collecting notes on side projects.', null, now() - interval '30 days'),
    ('daria', 'daria@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Product manager and idea curator.', null, now() - interval '25 days'),
    ('eric', 'eric@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Traveler documenting hidden gems.', null, now() - interval '20 days');

with seeded_users as (
    select id, username
    from users
    where username in ('alex', 'bella', 'carlos', 'daria', 'eric')
),
posts_data as (
    select
        u.id as author_id,
        u.username,
        gs.post_number,
        now() - make_interval(
            days => 5 + ((u.id + gs.post_number * 3) % 45),
            hours => floor(random() * 24)::int,
            minutes => floor(random() * 60)::int
        ) as created_at_value
    from seeded_users u
    cross join generate_series(1, 10) as gs(post_number)
)
insert into posts (author_id, title, content, visibility, created_at, updated_at, is_deleted)
select
    author_id,
    format('Public post #%s by %s', post_number, initcap(username)),
    format('Demo content #%s by %s. Use this data to test the public feed and infinite scroll.', post_number, username),
    'PUBLIC',
    created_at_value,
    case when post_number % 3 = 0 then created_at_value + make_interval(hours => post_number % 5) else null end,
    false
from posts_data
order by author_id, post_number;
