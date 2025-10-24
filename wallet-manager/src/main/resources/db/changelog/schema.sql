begin transaction;
    create extension if not exists "uuid-ossp";

    create table if not exists wallets
    (
        id              uuid primary key default uuid_generate_v4(),
        balance         decimal(19, 2) not null default 0.00,
        created_at      timestamp with time zone not null default current_timestamp
    );

    insert into wallets(balance)
    select 0 from generate_series(1, 10);
commit;
