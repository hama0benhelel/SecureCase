package tn.epi.securecase;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

// Active le profil "monitoring" pour que MonitoringSecurityConfig soit chargée.
// Le mot de passe ci-dessous est factice et ne sert qu'aux tests.
@SpringBootTest(properties = "monitoring.password=test-only-password")
@AutoConfigureMockMvc
@ActiveProfiles("monitoring")
class MonitoringSecurityConfigTest {

    private static final String PROMETHEUS = "/actuator/prometheus";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void prometheusWithoutCredentialsIsUnauthorized() throws Exception {
        mockMvc.perform(get(PROMETHEUS))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void prometheusWithWrongPasswordIsUnauthorized() throws Exception {
        mockMvc.perform(get(PROMETHEUS).with(httpBasic("prometheus", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void prometheusWithMetricsUserIsOk() throws Exception {
        mockMvc.perform(get(PROMETHEUS).with(httpBasic("prometheus", "test-only-password")))
                .andExpect(status().isOk());
    }

    @Test
    void prometheusRejectsNonGetMethods() throws Exception {
        mockMvc.perform(post(PROMETHEUS).with(httpBasic("prometheus", "test-only-password")))
                .andExpect(status().isForbidden());
    }

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void otherEndpointsRequireAuthentication() throws Exception {
        // Selon l'entry point choisi (formLogin ou httpBasic): 302 ou 401.
        mockMvc.perform(get("/actuator/info"))
                .andExpect(result -> {
                    int code = result.getResponse().getStatus();
                    assertTrue(code == 302 || code == 401, "statut inattendu: " + code);
                });
    }
}
