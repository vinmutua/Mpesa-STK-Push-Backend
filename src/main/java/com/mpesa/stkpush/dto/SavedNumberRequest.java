package com.mpesa.stkpush.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SavedNumberRequest {

    @NotBlank(message = "Label is required")
    private String label;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?254[17]\\d{8}$", message = "Invalid phone number format. Use +254XXXXXXXXX")
    private String phone;

    private String type; // PRIMARY, WORK, RECURRING

    private Boolean isDefault;
}
