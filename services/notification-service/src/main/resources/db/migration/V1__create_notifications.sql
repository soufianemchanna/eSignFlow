create table notifications
(
    id       uuid primary key,
    event_id uuid not null,
    type varchar(500) not null,
    recipient varchar(255) not null,
    subject varchar(255) not null,
    status varchar(20) not null,
    error_message TEXT,
    created_at timestamptz not null,
    sent_at timestamptz
);

create index idx_notifications_event_id on notifications (event_id);
create index idx_notifications_recipient on notifications (recipient);