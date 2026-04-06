package com.hospital.dto;
import lombok.Data;
import java.util.Set;

@Data
public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String profilePicture;
    private Set<String> roles;
    private boolean enabled;
}
