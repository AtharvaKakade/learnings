package com.fusion.Dtos;

import com.fusion.enums.Role;
import org.springframework.instrument.classloading.ResourceOverridingShadowingClassLoader;

public class MemberResponseList {

    private Long id;
    private String firstName;
    private String lastName;
    private Role role;
    private boolean isActive;

    public MemberResponseList() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}

