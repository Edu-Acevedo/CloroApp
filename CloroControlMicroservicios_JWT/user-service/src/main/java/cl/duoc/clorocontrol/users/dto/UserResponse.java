package cl.duoc.clorocontrol.users.dto;

import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.entity.UserRole;
import java.util.Set;

public record UserResponse(
        Long id,
        String email,
        UserRole role,
        Set<String> assignedFarms,
        boolean canRegisterMeasurements,
        boolean canRegisterActions,
        boolean canValidateActions,
        boolean active,
        Long createdAt,
        Long updatedAt
) {
    public static UserResponse from(UserEntity user) {
        UserRole role = user.getRole();
        return new UserResponse(
                user.getId(), user.getEmail(), role, user.getAssignedFarms(),
                role == UserRole.OPERARIO || role == UserRole.SUPERVISOR,
                role == UserRole.OPERARIO || role == UserRole.SUPERVISOR,
                role == UserRole.SUPERVISOR,
                user.isActive(), user.getCreatedAt(), user.getUpdatedAt()
        );
    }
}
