package com.ngodms.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Account create/update payload. All fields are optional for updates; fullName and email are required on create. */
@Data
public class UserRequest {

    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    @Email(message = "Email must be a valid address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    /** Optional on update, required on create. Must meet complexity rules. */
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters long")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one upper-case letter, one lower-case letter and one digit")
    private String password;

    /** ADMIN, INSTRUCTOR or STUDENT (legacy MANAGER accepted as ADMIN). */
    private String role;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNumber;

    /** Null on update means keep existing value; defaults to true on create. */
    private Boolean active;

    /** Short bio shown on the profile page. */
    private String bio;

    /** URL to the user's profile picture/avatar. */
    private String profileImageUrl;

    /** NGO, department or unit this person belongs to. */
    private String organization;
}
