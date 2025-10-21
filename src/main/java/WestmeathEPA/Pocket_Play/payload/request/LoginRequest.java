package WestmeathEPA.Pocket_Play.payload.request;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank //Ensures the field is not null and contains at least one non-whitespace character
    private String username;

    @NotBlank
    private String password;

}
