package com.fusion.Entity;

import com.fusion.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "mobile"),
                @UniqueConstraint(columnNames = "email")
        })
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id = 0L;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format")
    @Column(name = "mobile", nullable = false, length = 15, unique = true)
    private String mobile = "";

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(nullable = false, length = 100)
    private String email = "";

    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password = "";

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName = "";

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName = "";



//    @NotNull(message = "User role is required")
    @Valid
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_role"))
    private UserRole role;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts = 0;

    @Column(name = "last_login")
    private LocalDateTime lastLogin = LocalDateTime.of(1970, 1, 1, 0, 0);

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;



    public Users() {

    }

    public Users(Long id, String mobile, String email, String password, String firstName, String lastName, UserRole role, boolean isActive, int failedLoginAttempts, LocalDateTime lastLogin, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.mobile = mobile;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;

        this.role = role;
        this.isActive = isActive;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lastLogin = lastLogin;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return Objects.requireNonNullElse(mobile, "");
    }

    public void setUsername(String mobile) {
        this.mobile = Objects.requireNonNullElse(mobile, "");
    }

    public String getEmail() {
        return Objects.requireNonNullElse(email, "");
    }

    public void setEmail(String email) {
        this.email = Objects.requireNonNullElse(email, "");
    }

    public void setId(Long id) {

        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public UserRole getRole() {
        return role;
    }

    public void setRole(@Valid UserRole role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getLastLogin() {
        return Objects.requireNonNullElse(lastLogin, LocalDateTime.of(1970, 1, 1, 0, 0));
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = Objects.requireNonNullElse(lastLogin, LocalDateTime.of(1970, 1, 1, 0, 0));
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Users associate = (Users) o;
        return id.equals(associate.id) &&
                mobile.equals(associate.mobile) &&
                email.equals(associate.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, mobile, email);
    }


    @Override
    public String toString() {
        return "Associate{" +
                "id=" + id +
                ", username='" + mobile + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    public @NotBlank(message = "Mobile number is required") @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format") String getMobile() {
        return mobile;
    }

    public void setMobile(@NotBlank(message = "Mobile number is required") @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format") String mobile) {
        this.mobile = mobile;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}