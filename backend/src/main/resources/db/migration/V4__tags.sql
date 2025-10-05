create table if not exists tags
(
    id   bigserial primary key,
    name varchar(50) not null unique
);

create table if not exists post_tags
(
    post_id bigint not null references posts (id) on delete cascade,
    tag_id  bigint not null references tags (id) on delete cascade,
    constraint uq_post_tag unique (post_id, tag_id)
);

-- Seed example tags for existing demo data
insert into tags (name)
values ('coffee'), ('travel'), ('design'), ('product'), ('engineering'), ('hiking'), ('beta')
on conflict (name) do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'coffee'
where p.title = 'Daily espresso notes'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'coffee'
where p.title = 'Weekend roast plan'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'design'
where p.title = 'Color palettes discovered in Lisbon'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'design'
where p.title = 'Client mood board preview'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'engineering'
where p.title = 'Feature flags retrospective'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'beta'
where p.title = 'Architecture draft for beta'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'product'
where p.title = 'Roadmap theme framing'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'travel'
where p.title = 'Hidden cafes in Prague'
on conflict do nothing;

insert into post_tags (post_id, tag_id)
select p.id, t.id
from posts p
         join tags t on t.name = 'hiking'
where p.title = 'Invite-only trail notes'
on conflict do nothing;
