package org.example.dto;

import java.util.Map;

/**
 * @author hull
 * @since 2025/9/25 10:27
 */
public class UiState {

    private final Map<String, String> processStatus;
    private final String persona; // This is the PROCESSED persona (with {tasks} replaced)
    private final String rawPersonaTemplate; // This is the RAW template

    public UiState(Map<String, String> processStatus, String persona, String rawPersonaTemplate) {
        this.processStatus = processStatus;
        this.persona = persona;
        this.rawPersonaTemplate = rawPersonaTemplate;
    }

    public Map<String, String> getProcessStatus() {
        return processStatus;
    }

    public String getPersona() {
        return persona;
    }

    // This is the new method the HTML page needs
    public String getRawPersonaTemplate() {
        return rawPersonaTemplate;
    }
}
