CREATE TABLE IF NOT EXISTS nn_api_forwarding(
	id INTEGER PRIMARY KEY, 
	codigoST TEXT, 
	requestNo TEXT, 
	claimId TEXT, 
	damageSeq TEXT, 
	action TEXT NOT NULL, 
	forwarding_object JSON NOT NULL, 
	retries_number INT NOT NULL
)