--
-- PostgreSQL database dump
--

\restrict F0T1A7feGkGFEgGJqZHqTxaUv08uIdKZmH9ISrEfxLOWy6DHSyf8GOuzK4CtpEB

-- Dumped from database version 17.9
-- Dumped by pg_dump version 17.9

-- Started on 2026-05-13 15:36:54

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 226 (class 1259 OID 16471)
-- Name: advice_history; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.advice_history (
    id integer NOT NULL,
    child_id integer NOT NULL,
    advice_id integer NOT NULL,
    shown_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.advice_history OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 16470)
-- Name: advice_history_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.advice_history_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.advice_history_id_seq OWNER TO postgres;

--
-- TOC entry 5015 (class 0 OID 0)
-- Dependencies: 225
-- Name: advice_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.advice_history_id_seq OWNED BY public.advice_history.id;


--
-- TOC entry 224 (class 1259 OID 16462)
-- Name: advices; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.advices (
    id integer NOT NULL,
    text text NOT NULL
);


ALTER TABLE public.advices OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 16461)
-- Name: advices_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.advices_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.advices_id_seq OWNER TO postgres;

--
-- TOC entry 5016 (class 0 OID 0)
-- Dependencies: 223
-- Name: advices_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.advices_id_seq OWNED BY public.advices.id;


--
-- TOC entry 218 (class 1259 OID 16390)
-- Name: children; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.children (
    id integer NOT NULL,
    name character varying(50) NOT NULL,
    age integer NOT NULL,
    avatar_id integer NOT NULL,
    invite_code character varying(20) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT children_age_check CHECK (((age >= 5) AND (age <= 18))),
    CONSTRAINT children_avatar_id_check CHECK (((avatar_id >= 1) AND (avatar_id <= 6)))
);


ALTER TABLE public.children OWNER TO postgres;

--
-- TOC entry 217 (class 1259 OID 16389)
-- Name: children_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.children_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.children_id_seq OWNER TO postgres;

--
-- TOC entry 5017 (class 0 OID 0)
-- Dependencies: 217
-- Name: children_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.children_id_seq OWNED BY public.children.id;


--
-- TOC entry 230 (class 1259 OID 16507)
-- Name: money_boxes; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.money_boxes (
    id integer NOT NULL,
    child_id integer NOT NULL,
    title character varying(100) NOT NULL,
    box_type character varying(20) NOT NULL,
    target_amount numeric(10,2),
    current_amount numeric(10,2) DEFAULT 0 NOT NULL,
    is_completed boolean DEFAULT false NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT money_boxes_box_type_check CHECK (((box_type)::text = ANY ((ARRAY['safe'::character varying, 'goal'::character varying])::text[]))),
    CONSTRAINT money_boxes_current_amount_check CHECK ((current_amount >= (0)::numeric))
);


ALTER TABLE public.money_boxes OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 16506)
-- Name: money_boxes_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.money_boxes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.money_boxes_id_seq OWNER TO postgres;

--
-- TOC entry 5018 (class 0 OID 0)
-- Dependencies: 229
-- Name: money_boxes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.money_boxes_id_seq OWNED BY public.money_boxes.id;


--
-- TOC entry 222 (class 1259 OID 16410)
-- Name: parent_child_links; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.parent_child_links (
    id integer NOT NULL,
    parent_id integer NOT NULL,
    child_id integer NOT NULL,
    linked_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.parent_child_links OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 16409)
-- Name: parent_child_links_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.parent_child_links_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.parent_child_links_id_seq OWNER TO postgres;

--
-- TOC entry 5019 (class 0 OID 0)
-- Dependencies: 221
-- Name: parent_child_links_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.parent_child_links_id_seq OWNED BY public.parent_child_links.id;


--
-- TOC entry 234 (class 1259 OID 24577)
-- Name: parent_children; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.parent_children (
    id integer NOT NULL,
    parent_id integer NOT NULL,
    child_id integer NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.parent_children OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 24576)
-- Name: parent_children_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.parent_children_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.parent_children_id_seq OWNER TO postgres;

--
-- TOC entry 5020 (class 0 OID 0)
-- Dependencies: 233
-- Name: parent_children_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.parent_children_id_seq OWNED BY public.parent_children.id;


--
-- TOC entry 220 (class 1259 OID 16402)
-- Name: parents; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.parents (
    id integer NOT NULL,
    name character varying(50) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    family_role character varying(30)
);


