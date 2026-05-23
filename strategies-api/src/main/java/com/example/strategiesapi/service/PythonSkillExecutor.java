package com.example.strategiesapi.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PythonSkillExecutor {

    private static final String SKILLS_DIR = "classpath:skills";

    public String executeSkill(String skillName, String prompt) {
        String skillPath = SKILLS_DIR + File.separator + skillName + ".py";
        File skillFile = new File(skillPath);

        if (!skillFile.exists()) {
            log.error("Skill file not found: {}", skillPath);
            return "Skill not found: " + skillName;
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder("python", skillPath, prompt);
            processBuilder.directory(new File(System.getProperty("user.dir")));
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("Python script execution failed with exit code: {}", exitCode);
                return "Error executing skill: " + skillName;
            }

            return output.toString().trim();
        } catch (Exception e) {
            log.error("Error executing Python skill: {}", e.getMessage(), e);
            return "Error executing skill: " + e.getMessage();
        }
    }

}
