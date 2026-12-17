package com.ngodms.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "ADMIN-side account payload; used for create (full) and update (partial).")
public class UserRequest {

    @Schema(description = "Display name", example = "Grace Mensah")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    @Schema(description = "Unique login email", example = "grace@ngo.org")
    @Email(message = "Email must be a valid address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Schema(description = "Initial or replacement password; optional on update, required on create. "
            + "8-72 characters with upper-case, lower-case and a digit")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters long")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one upper-case letter, one lower-case letter and one digit")
    private String password;

    @Schema(description = "Role: ADMIN, INSTRUCTOR or STUDENT (legacy MANAGER spelling accepted for ADMIN)")
    private String role;

    @Schema(description = "Contact phone number", example = "+233201234567")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNumber;

    @Schema(description = "Whether the account may sign in; omit to keep current value (true on create)")
    private Boolean active;
}
