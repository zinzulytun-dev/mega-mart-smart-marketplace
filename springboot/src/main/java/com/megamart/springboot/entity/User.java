package com.megamart.springboot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import jakarta.persistence.OneToOne;
import jakarta.persistence.CascadeType;
@Entity
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
	  private Cart cart;
    
    @Column(name = "FULL_NAME", nullable = false)
    private String fullName;


    @Column(unique = true)
    private String email;


    @Column(unique = true)
    private String phone;
    
    @Column(name = "PROFILE_PHOTO")
    private String profilePhoto;

    @Column(nullable = false)
    private String password;


    private String address;


    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;


    private boolean emailVerified = false;


    private boolean accountLocked = false;


    private int failedAttempts = 0;


    private LocalDateTime createdAt = LocalDateTime.now();


    // Constructors

    public User() {
    }


    public User(String fullName, String email, String phone, String password, String address) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.address = address;
    }


    // Getters and Setters

	
	  public Long getId() { return id; }
	  
	  
	  public void setId(Long id) { this.id = id; }
	  
	  
	  public String getFullName() { return fullName; }
	  
	  
	  public void setFullName(String fullName) { this.fullName = fullName; }
	  
	  
	  public String getEmail() { return email; }
	  
	  
	  public void setEmail(String email) { this.email = email; }
	  
	  
	  public String getPhone() { return phone; }
	  
	  
	  public void setPhone(String phone) { this.phone = phone; }
	  
	  
	  public String getPassword() { return password; }
	  
	  
	  public void setPassword(String password) { this.password = password; }
	  
	  
	  public String getAddress() { return address; }
	  
	  
	  public void setAddress(String address) { this.address = address; }
	  
	  
	  public Role getRole() { return role; }
	  
	  
	  public void setRole(Role role) { this.role = role; }
	  
	  
	  public boolean isEmailVerified() { return emailVerified; }
	  
	  
	  public void setEmailVerified(boolean emailVerified) { this.emailVerified =
	  emailVerified; }
	  
	  
	 public boolean isAccountLocked() { return accountLocked; }
	   
	  public void setAccountLocked(boolean accountLocked) { this.accountLocked =
	  accountLocked; }
	  
	  
	  public int getFailedAttempts() { return failedAttempts; }
	  
	  
	  public void setFailedAttempts(int failedAttempts) { this.failedAttempts =
	  failedAttempts; }
	  
	  
	  public LocalDateTime getCreatedAt() { return createdAt; }
	  
	  
	  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt =
	  createdAt; }


	  public Cart getCart() {
	      return cart;
	  }


	  public void setCart(Cart cart) {
	      this.cart = cart;
	  }
	  
	  public String getProfilePhoto() {
		    return profilePhoto;
		}

		public void setProfilePhoto(String profilePhoto) {
		    this.profilePhoto = profilePhoto;
		}
}