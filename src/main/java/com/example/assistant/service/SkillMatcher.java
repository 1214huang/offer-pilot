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

/**
 * 技能匹配器。
 * 启动时读取 resources/skills.txt，把每个技能和它的别名编译成正则；
 * 匹配 JD 时扫描全文，返回命中的标准技能名。
 */
@Component
public class SkillMatcher {

    /** key = 标准技能名，value = 该技能所有别名的正则 */
    private final Map<String, List<Pattern>> dictionary = new LinkedHashMap<>();

    /**
     * 加载技能词典。
     * 每行格式：标准名,别名1,别名2
     * 例如：Spring Boot,spring boot,springboot
     */
    @PostConstruct
    public void loadDictionary() {
        ClassPathResource resource = new ClassPathResource("skills.txt");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // 跳过空行和注释
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                String canonical = parts[0].trim();
                List<Pattern> patterns = new ArrayList<>();
                if (parts.length == 1) {
                    patterns.add(buildPattern(canonical));
                } else {
                    // 第一个是标准名，后面每个都是别名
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

    /** 扫描一段文本，返回其中出现的所有标准技能名 */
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

    /**
     * 给别名加边界，避免误匹配。
     * 例如 Java 不会匹配到 JavaScript，SQL 不会匹配到 MySQL。
     */
    private Pattern buildPattern(String alias) {
        String quoted = Pattern.quote(alias.toLowerCase(Locale.ROOT));
        return Pattern.compile("(?i)(?<![A-Za-z0-9+#.])" + quoted + "(?![A-Za-z0-9+#.])");
    }
}
