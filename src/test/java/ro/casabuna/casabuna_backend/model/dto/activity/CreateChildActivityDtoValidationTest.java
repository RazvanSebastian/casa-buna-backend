package ro.casabuna.casabuna_backend.model.dto.activity;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateChildActivityDtoValidationTest {

    @Test
    void shouldRejectMissingAndInvalidIds() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();

        assertFalse(validator.validate(new CreateChildActivityDto(
                null, 1L, LocalDateTime.now(), null
        )).isEmpty());
        assertFalse(validator.validate(new CreateChildActivityDto(
                0L, 1L, LocalDateTime.now(), null
        )).isEmpty());
        assertFalse(validator.validate(new CreateChildActivityDto(
                1L, null, LocalDateTime.now(), null
        )).isEmpty());
        assertFalse(validator.validate(new CreateChildActivityDto(
                1L, -1L, LocalDateTime.now(), null
        )).isEmpty());
    }

    @Test
    void shouldRejectMissingFutureOrOverlongFields() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();

        assertFalse(validator.validate(new CreateChildActivityDto(
                1L, 1L, null, null
        )).isEmpty());
        assertFalse(validator.validate(new CreateChildActivityDto(
                1L, 1L, LocalDateTime.now().plusMinutes(1), null
        )).isEmpty());
        assertFalse(validator.validate(new CreateChildActivityDto(
                1L, 1L, LocalDateTime.now(), "x".repeat(256)
        )).isEmpty());
    }

    @Test
    void shouldAcceptValidDto() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();

        assertTrue(validator.validate(new CreateChildActivityDto(
                1L, 1L, LocalDateTime.now().minusMinutes(1), "Valid notes"
        )).isEmpty());
    }
}
