-- public.expenses definition

-- Drop table

-- DROP TABLE public.expenses;

CREATE TABLE public.expenses (
	id int4 GENERATED ALWAYS AS IDENTITY( INCREMENT BY 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1 NO CYCLE) NOT NULL,
	amount numeric(10, 2) NOT NULL,
	category varchar(255) NOT NULL,
	expense_date date NULL,
	description text NULL,
	CONSTRAINT expenses_amount_not_null NOT NULL amount,
	CONSTRAINT expenses_category_not_null NOT NULL category,
	CONSTRAINT expenses_id_not_null NOT NULL id,
	CONSTRAINT expenses_pkey PRIMARY KEY (id)
);