  CREATE TABLE IF NOT EXISTS reserves(
	id SERIAL PRIMARY KEY , 
	claimId TEXT NOT NULL,
	damageSeq BIGINTEGER NOT NULL,
	payTo INTEGER NOT NULL,
	requestNo INTEGER NOT NULL,
	expenseId INTEGER NOT NULL,
	expenseSum REAL NOT NULL, 
	vat REAL NOT NULL,
	claimExpenseSeq INTEGER,
	crmReserveId TEXT,
	FOREIGN KEY (claimId) REFERENCES dossiers (claimId),
	FOREIGN KEY (payTo) REFERENCES participants (manId)
)