package com.smartbrowser.app;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SmartSecurityUtilsTest {

    @Test
    public void normalizeHostStripsSchemeWwwPortAndPath() {
        assertEquals("bank.example.com", SmartSecurityUtils.normalizeHost("https://www.bank.example.com:8443/login?a=1#top"));
        assertEquals("evil.com", SmartSecurityUtils.normalizeHost("https://trusted.com@evil.com/phish"));
    }

    @Test
    public void passwordMatchingBlocksPhishingAndSharedSuffixes() {
        assertTrue(SmartSecurityUtils.isHostMatchForPassword("login.bank.com", "bank.com"));
        assertTrue(SmartSecurityUtils.isHostMatchForPassword("www.bank.com", "bank.com"));
        assertFalse(SmartSecurityUtils.isHostMatchForPassword("bank.com.evil.site", "bank.com"));
        assertFalse(SmartSecurityUtils.isHostMatchForPassword("bank.com", "login.bank.com"));
        assertFalse(SmartSecurityUtils.isHostMatchForPassword("evil.github.io", "github.io"));
        assertFalse(SmartSecurityUtils.isHostMatchForPassword("other.co.in", "co.in"));
    }

    @Test
    public void userscriptMatchingBlocksLookalikes() {
        assertTrue(SmartSecurityUtils.isUserscriptHostMatch("www.google.com", "google.com"));
        assertTrue(SmartSecurityUtils.isUserscriptHostMatch("mail.google.com", "*.google.com"));
        assertFalse(SmartSecurityUtils.isUserscriptHostMatch("google.com.evil.site", "google.com"));
        assertFalse(SmartSecurityUtils.isUserscriptHostMatch("notgoogle.com", "google.com"));
        assertTrue(SmartSecurityUtils.isUserscriptHostMatch("anything.org", "*"));
    }

    @Test
    public void httpAndAiBaseUrlChecksEnforceSafeSchemes() {
        assertTrue(SmartSecurityUtils.isHttpOrHttpsUrl("https://example.com"));
        assertTrue(SmartSecurityUtils.isHttpOrHttpsUrl("http://example.com"));
        assertFalse(SmartSecurityUtils.isHttpOrHttpsUrl("javascript:alert(1)"));
        assertFalse(SmartSecurityUtils.isHttpOrHttpsUrl("file:///etc/passwd"));
        assertTrue(SmartSecurityUtils.isSecureAiBaseUrl("https://api.openai.com/v1"));
        assertTrue(SmartSecurityUtils.isSecureAiBaseUrl("http://localhost:11434/v1"));
        assertFalse(SmartSecurityUtils.isSecureAiBaseUrl("http://insecure.example.com/v1"));
    }
}
