package cl.duoc.clorocontrol.measurements.security;

import java.util.Set;

/** Identidad y permisos transportados en el JWT emitido por User Service. */
public record AuthenticatedUser(String email, String role, Set<String> assignedFarms) {
    public boolean isOperario() { return "OPERARIO".equals(role); }
    public boolean isSupervisor() { return "SUPERVISOR".equals(role); }
    public boolean isJefatura() { return "JEFATURA".equals(role); }
    public boolean isAuditor() { return "AUDITOR".equals(role); }
    public boolean canRegister() { return isOperario() || isSupervisor(); }
    public boolean canAccessFarm(String farm) {
        return isJefatura() || (farm != null && assignedFarms.contains(farm));
    }
}
