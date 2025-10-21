CREATE TABLE IF NOT EXISTS indemnity(
	id SERIAL PRIMARY KEY , 
	claimId TEXT NOT NULL,
	damageSeq INTEGER NOT NULL,
	evaluationNum INTEGER,
	indemSum REAL NOT NULL,
	paymentCase TEXT NOT NULL,
	reportNo INTEGER NOT NULL,
	requestNo INTEGER NOT NULL,
	accountNo TEXT,
	physicalOrLegalPerson INTEGER NOT NULL,
	nifCif TEXT NOT NULL,
	benefType TEXT NOT NULL,
	status TEXT, 
	message TEXT,
	crmPaymentId TEXT NOT NULL,
	dateTime timestamp,
	FOREIGN KEY (claimId) REFERENCES dossiers (claimId)
)