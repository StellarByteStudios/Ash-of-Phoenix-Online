package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ein Benutzerkonto, das Inhalte bearbeiten darf (entspricht "sich als Editor ausgeben" aus der
 * Aufgabenstellung). BEWUSST getrennt vom simplen "Spieler/DM-Ansichtsmodus"
 * (siehe {@link Visibility} und {@code ViewModeController}) - ein Spieler muss sich NICHT
 * registrieren, um die Seite zu lesen oder in die DM-Ansicht zu wechseln; nur zum Bearbeiten
 * von Texten ist ein echtes Konto nötig.
 */
@Entity
@Table(name = "editor_account")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EditorAccount {

    public enum Role {
        /** Darf Seiteninhalte bearbeiten und neue Unterkapitel anlegen. */
        EDITOR,
        /** Darf zusätzlich andere Editor-Konten verwalten und die Navigationsstruktur umbauen. */
        ADMIN
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 80)
    private String username;

    /** BCrypt-Hash, niemals das Klartext-Passwort (siehe SecurityConfig: PasswordEncoder-Bean). */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role = Role.EDITOR;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    public EditorAccount(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}
