package com.fusion.Dtos;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fusion.enums.ClientStatus;

public class IndividualClientFilterRequest {

    private String searchBy;

    private Long assignedTo;

    private ClientStatus clientStatus;

    public IndividualClientFilterRequest() {
    }

    public String getSearchBy() {
        return searchBy;
    }

    public void setSearchBy(String searchBy) {
        this.searchBy = searchBy;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public ClientStatus getClientStatus() {
        return clientStatus;
    }

    public void setClientStatus(ClientStatus clientStatus) {
        this.clientStatus = clientStatus;
    }

    //    private status ,


}
