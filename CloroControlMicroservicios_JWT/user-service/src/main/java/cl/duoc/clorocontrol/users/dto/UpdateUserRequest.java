package cl.duoc.clorocontrol.users.dto;

import cl.duoc.clorocontrol.users.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateUserRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotNull UserRole role,
        @NotEmpty Set<@NotBlank String> assignedFarms,
        @Size(min = 6, max = 72) String password,
        Boolean active
) { }
