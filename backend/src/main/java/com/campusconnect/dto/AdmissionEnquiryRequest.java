package com.campusconnect.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdmissionEnquiryRequest(

        @NotBlank(message = "Student name is required")
        @Size(max = 150)
        String studentName,

        @NotBlank(message = "Phone number is required")
        @Size(max = 30)
        String phone,

        @Email(message = "Enter a valid email address")
        @Size(max = 150)
        String email,

        @Size(max = 100)
        String interestedStream,

        @Size(max = 2000)
        String message
) {}
