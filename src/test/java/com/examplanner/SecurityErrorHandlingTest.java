package com.examplanner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.examplanner.config.AppUserDetails;
import com.examplanner.config.JwtService;
import com.examplanner.entity.Role;
import com.examplanner.entity.User;
import com.examplanner.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void invalidBearerTokenReturnsUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/admin/users").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void invigilatorAccessingAdminEndpointReturnsForbiddenJson() throws Exception {
        User invigilator = userRepository.findByUsername("invigilator-security-test")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("invigilator-security-test")
                        .password("unused")
                        .fullName("Invigilator Security Test")
                        .email("invigilator-security-test@examplanner.com")
                        .role(Role.ROLE_INVIGILATOR)
                        .enabled(true)
                        .build()));

        String token = jwtService.generateToken(new AppUserDetails(invigilator));

        mockMvc.perform(get("/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void openApiDocsArePublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }
}