ALTER TABLE public.parents OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16401)
-- Name: parents_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.parents_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.parents_id_seq OWNER TO postgres;

--
-- TOC entry 5021 (class 0 OID 0)
-- Dependencies: 219
-- Name: parents_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.parents_id_seq OWNED BY public.parents.id;


--
-- TOC entry 228 (class 1259 OID 16489)
-- Name: pet_state; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.pet_state (
    id integer NOT NULL,
    child_id integer NOT NULL,
    mood character varying(10) DEFAULT 'calm'::character varying NOT NULL,
    food_points integer DEFAULT 0 NOT NULL,
    last_feed_at timestamp without time zone,
    CONSTRAINT pet_state_food_points_check CHECK ((food_points >= 0)),
    CONSTRAINT pet_state_mood_check CHECK (((mood)::text = ANY ((ARRAY['calm'::character varying, 'happy'::character varying, 'sad'::character varying])::text[])))
);


ALTER TABLE public.pet_state OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 16488)
-- Name: pet_state_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.pet_state_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.pet_state_id_seq OWNER TO postgres;

--
-- TOC entry 5022 (class 0 OID 0)
-- Dependencies: 227
-- Name: pet_state_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.pet_state_id_seq OWNED BY public.pet_state.id;


--
-- TOC entry 232 (class 1259 OID 16524)
-- Name: transactions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.transactions (
    id integer NOT NULL,
    child_id integer NOT NULL,
    box_id integer NOT NULL,
    type character varying(10) NOT NULL,
    category character varying(50) NOT NULL,
    amount numeric(10,2) NOT NULL,
    comment text,
    operation_date date NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT transactions_amount_check CHECK ((amount > (0)::numeric)),
    CONSTRAINT transactions_type_check CHECK (((type)::text = ANY ((ARRAY['income'::character varying, 'expense'::character varying])::text[])))
);


ALTER TABLE public.transactions OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 16523)
-- Name: transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.transactions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.transactions_id_seq OWNER TO postgres;

--
-- TOC entry 5023 (class 0 OID 0)
-- Dependencies: 231
-- Name: transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.transactions_id_seq OWNED BY public.transactions.id;


--
-- TOC entry 4789 (class 2604 OID 16474)
-- Name: advice_history id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.advice_history ALTER COLUMN id SET DEFAULT nextval('public.advice_history_id_seq'::regclass);


--
-- TOC entry 4788 (class 2604 OID 16465)
-- Name: advices id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.advices ALTER COLUMN id SET DEFAULT nextval('public.advices_id_seq'::regclass);


--
-- TOC entry 4782 (class 2604 OID 16393)
-- Name: children id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.children ALTER COLUMN id SET DEFAULT nextval('public.children_id_seq'::regclass);


--
-- TOC entry 4795 (class 2604 OID 16510)
-- Name: money_boxes id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.money_boxes ALTER COLUMN id SET DEFAULT nextval('public.money_boxes_id_seq'::regclass);


--
-- TOC entry 4786 (class 2604 OID 16413)
-- Name: parent_child_links id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.parent_child_links ALTER COLUMN id SET DEFAULT nextval('public.parent_child_links_id_seq'::regclass);


--
-- TOC entry 4801 (class 2604 OID 24580)
-- Name: parent_children id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.parent_children ALTER COLUMN id SET DEFAULT nextval('public.parent_children_id_seq'::regclass);


--
-- TOC entry 4784 (class 2604 OID 16405)
-- Name: parents id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.parents ALTER COLUMN id SET DEFAULT nextval('public.parents_id_seq'::regclass);


--
-- TOC entry 4792 (class 2604 OID 16492)
-- Name: pet_state id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pet_state ALTER COLUMN id SET DEFAULT nextval('public.pet_state_id_seq'::regclass);


--
-- TOC entry 4799 (class 2604 OID 16527)
-- Name: transactions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transactions ALTER COLUMN id SET DEFAULT nextval('public.transactions_id_seq'::regclass);


-- Completed on 2026-05-13 15:36:55

--
-- PostgreSQL database dump complete
--

\unrestrict F0T1A7feGkGFEgGJqZHqTxaUv08uIdKZmH9ISrEfxLOWy6DHSyf8GOuzK4CtpEB

