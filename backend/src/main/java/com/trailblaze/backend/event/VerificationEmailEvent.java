
package com.trailblaze.backend.event;

public record VerificationEmailEvent(
        String recipient,
        String verificationToken
) {
}
