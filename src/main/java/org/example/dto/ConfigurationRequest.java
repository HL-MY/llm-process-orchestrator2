package org.example.dto;

import java.util.List;

/**
 * @author hull
 * @since 2025/9/25 14:03
 */
public class ConfigurationRequest {
    private List<String> processes;
    private String personaTemplate;

    // Getters and Setters
    public List<String> getProcesses() {
        return processes;
    }

    public void setProcesses(List<String> processes) {
        this.processes = processes;
    }

    public String getPersonaTemplate() {
        return personaTemplate;
    }

    public void setPersonaTemplate(String personaTemplate) {
        this.personaTemplate = personaTemplate;
    }
}
