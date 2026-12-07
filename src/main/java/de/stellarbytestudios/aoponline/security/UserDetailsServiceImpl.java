package de.stellarbytestudios.aoponline.security;

import de.stellarbytestudios.aoponline.domain.EditorAccount;
import de.stellarbytestudios.aoponline.repository.EditorAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Bindeglied zwischen Spring Security (das intern mit {@link UserDetails} arbeitet) und unserer
 * eigenen {@link EditorAccount}-Entität. Übersetzt {@code EditorAccount.Role} in das von
 * Spring Security erwartete Präfix "ROLE_" (z.B. {@code EDITOR} -> {@code ROLE_EDITOR}),
 * damit {@code hasAnyRole("EDITOR", "ADMIN")} in {@code SecurityConfig} funktioniert.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EditorAccountRepository editorAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        EditorAccount account = editorAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Unbekannter Benutzer: " + username));

        return User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .disabled(!account.isEnabled())
                .authorities(new SimpleGrantedAuthority("ROLE_" + account.getRole().name()))
                .build();
    }
}
