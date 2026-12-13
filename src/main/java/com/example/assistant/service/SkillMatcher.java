package com.example.assistant.service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class SkillMatcher {

    private final Map<String, List<Pattern>> dictionary = new LinkedHashMap<>();

    @PostConstruct
    public void loadDictionary() {
        ClassPathResource resource = new ClassPathResource("skills.txt");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                String canonical = parts[0].trim();
                List<Pattern> patterns = new ArrayList<>();
                if (parts.length == 1) {
                    patterns.add(buildPattern(canonical));
                } else {
                    for (int i = 1; i < parts.length; i++) {
                        String alias = parts[i].trim();
                        if (!alias.isEmpty()) {
                            patterns.add(buildPattern(alias));
                        }
                    }
                }
                dictionary.put(canonical, patterns);
            }
        } catch (Exception e) {
            throw new IllegalStateException("加载 skills.txt 失败", e);
        }
    }

    public Set<String> match(String text) {
        Set<String> matched = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return matched;
        }
        for (Map.Entry<String, List<Pattern>> entry : dictionary.entrySet()) {
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(text).find()) {
                    matched.add(entry.getKey());
                    break;
                }
            }
        }
        return matched;
    }

    private Pattern buildPattern(String alias) {
        String quoted = Pattern.quote(alias.toLowerCase(Locale.ROOT));
        return Pattern.compile("(?i)(?<![A-Za-z0-9+#.])" + quoted + "(?![A-Za-z0-9+#.])");
    }
}
