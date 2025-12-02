package gr.hua.dit.project.mycitygov.core.security;

import gr.hua.dit.project.mycitygov.core.model.UserType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.Collections;

/**
 * Immutable view implementing Spring's {@link UserDetails} for representing a user in runtime.
 */
public final class ApplicationUserDetails implements UserDetails {

    // ADDED: Serial Version UID to prevent InvalidClassException during session deserialization updates
    @Serial
    private static final long serialVersionUID = 1L;

    private final long userId;
    private final String idNumber;
    private final String emailAddress;
    private final String passwordHash;
    private final UserType type;
    private final String firstName;
    private final String lastName;

    public ApplicationUserDetails(final long userId,
                                  final String idNumber,
                                  final String emailAddress,
                                  final String passwordHash,
                                  final UserType type,
                                  final String firstName,
                                  final String lastName) {
        if (userId <= 0) throw new IllegalArgumentException("User ID must be positive");
        if (emailAddress == null || emailAddress.isBlank()) throw new IllegalArgumentException("Email cannot be null or blank");
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("Password hash cannot be null or blank");
        if (type == null) throw new NullPointerException("UserType cannot be null");

        this.userId = userId;
        this.idNumber = idNumber;
        this.emailAddress = emailAddress;
        this.passwordHash = passwordHash;
        this.type = type;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public long userId() {
        return this.userId;
    }

    public String idNumber() {
        return this.idNumber;
    }

    public String firstName() { return this.firstName; }

    public String lastName() { return this.lastName; }

    public UserType type() {
        return this.type;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        final String role;
        if (this.type == UserType.EMPLOYEE) role = "ROLE_EMPLOYEE";
        else if (this.type == UserType.CITIZEN) role = "ROLE_CITIZEN";
        else if (this.type == UserType.ADMIN) role = "ROLE_ADMIN";
        else throw new RuntimeException("Invalid type: " + this.type);
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        return this.emailAddress;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}