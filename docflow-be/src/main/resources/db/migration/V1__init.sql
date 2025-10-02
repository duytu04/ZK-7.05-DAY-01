create table app_user (
    id bigserial primary key,
    username varchar(64) not null unique,
    password varchar(100) not null,
    full_name varchar(128) not null,
    role varchar(20) not null,
    active boolean not null default true
);

create table document (
    id bigserial primary key,
    title varchar(255) not null,
    content text,
    reference_number varchar(128) not null unique,
    type varchar(20) not null,
    issued_date date,
    received_date date,
    sender varchar(255),
    recipient varchar(255),
    status varchar(20) not null,
    created_by bigint references app_user(id),
    current_assignee bigint references app_user(id),
    keywords varchar(512),
    created_at timestamp not null,
    updated_at timestamp not null
);

create table attachment (
    id bigserial primary key,
    document_id bigint not null references document(id) on delete cascade,
    file_name varchar(255) not null,
    content_type varchar(128),
    file_size bigint not null,
    storage_path varchar(512) not null,
    uploaded_at timestamp not null
);

create table document_history (
    id bigserial primary key,
    document_id bigint not null references document(id) on delete cascade,
    actor_id bigint not null references app_user(id),
    target_user_id bigint references app_user(id),
    action varchar(20) not null,
    remark varchar(1000),
    action_at timestamp not null
);

create table notification (
    id bigserial primary key,
    recipient_id bigint not null references app_user(id),
    message varchar(500) not null,
    read_flag boolean not null default false,
    created_at timestamp not null
);

insert into app_user (username, password, full_name, role, active) values
('employee', 'a0EqJtq98hPqEX7fNZaFWoO5r7N0cXmgV/Q5/sk3ux5EYB/6k9KJTa', 'Nhân viên Văn thư', 'EMPLOYEE', true),
('leader', 'a0EqJtq98hPqEX7fNZaFWoO5r7N0cXmgV/Q5/sk3ux5EYB/6k9KJTa', 'Lãnh đạo Phòng', 'LEADER', true);
