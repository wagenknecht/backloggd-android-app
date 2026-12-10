package de.wagenknecht.backloggd.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AdBlockerTest {

    @Test
    public void blocksTheSitesAdPartner() {
        assertTrue(AdBlocker.isBlockedHost("hb.vntsm.com"));
        assertTrue(AdBlocker.isBlockedHost("vntsm.com"));
    }

    @Test
    public void blocksSubdomainsOfAdAndTrackerDomains() {
        assertTrue(AdBlocker.isBlockedHost("securepubads.g.doubleclick.net"));
        assertTrue(AdBlocker.isBlockedHost("www.googletagmanager.com"));
        assertTrue(AdBlocker.isBlockedHost("ib.adnxs.com"));
    }

    @Test
    public void ignoresCaseAndATrailingDot() {
        assertTrue(AdBlocker.isBlockedHost("HB.VNTSM.COM"));
        assertTrue(AdBlocker.isBlockedHost("hb.vntsm.com."));
    }

    @Test
    public void letsTheSiteThrough() {
        assertFalse(AdBlocker.isBlockedHost("backloggd.com"));
        assertFalse(AdBlocker.isBlockedHost("static.backloggd.com"));
        assertFalse(AdBlocker.isBlockedHost("images.igdb.com"));
        assertFalse(AdBlocker.isBlockedHost("fonts.googleapis.com"));
    }

    @Test
    public void matchesWholeLabelsOnly() {
        // Ends in a blocked name but is a different domain.
        assertFalse(AdBlocker.isBlockedHost("notvntsm.com"));
        assertFalse(AdBlocker.isBlockedHost("vntsm.com.example.org"));
    }

    @Test
    public void letsNoHostThrough() {
        assertFalse(AdBlocker.isBlockedHost(null));
        assertFalse(AdBlocker.isBlockedHost(""));
    }
}
