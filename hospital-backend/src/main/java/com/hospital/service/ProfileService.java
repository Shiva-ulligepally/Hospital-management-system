package com.hospital.service;

import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
    String uploadProfilePicture(Long userId, MultipartFile file);
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
