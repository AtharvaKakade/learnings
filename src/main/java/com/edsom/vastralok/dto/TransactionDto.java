package com.edsom.vastralok.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class
TransactionDto {
    private String txnid;
    private String firstname;
    private String email;
    private String phone;
    private String mode;
    private String unmappedstatus;
    private String cardCategory;
    private String addedon;
    private String pgType;
    private String bankRefNum;
    private String bankcode;
    private String error;
    private String errorMessage;
    private String nameOnCard;
    private String upiVa;
    private String cardnum;
    private String issuingBank;
    private String easepayid;
    private String amount;
    private String netAmountDebit;
    private String cashBackPercentage;
    private String deductionPercentage;
    private String productinfo;
    private String cardType;
    private String status;
    private String bankName;
    private String authCode;
    private String txnStatusCode;
    private String clientId;

    public String getTxnid() {
        return txnid;
    }

    public void setTxnid(String txnid) {
        this.txnid = txnid;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getUnmappedstatus() {
        return unmappedstatus;
    }

    public void setUnmappedstatus(String unmappedstatus) {
        this.unmappedstatus = unmappedstatus;
    }

    public String getCardCategory() {
        return cardCategory;
    }

    public void setCardCategory(String cardCategory) {
        this.cardCategory = cardCategory;
    }

    public String getAddedon() {
        return addedon;
    }

    public void setAddedon(String addedon) {
        this.addedon = addedon;
    }

    public String getPgType() {
        return pgType;
    }

    public void setPgType(String pgType) {
        this.pgType = pgType;
    }

    public String getBankRefNum() {
        return bankRefNum;
    }

    public void setBankRefNum(String bankRefNum) {
        this.bankRefNum = bankRefNum;
    }

    public String getBankcode() {
        return bankcode;
    }

    public void setBankcode(String bankcode) {
        this.bankcode = bankcode;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getNameOnCard() {
        return nameOnCard;
    }

    public void setNameOnCard(String nameOnCard) {
        this.nameOnCard = nameOnCard;
    }

    public String getUpiVa() {
        return upiVa;
    }

    public void setUpiVa(String upiVa) {
        this.upiVa = upiVa;
    }

    public String getCardnum() {
        return cardnum;
    }

    public void setCardnum(String cardnum) {
        this.cardnum = cardnum;
    }

    public String getIssuingBank() {
        return issuingBank;
    }

    public void setIssuingBank(String issuingBank) {
        this.issuingBank = issuingBank;
    }

    public String getEasepayid() {
        return easepayid;
    }

    public void setEasepayid(String easepayid) {
        this.easepayid = easepayid;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getNetAmountDebit() {
        return netAmountDebit;
    }

    public void setNetAmountDebit(String netAmountDebit) {
        this.netAmountDebit = netAmountDebit;
    }

    public String getCashBackPercentage() {
        return cashBackPercentage;
    }

    public void setCashBackPercentage(String cashBackPercentage) {
        this.cashBackPercentage = cashBackPercentage;
    }

    public String getDeductionPercentage() {
        return deductionPercentage;
    }

    public void setDeductionPercentage(String deductionPercentage) {
        this.deductionPercentage = deductionPercentage;
    }

    public String getProductinfo() {
        return productinfo;
    }

    public void setProductinfo(String productinfo) {
        this.productinfo = productinfo;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAuthCode() {
        return authCode;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public String getTxnStatusCode() {
        return txnStatusCode;
    }

    public void setTxnStatusCode(String txnStatusCode) {
        this.txnStatusCode = txnStatusCode;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public String toString() {
        return "TransactionDto{" +
                "txnid='" + txnid + '\'' +
                ", firstname='" + firstname + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", mode='" + mode + '\'' +
                ", unmappedstatus='" + unmappedstatus + '\'' +
                ", cardCategory='" + cardCategory + '\'' +
                ", addedon='" + addedon + '\'' +
                ", pgType='" + pgType + '\'' +
                ", bankRefNum='" + bankRefNum + '\'' +
                ", bankcode='" + bankcode + '\'' +
                ", error='" + error + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", nameOnCard='" + nameOnCard + '\'' +
                ", upiVa='" + upiVa + '\'' +
                ", cardnum='" + cardnum + '\'' +
                ", issuingBank='" + issuingBank + '\'' +
                ", easepayid='" + easepayid + '\'' +
                ", amount='" + amount + '\'' +
                ", netAmountDebit='" + netAmountDebit + '\'' +
                ", cashBackPercentage='" + cashBackPercentage + '\'' +
                ", deductionPercentage='" + deductionPercentage + '\'' +
                ", productinfo='" + productinfo + '\'' +
                ", cardType='" + cardType + '\'' +
                ", status='" + status + '\'' +
                ", bankName='" + bankName + '\'' +
                ", authCode='" + authCode + '\'' +
                ", txnStatusCode='" + txnStatusCode + '\'' +
                ", clientId='" + clientId + '\'' +
                '}';
    }
}
