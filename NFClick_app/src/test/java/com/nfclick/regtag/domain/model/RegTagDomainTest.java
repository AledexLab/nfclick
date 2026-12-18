package com.nfclick.regtag.domain.model;

import com.nfclick.regtag.domain.exception.InvalidRegTagException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RegTagDomainTest {

    @Test
    void createsValidTagAndNormalizesFields() {
        RegTag tag = new RegTag(" 04A1B2 ", " user@example.com ", "+358 40 123-4567");

        assertNull(tag.getRegTagId());
        assertEquals("04A1B2", tag.getTagUid());
        assertEquals("user@example.com", tag.getUserEmail());
        assertEquals("+358401234567", tag.getUserPhone());
        assertNotNull(tag.getRegistrationDate());
    }

    @Test
    void acceptsPhoneWithParenthesesAndSpaces() {
        RegTag tag = new RegTag("UID1", "a@b.io", "+7 (916) 123-45-67");
        assertEquals("+79161234567", tag.getUserPhone());
    }

    @Test
    void rejectsNullOrBlankUid() {
        assertThrows(InvalidRegTagException.class, () -> new RegTag(null, "a@b.io", "+79161234567"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("   ", "a@b.io", "+79161234567"));
    }

    @Test
    void rejectsInvalidEmail() {
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", null, "+79161234567"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "", "+79161234567"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "no-at-sign", "+79161234567"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b", "+79161234567"));
    }

    @Test
    void rejectsInvalidPhone() {
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b.io", null));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b.io", " "));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b.io", "12345"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b.io", "+0123456789"));
        assertThrows(InvalidRegTagException.class, () -> new RegTag("UID1", "a@b.io", "+7916abc4567"));
    }

    @Test
    void restoreConstructorKeepsValuesWithoutValidation() {
        LocalDateTime date = LocalDateTime.of(2026, 1, 1, 12, 0);
        RegTag tag = new RegTag(5L, "UID1", "a@b.io", "+79161234567", date);

        assertEquals(5L, tag.getRegTagId());
        assertEquals(date, tag.getRegistrationDate());
    }
}
