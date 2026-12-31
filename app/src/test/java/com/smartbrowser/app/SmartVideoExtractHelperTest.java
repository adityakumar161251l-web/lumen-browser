package com.smartbrowser.app;

import org.junit.Test;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SmartVideoExtractHelperTest {

    @Test
    public void matchesSharedUtmLinkWithActiveTab() {
        String activeTab = "https://xhamster46.desi/videos/sample-video-xhWPzhV";
        String shared = "https://xhamster46.desi/videos/sample-video-xhWPzhV?utm_source=ext_shared&utm_medium=referral&utm_campaign=link";
        assertTrue(SmartVideoExtractHelper.urlsMatchLoosely(shared, activeTab));
        assertTrue(SmartVideoExtractHelper.urlsMatchLoosely(shared, activeTab + "/"));
        assertTrue(SmartVideoExtractHelper.urlsMatchLoosely("http://www.xhamster46.desi/videos/sample-video-xhWPzhV/", shared));
        assertFalse(SmartVideoExtractHelper.urlsMatchLoosely(
            "https://xhamster46.desi/videos/other-video-1234",
            activeTab
        ));
    }

    @Test
    public void filtersPreviewAndTrailerUrls() {
        assertTrue(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://thumb-v-ec.xhcdn.com/a/abc_tpl.mp4"));
        assertTrue(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://cdn.example.com/previews/12345.mp4"));
        assertTrue(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://cdn.example.com/videos/clip_t.mp4"));
        assertTrue(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://cdn.example.com/160p.h264.mp4"));
        assertFalse(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://video-hw.xhcdn.com/media/hls/multi=256x144:144p,1280x720:720p/index.m3u8"));
        assertFalse(SmartVideoExtractHelper.isPreviewOrTrailerUrl("https://cdn.example.com/videos/720p.mp4"));
    }

    @Test
    public void extractsHlsAndHdMp4WhileIgnoringContentUrlTrailer() {
        String html = "<script type=\"application/ld+json\">"
            + "{\"@type\":\"VideoObject\",\"contentUrl\":\"https:\\/\\/thumb-v-ec.xhcdn.com\\/clips\\/demo_tpl.mp4\"}"
            + "</script>"
            + "<script>window.initials={"
            + "\"trailerUrl\":\"https:\\/\\/cdn.example.com\\/clips\\/teaser.mp4\","
            + "\"xplayerSettings\":{\"sources\":{\"hls\":{\"h264\":{\"url\":\"https:\\/\\/video-hw.xhcdn.com\\/key\\/index.m3u8?ttl=123\"}},"
            + "\"standard\":{\"h264\":[{\"quality\":\"720p\",\"url\":\"https:\\/\\/video-hw.xhcdn.com\\/key\\/720p.h264.mp4\"},"
            + "{\"quality\":\"480p\",\"url\":\"https:\\/\\/video-hw.xhcdn.com\\/key\\/480p.h264.mp4\"}]}}}"
            + "};</script>";

        List<SmartVideoExtractHelper.Candidate> list = SmartVideoExtractHelper.extractStructuredPlayerMedia(
            html, "https://xhamster46.desi/videos/sample-xhWPzhV"
        );
        boolean hasHls = false;
        boolean has720 = false;
        boolean has480 = false;
        for (SmartVideoExtractHelper.Candidate c : list) {
            assertFalse("Trailer clip should not be extracted: " + c.url, c.url.contains("teaser.mp4"));
            assertFalse("Preview _tpl clip should not be extracted: " + c.url, c.url.contains("_tpl.mp4"));
            if (c.isHls && c.url.contains("index.m3u8?ttl=123")) hasHls = true;
            if ("720p".equals(c.label) && c.url.contains("720p.h264.mp4")) has720 = true;
            if ("480p".equals(c.label) && c.url.contains("480p.h264.mp4")) has480 = true;
        }
        assertTrue(hasHls);
        assertTrue(has720);
        assertTrue(has480);
    }

    @Test
    public void detectsPreviewContextWithoutFalsePositivesOnPosterSibling() {
        String previewJson = "\"trailer\":{\"id\":123,\"h264\":{\"url\":\"https://cdn.example.com/clip.mp4\"}}";
        assertTrue(SmartVideoExtractHelper.isPreviewContextBeforeKey(previewJson, previewJson.indexOf("\"url\"")));

        String realJson = "{\"poster\":\"https://cdn.example.com/thumb.jpg\",\"url\":\"https://cdn.example.com/full.mp4\"}";
        assertFalse(SmartVideoExtractHelper.isPreviewContextBeforeKey(realJson, realJson.indexOf("\"url\"")));

        List<SmartVideoExtractHelper.Candidate> realList = SmartVideoExtractHelper.extractStructuredPlayerMedia(
            realJson, "https://site.com/v/1"
        );
        assertEquals(1, realList.size());
        assertEquals("https://cdn.example.com/full.mp4", realList.get(0).url);

        assertEquals("https://cdn.example.com/a/b.mp4",
            SmartVideoExtractHelper.resolveUrlAgainst("//cdn.example.com/a/b.mp4?utm_source=x", "https://site.com/v/1"));
    }
}
