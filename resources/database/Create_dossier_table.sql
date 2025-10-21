CREATE TABLE IF NOT EXISTS dossiers (
	codigoST TEXT PRIMARY KEY, 
	requestNo TEXT, 
	claimId TEXT, 
	damageSeq TEXT, 
	dossiwer_json JSON NOT NULL,
	policyId TEXT, 
	claimNo TEXT
)