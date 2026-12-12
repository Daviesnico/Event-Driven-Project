package com.hospital.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ValidationTest {
 @Test void requiredRejectsBlank(){assertNotNull(Validation.required("  ","Name"));}
 @Test void phoneAcceptsDigits(){assertTrue(Validation.validPhone("+232 76 123456"));}
 @Test void phoneRejectsLetters(){assertFalse(Validation.validPhone("call-me"));}
 @Test void dateRequiresIsoFormat(){assertTrue(Validation.validDate("2026-11-20"));assertFalse(Validation.validDate("20/11/2026"));}
 @Test void usernameRules(){assertTrue(Validation.validUsername("dr.kamara"));assertFalse(Validation.validUsername("ab"));assertFalse(Validation.validUsername("has space"));}
 @Test void passwordNeedsSixCharacters(){assertNotNull(Validation.passwordProblem("12345".toCharArray()));assertNull(Validation.passwordProblem("123456".toCharArray()));}
}
