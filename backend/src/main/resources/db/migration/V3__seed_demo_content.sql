insert into users (username, email, password_hash, bio, avatar_url, created_at)
values
    ('alex', 'alex@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Coffee aficionado and weekend blogger.', null, TIMESTAMPTZ '2024-04-10 09:00:00+00'),
    ('bella', 'bella@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Designer sharing stories from the road.', null, TIMESTAMPTZ '2024-04-15 11:30:00+00'),
    ('carlos', 'carlos@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Tech lead collecting notes on side projects.', null, TIMESTAMPTZ '2024-04-20 08:45:00+00'),
    ('daria', 'daria@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Product manager and idea curator.', null, TIMESTAMPTZ '2024-04-25 07:10:00+00'),
    ('eric', 'eric@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5fJemG41Zsa1onbI5orxT4q7/Xr5OW.', 'Traveler documenting hidden gems.', null, TIMESTAMPTZ '2024-04-28 13:20:00+00')
    on conflict (username) do nothing;

with seeded_users as (
    select id, username
    from users
    where username in ('alex', 'bella', 'carlos', 'daria', 'eric')
),
post_templates as (
    values
        ('alex', 'Daily espresso notes', 'Collected thoughts from this week''s brewing experiments.', 'PUBLIC', TIMESTAMPTZ '2024-05-10 08:00:00+00', null),
        ('alex', 'Weekend roast plan', 'Scheduling beans for the next cupping session.', 'PUBLIC', TIMESTAMPTZ '2024-05-14 18:30:00+00', TIMESTAMPTZ '2024-05-15 09:05:00+00'),
        ('alex', 'Secret cold brew recipe', 'Request-only notes for close friends on the perfect overnight brew.', 'REQUEST_ONLY', TIMESTAMPTZ '2024-05-20 07:40:00+00', null),
        ('bella', 'Color palettes discovered in Lisbon', 'Photos and notes on tiles, doors, and hidden murals.', 'PUBLIC', TIMESTAMPTZ '2024-05-09 15:45:00+00', null),
        ('bella', 'Packing light for creative trips', 'A checklist that keeps sketching gear ready.', 'PUBLIC', TIMESTAMPTZ '2024-05-16 12:10:00+00', null),
        ('bella', 'Client mood board preview', 'Draft palette and typography ideas reserved for collaborators.', 'REQUEST_ONLY', TIMESTAMPTZ '2024-05-21 09:55:00+00', null),
        ('carlos', 'Feature flags retrospective', 'Lessons learned from our latest release window.', 'PUBLIC', TIMESTAMPTZ '2024-05-08 09:20:00+00', TIMESTAMPTZ '2024-05-08 17:40:00+00'),
        ('carlos', 'Side project stack overview', 'Tools powering the weekend analytics project.', 'PUBLIC', TIMESTAMPTZ '2024-05-18 19:15:00+00', null),
        ('carlos', 'Architecture draft for beta', 'Initial diagrams and notes reserved for subscribers.', 'REQUEST_ONLY', TIMESTAMPTZ '2024-05-22 20:05:00+00', null),
        ('daria', 'Notes from customer calls', 'Highlights from three discovery interviews.', 'PUBLIC', TIMESTAMPTZ '2024-05-07 10:50:00+00', null),
        ('daria', 'Roadmap theme framing', 'How we reframed Q3 priorities into themes.', 'PUBLIC', TIMESTAMPTZ '2024-05-19 08:25:00+00', TIMESTAMPTZ '2024-05-19 11:00:00+00'),
        ('daria', 'Investor update draft', 'Summary reserved for partners before the public announcement.', 'REQUEST_ONLY', TIMESTAMPTZ '2024-05-23 14:15:00+00', null),
        ('eric', 'Mountain sunrise checklist', 'Everything I pack before hitting the trail at dawn.', 'PUBLIC', TIMESTAMPTZ '2024-05-11 06:05:00+00', null),
        ('eric', 'Hidden cafes in Prague', 'Three quiet corners worth a slow morning.', 'PUBLIC', TIMESTAMPTZ '2024-05-17 14:55:00+00', null),
        ('eric', 'Invite-only trail notes', 'Quiet hiking paths shared only with close friends.', 'REQUEST_ONLY', TIMESTAMPTZ '2024-05-24 05:30:00+00', null)
)
insert into posts (author_id, title, content, visibility, created_at, updated_at, is_deleted)
select
    u.id,
    p.column2 as title,
    p.column3 as content,
    p.column4 as visibility,
    p.column5 as created_at,
    p.column6 as updated_at,
    false
from post_templates p
join seeded_users u on u.username = p.column1
where not exists (
    select 1 from posts existing
    where existing.author_id = u.id and existing.title = p.column2
);
