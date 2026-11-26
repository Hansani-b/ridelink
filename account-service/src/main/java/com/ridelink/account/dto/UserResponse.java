package com.ridelink.account.dto;

import com.ridelink.account.model.User;

public class UserResponse {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private String status;

    public static UserResponse from(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId();
        r.email = u.getEmail();
        r.fullName = u.getFullName();
        r.phone = u.getPhone();
        r.role = u.getRole().name();
        r.status = u.getStatus().name();
        return r;
    }

    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
}