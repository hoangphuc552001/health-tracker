create table authors (
    id serial primary key,
    name varchar(100) not null,
    birthdate date
);