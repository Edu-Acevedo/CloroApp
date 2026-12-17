package cl.duoc.clorocontrol.users.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.duoc.clorocontrol.users.dto.UserResponse;
import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.entity.UserRole;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UserResponseTest {
    @Test
    void auditorRecibePermisosDeSoloLectura() {
        UserEntity user = new UserEntity("auditor@demo.cl", "hash", UserRole.AUDITOR,
                Set.of("Granja Norte", "Granja Central", "Granja Sur"));

        UserResponse response = UserResponse.from(user);

        assertTrue(response.assignedFarms().contains("Granja Norte"));
        assertFalse(response.canRegisterMeasurements());
        assertFalse(response.canRegisterActions());
        assertFalse(response.canValidateActions());
    }

    @Test
    void supervisorMantienePermisosDeRegistroYValidacion() {
        UserEntity user = new UserEntity("supervisor@demo.cl", "hash", UserRole.SUPERVISOR,
                Set.of("Granja Norte"));

        UserResponse response = UserResponse.from(user);

        assertTrue(response.canRegisterMeasurements());
        assertTrue(response.canRegisterActions());
        assertTrue(response.canValidateActions());
    }
}
