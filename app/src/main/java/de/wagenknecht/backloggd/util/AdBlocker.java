package de.wagenknecht.backloggd.util;

import android.content.Context;
import android.webkit.WebResourceResponse;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import java.io.ByteArrayInputStream;
import java.util.Locale;

/**
 * Keeps ads and trackers out of the WebView. Backloggd sells its ad space through Venatus
 * (hb.vntsm.com, the "prosper-adframe" slots), which runs a header-bidding auction against many ad
 * exchanges and ends in Google's ad server; the site also loads Google Analytics. Requests to those
 * hosts never leave the device, and adblock.css hides the slots they would have filled.
 */
public final class AdBlocker {

    public static final String PREF_KEY = "block_ads";
    /** Same default as in preferences.xml. */
    private static final boolean DEFAULT_ENABLED = true;

    /** Blocked along with all their subdomains. */
    private static final String[] BLOCKED_DOMAINS = {
            // Venatus, Backloggd's ad partner.
            "vntsm.com", "vntsm.io", "venatus.com", "venatusmedia.com",
            // Google's ad serving and analytics.
            "doubleclick.net", "googlesyndication.com", "googletagservices.com",
            "googleadservices.com", "googletagmanager.com", "google-analytics.com",
            "adservice.google.com", "adtrafficquality.google",
            // Exchanges and bidders of the header-bidding auction.
            "adnxs.com", "rubiconproject.com", "pubmatic.com", "openx.net", "criteo.com",
            "criteo.net", "amazon-adsystem.com", "casalemedia.com", "3lift.com",
            "sharethrough.com", "smartadserver.com", "teads.tv", "adsrvr.org", "yieldmo.com",
            "33across.com", "gumgum.com", "media.net", "onetag-sys.com", "sonobi.com",
            "seedtag.com", "richaudience.com", "improvedigital.com", "adform.net", "rlcdn.com",
            "id5-sync.com", "liadm.com", "bidswitch.net", "lijit.com", "sovrn.com",
            "adsafeprotected.com", "moatads.com", "doubleverify.com", "scorecardresearch.com",
            "quantserve.com", "quantcount.com", "taboola.com", "outbrain.com",
    };

    private AdBlocker() {}

    public static boolean isEnabled(@NonNull Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(PREF_KEY, DEFAULT_ENABLED);
    }

    /** Whether a request to this host is an ad or tracker, e.g. "securepubads.g.doubleclick.net". */
    public static boolean isBlockedHost(@Nullable String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        host = host.toLowerCase(Locale.ROOT);
        // A fully qualified name may end in a dot.
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        for (String domain : BLOCKED_DOMAINS) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                return true;
            }
        }
        return false;
    }

    /**
     * What a blocked request gets instead: an empty answer, so a blocked script loads and does
     * nothing. The site already copes with that: it only waits a while for the ad libraries and
     * then gives up.
     */
    @NonNull
    public static WebResourceResponse emptyResponse() {
        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
    }
}
