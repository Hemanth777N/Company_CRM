package com.companycrm.security;

import com.companycrm.entity.User;
import com.companycrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetailsService for Spring Security authentication
 * Loads user details from the database for login and authorization
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Load user details by email (username)
     * Converts database User entity to Spring Security UserDetails
     *
     * @param email the email address of the user
     * @return UserDetails object for authentication
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new CustomUserDetails(user);
    }

    /**
     * Load user details by user ID
     * Alternative method to find user by ID
     *
     * @param userId the user ID
     * @return UserDetails object if found
     * @throws UsernameNotFoundException if user not found
     */
    public UserDetails loadUserById(Long userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));

        return new CustomUserDetails(user);
    }

    /**
     * Inner class implementing UserDetails for Spring Security
     * Maps User entity to Spring Security's UserDetails interface
     */
    public static class CustomUserDetails implements UserDetails {

        private final Long id;
        private final String email;
        private final String password;
        private final String firstName;
        private final String lastName;
        private final Collection<? extends GrantedAuthority> authorities;
        private final boolean enabled;

        public CustomUserDetails(User user) {
            this.id = user.getId();
            this.email = user.getEmail();
            this.password = user.getPassword();
            this.firstName = user.getFirstName();
            this.lastName = user.getLastName();
            this.authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
            );
            this.enabled = user.getEnabled();
        }

        /**
         * Get user ID
         */
        public Long getId() {
            return id;
        }

        /**
         * Get user email
         */
        public String getEmail() {
            return email;
        }

        /**
         * Get user first name
         */
        public String getFirstName() {
            return firstName;
        }

        /**
         * Get user last name
         */
        public String getLastName() {
            return lastName;
        }

        /**
         * Get user full name
         */
        public String getFullName() {
            return firstName + " " + lastName;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return authorities;
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public String getUsername() {
            return email;
        }

        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return true;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return enabled;
        }
    }
}

