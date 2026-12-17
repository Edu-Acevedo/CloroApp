package cl.duoc.clorocontrol.users.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(
        name = "uk_users_email", columnNames = "email"))
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_assigned_farms", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "farm_name", nullable = false, length = 100)
    private Set<String> assignedFarms = new LinkedHashSet<>();

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;

    protected UserEntity() { }

    public UserEntity(String email, String passwordHash, UserRole role, Set<String> assignedFarms) {
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.role = role;
        this.assignedFarms = normalizeFarms(assignedFarms);
        this.active = true;
        this.createdAt = System.currentTimeMillis();
    }

    public void updateProfile(String email, UserRole role, Set<String> assignedFarms, Boolean active) {
        this.email = normalizeEmail(email);
        this.role = role;
        this.assignedFarms = normalizeFarms(assignedFarms);
        if (active != null) this.active = active;
        this.updatedAt = System.currentTimeMillis();
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
        this.updatedAt = System.currentTimeMillis();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = System.currentTimeMillis();
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private static Set<String> normalizeFarms(Set<String> farms) {
        Set<String> normalized = new LinkedHashSet<>();
        if (farms != null) {
            farms.stream().filter(f -> f != null && !f.isBlank())
                    .map(String::trim).forEach(normalized::add);
        }
        return normalized;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public Set<String> getAssignedFarms() { return Set.copyOf(assignedFarms); }
    public boolean isActive() { return active; }
    public Long getCreatedAt() { return createdAt; }
    public Long getUpdatedAt() { return updatedAt; }
}
