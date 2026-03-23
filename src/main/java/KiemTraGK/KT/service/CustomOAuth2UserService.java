package KiemTraGK.KT.service;

import KiemTraGK.KT.entity.Role;
import KiemTraGK.KT.entity.Student;
import KiemTraGK.KT.repository.RoleRepository;
import KiemTraGK.KT.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId(); // "google"
        String providerId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        Student student = studentRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> {
                    // Check if email already exists
                    return studentRepository.findByEmail(email).orElseGet(() -> {
                        Role studentRole = roleRepository.findByName("STUDENT")
                                .orElseThrow(() -> new RuntimeException("Role STUDENT not found"));
                        String username = email.split("@")[0] + "_" + provider;
                        Student newStudent = Student.builder()
                                .username(username)
                                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                                .email(email)
                                .provider(provider)
                                .providerId(providerId)
                                .roles(new HashSet<>(Set.of(studentRole)))
                                .build();
                        return studentRepository.save(newStudent);
                    });
                });

        // Update provider info if missing
        if (student.getProvider() == null) {
            student.setProvider(provider);
            student.setProviderId(providerId);
            studentRepository.save(student);
        }

        Set<org.springframework.security.core.GrantedAuthority> authorities = student.getRoles().stream()
                .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        "ROLE_" + role.getName()))
                .collect(Collectors.toSet());

        Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());
        attributes.put("username", student.getUsername());

        return new DefaultOAuth2User(authorities, attributes, "username");
    }
}
