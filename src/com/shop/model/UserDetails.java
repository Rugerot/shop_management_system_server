package com.shop.model;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "user_details")
public class UserDetails implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int detail_id;

    @Column(name = "full_name")
    private String fullName;
    
    private String role;
    private String phone;

    // LINKING BACK TO USER
    @OneToOne
    @JoinColumn(name = "user_id") // This specifies the foreign key column
    private User user;

    public UserDetails() {}
    // Getters and Setters...
    public void setUser(User user) { this.user = user; }
    public User getUser() { return user; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    // ... add others
}