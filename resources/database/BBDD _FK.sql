--
-- Name: dossiers dossiers_pkey; Type: CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.dossiers
    ADD CONSTRAINT dossiers_pkey PRIMARY KEY (codigost);


--
-- Name: nn_api_forwarding nn_api_forwarding_pkey; Type: CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.nn_api_forwarding
    ADD CONSTRAINT nn_api_forwarding_pkey PRIMARY KEY (id);


--
-- Name: participants participants_pkey; Type: CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.participants
    ADD CONSTRAINT participants_pkey PRIMARY KEY (id);


--
-- Name: payments payments_pkey; Type: CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_pkey PRIMARY KEY (id);


--
-- Name: reserves reserves_pkey; Type: CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.reserves
    ADD CONSTRAINT reserves_pkey PRIMARY KEY (id);


--
-- Name: dosssierClaimId; Type: INDEX; Schema: public; Owner: admintuw
--

CREATE UNIQUE INDEX "dosssierClaimId" ON public.dossiers USING btree (claimid);


--
-- Name: participantsMamId; Type: INDEX; Schema: public; Owner: admintuw
--

CREATE INDEX "participantsMamId" ON public.participants USING btree (manid);



--
-- Name: participants participants_claimid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.participants
    ADD CONSTRAINT participants_claimid_fkey FOREIGN KEY (claimid) REFERENCES public.dossiers(claimid);


--
-- Name: payments payments_claimid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_claimid_fkey FOREIGN KEY (claimid) REFERENCES public.dossiers(claimid);


--
-- Name: reserves reserves_claimid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: admintuw
--

ALTER TABLE ONLY public.reserves
    ADD CONSTRAINT reserves_claimid_fkey FOREIGN KEY (claimid) REFERENCES public.dossiers(claimid);


--
-- PostgreSQL database dump complete
--

