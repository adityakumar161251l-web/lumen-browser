package com.smartbrowser.app;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AdBlockEngineTest {

    @Test
    public void ignoresAppScopedAndDomainScopedRules() {
        assertNull(AdBlockEngine.extractDomainFromRule("||media-amazon.com^$app=com.offerup"));
        assertNull(AdBlockEngine.extractDomainFromRule("||s3.amazonaws.com^$app=privacy.explorer.fast.safe.browser"));
        assertNull(AdBlockEngine.extractDomainFromRule("||cloudfront.net^$domain=buffsports.io|chessgames.com"));
        assertNull(AdBlockEngine.extractDomainFromRule("||amazonaws.com^$domain=animeflv.net"));
        assertNull(AdBlockEngine.extractDomainFromRule("||example.com^$badfilter"));
    }

    @Test
    public void ignoresPathWildcardAndTypeScopedRules() {
        assertNull(AdBlockEngine.extractDomainFromRule("||s3.amazonaws.com^*/secure.js"));
        assertNull(AdBlockEngine.extractDomainFromRule("||example.com/ads/banner.js"));
        assertNull(AdBlockEngine.extractDomainFromRule("||example.com^$script"));
        assertNull(AdBlockEngine.extractDomainFromRule("||example.com^$image,third-party"));
        assertNull(AdBlockEngine.extractDomainFromRule("@@||ads.example.com^"));
        assertNull(AdBlockEngine.extractDomainFromRule("example.com##.ad-box"));
    }

    @Test
    public void acceptsValidAdDomainsAndHostsLines() {
        assertEquals("doubleclick.net", AdBlockEngine.extractDomainFromRule("||doubleclick.net^"));
        assertEquals("adstudio.cloud", AdBlockEngine.extractDomainFromRule("||adstudio.cloud^$third-party"));
        assertEquals("badpop.xyz", AdBlockEngine.extractDomainFromRule("||badpop.xyz^$popup,important"));
        assertEquals("tracker.example.org", AdBlockEngine.extractDomainFromRule("0.0.0.0 tracker.example.org # inline comment"));
        assertEquals("ads.custom.net", AdBlockEngine.extractDomainFromRule("127.0.0.1 www.ads.custom.net"));
        assertEquals("plain.adhost.io", AdBlockEngine.extractDomainFromRule("plain.adhost.io"));
    }

    @Test
    public void protectsAmazonCdnAndSharedAssetSubdomainsWithoutWhitelistingAds() {
        assertTrue(AdBlockEngine.isSafeHost("m.media-amazon.com"));
        assertTrue(AdBlockEngine.isSafeHost("images-eu.ssl-images-amazon.com"));
        assertTrue(AdBlockEngine.isSafeHost("cloudfront.net"));
        assertTrue(AdBlockEngine.isSafeHost("s3.amazonaws.com"));
        assertFalse(AdBlockEngine.isSafeHost("ads.youtube.com"));
        assertFalse(AdBlockEngine.isSafeHost("pixel.facebook.com"));
        assertFalse(AdBlockEngine.isSafeHost("amazon-adsystem.com"));
        assertFalse(AdBlockEngine.isSafeHost("d10sbd116h2zht.cloudfront.net"));
    }
}
