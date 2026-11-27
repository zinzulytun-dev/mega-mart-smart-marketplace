package com.megamart.springboot.dto;

public class RegisterRequest {
	
	 private String name;

	    private String email;

	    private String phone;

	    private String address;

	    private String password;

	    private String confirmPassword;

	    private String otpMethod;

	    private boolean acceptedTerms;


	    // Constructor
	    public RegisterRequest() {
	    }


	    // Getters and Setters

	    public String getName() {
	        return name;
	    }

	    public void setName(String name) {
	        this.name = name;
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


	    public String getAddress() {
	        return address;
	    }

	    public void setAddress(String address) {
	        this.address = address;
	    }


	    public String getPassword() {
	        return password;
	    }

	    public void setPassword(String password) {
	        this.password = password;
	    }


	    public String getConfirmPassword() {
	        return confirmPassword;
	    }

	    public void setConfirmPassword(String confirmPassword) {
	        this.confirmPassword = confirmPassword;
	    }


	    public String getOtpMethod() {
	        return otpMethod;
	    }

	    public void setOtpMethod(String otpMethod) {
	        this.otpMethod = otpMethod;
	    }


	    public boolean isAcceptedTerms() {
	        return acceptedTerms;
	    }

	    public void setAcceptedTerms(boolean acceptedTerms) {
	        this.acceptedTerms = acceptedTerms;
	    }

}
