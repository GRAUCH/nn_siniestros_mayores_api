DROP TABLE public.<;
DROP TABLE public.<;
DROP TABLE public.participants;
DROP TABLE public.dossiers;
DROP TABLE public.nn_api_forwarding;

--
-- Name: dossiers; Type: TABLE; Schema: public; Owner: admintuw
--

CREATE TABLE public.dossiers (
    codigost text NOT NULL,
    requestno text,
    claimid text,
    damageseq text,
    dossier_json json NOT NULL,
    policyId text,
    claimNo text
);


--
-- Name: nn_api_forwarding; Type: TABLE; Schema: public; Owner: admintuw
--

CREATE TABLE public.nn_api_forwarding (
    id integer NOT NULL,
    codigost text,
    requestno text,
    claimid text,
    damageseq text,
    action text NOT NULL,
    forwarding_object json NOT NULL,
    retries_number integer NOT NULL
);


--
-- Name: participants; Type: TABLE; Schema: public; Owner: admintuw
--

CREATE TABLE public.participants (
    id integer NOT NULL,
    claimid text NOT NULL,
    manid numeric,
    participantid numeric,
    participantnifcif text
);


--
-- Name: participants_id_seq; Type: SEQUENCE; Schema: public; Owner: admintuw
--

CREATE SEQUENCE public.participants_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: participants_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: admintuw
--

ALTER SEQUENCE public.participants_id_seq OWNED BY public.participants.id;


--
-- Name: payments; Type: TABLE; Schema: public; Owner: admintuw
--

CREATE TABLE public.payments (
    id integer NOT NULL,
    claimid text NOT NULL,
    damageseq integer NOT NULL,
    claimexpenseseq integer NOT NULL,
    expensesum real NOT NULL,
    requestno integer NOT NULL,
    accountno text,
    physicalorlegalperson integer NOT NULL,
    nifcif text NOT NULL,
    beneftype text NOT NULL,
    vat real NOT NULL,
    status text,
    message text,
    crmpaymentid text,
    crmreserveid text,
    datetime timestamp without time zone
);


--
-- Name: payments_id_seq; Type: SEQUENCE; Schema: public; Owner: admintuw
--

CREATE SEQUENCE public.payments_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: payments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: admintuw
--

ALTER SEQUENCE public.payments_id_seq OWNED BY public.payments.id;


--
-- Name: reserves; Type: TABLE; Schema: public; Owner: admintuw
--

CREATE TABLE public.reserves (
    id integer NOT NULL,
    claimid text NOT NULL,
    damageseq integer NOT NULL,
    payto integer NOT NULL,
    requestno integer NOT NULL,
    expenseid integer NOT NULL,
    expensesum real NOT NULL,
    vat real NOT NULL,
    claimexpenseseq integer,
    crmreserveid text
);


--
-- Name: reserves_id_seq; Type: SEQUENCE; Schema: public; Owner: admintuw
--

CREATE SEQUENCE public.reserves_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.reserves_id_seq OWNER TO admintuw;

--
-- Name: reserves_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: admintuw
--

ALTER SEQUENCE public.reserves_id_seq OWNED BY public.reserves.id;


--
-- Name: participants id; Type: DEFAULT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.participants ALTER COLUMN id SET DEFAULT nextval('public.participants_id_seq'::regclass);


--
-- Name: payments id; Type: DEFAULT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.payments ALTER COLUMN id SET DEFAULT nextval('public.payments_id_seq'::regclass);


--
-- Name: reserves id; Type: DEFAULT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.reserves ALTER COLUMN id SET DEFAULT nextval('public.reserves_id_seq'::regclass);


