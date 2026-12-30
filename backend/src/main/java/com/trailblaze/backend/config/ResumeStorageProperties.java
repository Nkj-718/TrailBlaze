
package com.trailblaze.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.resume.storage")
public record ResumeStorageProperties(String location) {
}
