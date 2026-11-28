package com.omnistore.model;

import java.io.Serializable;

public class ContactInfo implements Serializable {
    private String email;
    private String phone;
    private String address;
    private String socialHandle;

    public ContactInfo() {}

    public ContactInfo(String email, String phone, String address, String socialHandle) {
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.socialHandle = socialHandle;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getSocialHandle() { return socialHandle; }
    public void setSocialHandle(String socialHandle) { this.socialHandle = socialHandle; }
}
