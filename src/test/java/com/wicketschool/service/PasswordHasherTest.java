package com.wicketschool.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A plain unit test: no Spring, no database. */
class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher(1_000);

    @Test
    void hashIsNotThePasswordAndContainsTheAlgorithmAndWorkFactor() {
        String hash = hasher.hash("correct horse");

        assertThat(hash).doesNotContain("correct horse");
        assertThat(hash).startsWith("pbkdf2-sha256$1000$");
        assertThat(hash.split("\\$")).hasSize(4);
    }

    @Test
    void matchesTheRightPasswordOnly() {
        String hash = hasher.hash("correct horse");

        assertThat(hasher.matches("correct horse", hash)).isTrue();
        assertThat(hasher.matches("Correct horse", hash)).isFalse();
        assertThat(hasher.matches("", hash)).isFalse();
    }

    @Test
    void sameKeyGivesDifferentHashesBecauseOfTheRandomSalt() {
        assertThat(hasher.hash("secret")).isNotEqualTo(hasher.hash("secret"));
    }

    @Test
    void verifiesHashesCreatedWithAnotherWorkFactor() {
        String oldHash = new PasswordHasher(500).hash("secret");

        assertThat(hasher.matches("secret", oldHash)).isTrue();
    }

    @Test
    void neverThrowsOnMalformedInput() {
        assertThat(hasher.matches("secret", null)).isFalse();
        assertThat(hasher.matches(null, hasher.hash("secret"))).isFalse();
        assertThat(hasher.matches("secret", "plain-text")).isFalse();
        assertThat(hasher.matches("secret", "pbkdf2-sha256$abc$!!$??")).isFalse();
        assertThat(hasher.matches("secret", "md5$1$aaaa$bbbb")).isFalse();
    }

    @Test
    void rejectsANonPositiveWorkFactor() {
        assertThatThrownBy(() -> new PasswordHasher(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
