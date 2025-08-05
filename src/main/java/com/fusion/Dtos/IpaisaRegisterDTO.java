package com.fusion.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IpaisaRegisterDTO {


    private String firstName;

    private String middleName;

    private String lastName;


    private String email;

        private String dob;


        private String mobileNumber;

        private String aadharNumber;

        private String bussinessName;

        @NotBlank(message = "UType is mandatory")
        @NotNull(message = "UType or surge charge is mandatory")
        private String utype;

        @NotBlank(message = "Category is mandatory")
        @NotNull(message = "Category is mandatory")
        private String category;

        @NotBlank(message = "Bulk payout is mandatory")
        @NotNull(message = "Bulk payout is mandatory")
        private String bulkPayout;


        private String address;

        private String pincode;

        private String district;

        private String state;

        private String country;
        @NotBlank(message = "Parent Id is mandatory")
        @NotNull(message = "Parent Id is mandatory")
        private String parentId;

        @NotBlank(message = "Commision or surge charge is mandatory")
        @NotNull(message = "Commision or surge charge is mandatory")
        private String commissionsurcharge;

        @NotBlank(message = "Percentage is mandatory")
        @NotNull(message = "Percentage is mandatory")
        private String percentage;

        @NotBlank(message = "Set charges is mandatory")
        @NotNull(message = "Set charges is mandatory")
        private String setCharges;

        public IpaisaRegisterDTO() {
        }

        public String getUtype() {
            return utype;
        }

        public void setUtype(String utype) {
            this.utype = utype;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getBulkPayout() {
            return bulkPayout;
        }

        public void setBulkPayout(String bulkPayout) {
            this.bulkPayout = bulkPayout;
        }

        public String getParentId() {
            return parentId;
        }

        public void setParentId(String parentId) {
            this.parentId = parentId;
        }

        public String getCommissionsurcharge() {
            return commissionsurcharge;
        }

        public void setCommissionsurcharge(String commissionsurcharge) {
            this.commissionsurcharge = commissionsurcharge;
        }

        public String getPercentage() {
            return percentage;
        }

        public void setPercentage(String percentage) {
            this.percentage = percentage;
        }

        public String getSetCharges() {
            return setCharges;
        }

        public void setSetCharges(String setCharges) {
            this.setCharges = setCharges;
        }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getAadharNumber() {
        return aadharNumber;
    }

    public void setAadharNumber(String aadharNumber) {
        this.aadharNumber = aadharNumber;
    }

    public String getBussinessName() {
        return bussinessName;
    }

    public void setBussinessName(String bussinessName) {
        this.bussinessName = bussinessName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return "IpaisaRegisterDTO{" +
                "firstName='" + firstName + '\'' +
                ", middleName='" + middleName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", dob='" + dob + '\'' +
                ", mobileNumber='" + mobileNumber + '\'' +
                ", aadharNumber='" + aadharNumber + '\'' +
                ", bussinessName='" + bussinessName + '\'' +
                ", utype='" + utype + '\'' +
                ", category='" + category + '\'' +
                ", bulkPayout='" + bulkPayout + '\'' +
                ", address='" + address + '\'' +
                ", pincode='" + pincode + '\'' +
                ", district='" + district + '\'' +
                ", state='" + state + '\'' +
                ", country='" + country + '\'' +
                ", parentId='" + parentId + '\'' +
                ", commissionsurcharge='" + commissionsurcharge + '\'' +
                ", percentage='" + percentage + '\'' +
                ", setCharges='" + setCharges + '\'' +
                '}';
    }
}
