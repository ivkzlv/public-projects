create table if not exists tags
(
    id   bigserial primary key,
    name varchar unique
);

create table if not exists posts
(
    id          bigserial primary key,
    title       varchar not null unique,
    content     text    not null,
    file_id     varchar,
    likes_count integer not null default 0
);

create table if not exists comments
(
    id      bigserial primary key,
    content varchar,
    post_id bigint not null references posts (id)
);

create table if not exists post_tags
(
    post_id bigint not null references posts (id),
    tag_id  bigint not null references tags (id),
    primary key (post_id, tag_id)
);