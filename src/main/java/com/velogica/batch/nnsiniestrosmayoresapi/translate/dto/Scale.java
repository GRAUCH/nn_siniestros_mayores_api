package com.velogica.batch.nnsiniestrosmayoresapi.translate.dto;

public class Scale {

	private String coverType;
	private String riskType;
	private String riskDesciption;
	private String evenCode;
	private String evenDescription;
	private double amount;
	
	
	/**
	 * @param coverType
	 * @param riskType
	 * @param riskDesciption
	 * @param evenCode
	 * @param evenDescription
	 * @param i
	 */
	public Scale(String coverType, String riskType, String riskDesciption, String evenCode, String evenDescription,
			double i) {
		super();
		this.coverType = coverType;
		this.riskType = riskType;
		this.riskDesciption = riskDesciption;
		this.evenCode = evenCode;
		this.evenDescription = evenDescription;
		this.amount = i;
	}
	/**
	 * @return the coverType
	 */
	public String getCoverType() {
		return coverType;
	}
	/**
	 * @param coverType the coverType to set
	 */
	public void setCoverType(String coverType) {
		this.coverType = coverType;
	}
	/**
	 * @return the riskType
	 */
	public String getRiskType() {
		return riskType;
	}
	/**
	 * @param riskType the riskType to set
	 */
	public void setRiskType(String riskType) {
		this.riskType = riskType;
	}
	/**
	 * @return the riskDesciption
	 */
	public String getRiskDesciption() {
		return riskDesciption;
	}
	/**
	 * @param riskDesciption the riskDesciption to set
	 */
	public void setRiskDesciption(String riskDesciption) {
		this.riskDesciption = riskDesciption;
	}
	/**
	 * @return the evenCode
	 */
	public String getEvenCode() {
		return evenCode;
	}
	/**
	 * @param evenCode the evenCode to set
	 */
	public void setEvenCode(String evenCode) {
		this.evenCode = evenCode;
	}
	/**
	 * @return the evenDescription
	 */
	public String getEvenDescription() {
		return evenDescription;
	}
	/**
	 * @param evenDescription the evenDescription to set
	 */
	public void setEvenDescription(String evenDescription) {
		this.evenDescription = evenDescription;
	}
	/**
	 * @return the amount
	 */
	public double getAmount() {
		return amount;
	}
	/**
	 * @param amount the amount to set
	 */
	public void setAmount(double amount) {
		this.amount = amount;
	}

	

}
