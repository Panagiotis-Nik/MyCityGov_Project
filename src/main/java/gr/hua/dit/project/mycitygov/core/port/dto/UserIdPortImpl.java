package gr.hua.dit.project.mycitygov.core.port.dto;

import gr.hua.dit.project.mycitygov.config.RestApiClientConfig;
import gr.hua.dit.project.mycitygov.core.port.UserIdPort;
import gr.hua.dit.project.mycitygov.core.port.dto.UserIdValidationResult;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Implementation of UserIdPort.
 * In a real scenario, this would call an external API. Here we mock it.
 */
@Service
public class UserIdPortImpl implements UserIdPort {

    private final RestTemplate restTemplate;

    public UserIdPortImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public UserIdValidationResult validateUserId(String idNumber) {
        // Mock implementation: Always valid for now.
        // In a real app, use restTemplate.getForObject(...)

        if (idNumber == null || idNumber.isBlank()) {
            return new UserIdValidationResult(idNumber, false, null, null);
        }

        // Simulating a successful lookup
        return new UserIdValidationResult(idNumber, true, "MockFirstName", "MockLastName");
    }
}