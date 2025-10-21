CREATE TABLE IF NOT EXISTS participants(
	id INTEGER PRIMARY KEY AUTOINCREMENT, 
	claimId TEXT NOT NULL, 
	manId NUMERIC, 
	participantId NUMERIC, 
	participantNifCif TEXT, 
	FOREIGN KEY (claimId) REFERENCES dossiers (claimId)
)