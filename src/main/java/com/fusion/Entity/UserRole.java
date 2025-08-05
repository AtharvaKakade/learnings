package com.fusion.Entity;

import com.fusion.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "roles")
public class UserRole {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;  // Default to 0 if not provided


        @NotBlank(message = "Role name is required")
        @Column(nullable = false, unique = true, length = 30)
        @Enumerated(EnumType.STRING)
        private Role role;

        @Column(length = 200)
        private String description = "No description available";

        @Column(nullable = false)
        private boolean isDefault = false;


        public UserRole() {

        }

//        public UserRole(String name, String description) {
//            this.role = name != null ? name : "STAFF";
//            this.description = description != null ? description : "No description available";
//        }

        // Enhanced getters and setters with null protection
        public Long getId() {
            return id;
        }

    public void setId(Long id) {
        this.id = id;
    }

    public @NotBlank(message = "Role name is required") Role getRole() {
        return role;
    }

    public void setRole(@NotBlank(message = "Role name is required") Role role) {
        this.role = role;
    }

    public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description != null ? description : "No description available";
        }


        public boolean isDefault() {
            return isDefault;
        }

        public void setDefault(boolean isDefault) {
            this.isDefault = isDefault;
        }

}
