package com.smartbrowser.app;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class SmartStreamParserHelperTest {

    @Test
    public void blocksAllYouTubeDomainsWithoutFalsePositives() {
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://m.youtube.com/shorts/abc12345678"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://music.youtube.com/watch?v=abc12345678"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://youtu.be/dQw4w9WgXcQ?si=xyz"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://rr1---sn-abc.googlevideo.com/videoplayback?expire=1"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://i.ytimg.com/vi/abc/hqdefault.jpg"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://www.youtubekids.com/watch?v=abc"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://YOUTUBE.COM/watch?v=abc"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("youtu.be/abc123"));
        assertTrue(SmartStreamParserHelper.isBlockedYouTubeUrl("https://youtubei.googleapis.com/youtubei/v1/player"));

        // Must NOT falsely block unrelated platforms
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://notyoutube.com/watch?v=1"));
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://vimeo.com/123456789"));
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://example.com/article?ref=youtube.com"));
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://www.dailymotion.com/video/x8abcde"));
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://x.com/user/status/1234567890"));
        assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl("https://cdn.example.com/video.mp4"));
    }

    @Test
    public void parsesHlsMasterWithSeparateAudioGroupAndSortsHighestFirst() {
        String master = "#EXTM3U\n"
            + "#EXT-X-VERSION:4\n"
            + "#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"aac\",NAME=\"English\",LANGUAGE=\"en\",DEFAULT=YES,AUTOSELECT=YES,URI=\"audio/en.m3u8\"\n"
            + "#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"aac\",NAME=\"Hindi\",LANGUAGE=\"hi\",DEFAULT=NO,AUTOSELECT=NO,URI=\"audio/hi.m3u8\"\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=640x360,AUDIO=\"aac\"\n"
            + "video/360p.m3u8\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=2800000,RESOLUTION=1280x720,AUDIO=\"aac\"\n"
            + "video/720p.m3u8\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=5000000,RESOLUTION=1920x1080,AUDIO=\"aac\"\n"
            + "video/1080p.m3u8\n";

        SmartStreamParserHelper.HlsMasterPlaylist pl = SmartStreamParserHelper.parseHlsMaster(
            master, "https://cdn.example.com/stream/master.m3u8");

        assertTrue(pl.isMaster);
        assertFalse(pl.hasUnsupportedDrm);
        assertEquals(3, pl.variants.size());
        assertEquals(1080, pl.variants.get(0).height);
        assertEquals("https://cdn.example.com/stream/video/1080p.m3u8", pl.variants.get(0).url);
        assertEquals("https://cdn.example.com/stream/audio/en.m3u8", pl.variants.get(0).audioUrl);
        assertEquals(360, pl.variants.get(2).height);
    }

    @Test
    public void parsesHlsAes128ByteRangeInitMapAndRejectsSampleAesDrm() {
        String media = "#EXTM3U\n"
            + "#EXT-X-VERSION:7\n"
            + "#EXT-X-MEDIA-SEQUENCE:10\n"
            + "#EXT-X-MAP:URI=\"init.mp4\",BYTERANGE=\"720@0\"\n"
            + "#EXT-X-KEY:METHOD=AES-128,URI=\"keys/key1.bin\",IV=0x000000000000000000000000000000AA\n"
            + "#EXTINF:4.0,\n"
            + "#EXT-X-BYTERANGE:1000@720\n"
            + "media.mp4\n"
            + "#EXTINF:4.0,\n"
            + "#EXT-X-BYTERANGE:1500\n"
            + "media.mp4\n"
            + "#EXT-X-KEY:METHOD=NONE\n"
            + "#EXTINF:4.0,\n"
            + "clear.ts\n"
            + "#EXT-X-ENDLIST\n";

        SmartStreamParserHelper.HlsMediaPlaylist pl = SmartStreamParserHelper.parseHlsMediaPlaylist(
            media, "https://cdn.example.com/v/index.m3u8");

        assertFalse(pl.hasUnsupportedDrm);
        assertFalse(pl.isLive);
        assertTrue(pl.isFmp4);
        assertEquals(1, pl.initMaps.size());
        assertEquals("https://cdn.example.com/v/init.mp4", pl.initMaps.get(0).url);
        assertEquals(720L, pl.initMaps.get(0).byteRangeLength);
        assertEquals(3, pl.segments.size());

        // Segment 0: AES-128 with explicit IV and byte range 720..1719
        assertTrue(pl.segments.get(0).key.isAes128());
        assertEquals("https://cdn.example.com/v/keys/key1.bin", pl.segments.get(0).key.uri);
        assertEquals(720L, pl.segments.get(0).byteRangeStart);
        assertEquals(1000L, pl.segments.get(0).byteRangeLength);
        assertEquals(10L, pl.segments.get(0).sequenceNumber);

        // Segment 1: running byte range offset 1720, length 1500
        assertEquals(1720L, pl.segments.get(1).byteRangeStart);
        assertEquals(1500L, pl.segments.get(1).byteRangeLength);

        // Segment 2: METHOD=NONE -> unencrypted
        assertEquals(null, pl.segments.get(2).key);

        // SAMPLE-AES / FairPlay must be rejected
        String drm = "#EXTM3U\n"
            + "#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"skd://license.example.com\",KEYFORMAT=\"com.apple.streamingkeydelivery\"\n"
            + "#EXTINF:4.0,\nseg0.ts\n#EXT-X-ENDLIST\n";
        SmartStreamParserHelper.HlsMediaPlaylist drmPl = SmartStreamParserHelper.parseHlsMediaPlaylist(
            drm, "https://drm.example.com/index.m3u8");
        assertTrue(drmPl.hasUnsupportedDrm);
    }

    @Test
    public void decryptsAes128CbcExplicitAndSequenceIv() throws Exception {
        byte[] key = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        byte[] plain = "Hello Smart Browser HLS AES-128 segment payload!".getBytes(StandardCharsets.UTF_8);

        byte[] seqIv = SmartStreamParserHelper.computeSequenceIv(42L);
        assertEquals(16, seqIv.length);
        assertEquals(42, seqIv[15] & 0xFF);

        Cipher enc = Cipher.getInstance("AES/CBC/PKCS5Padding");
        enc.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(seqIv));
        byte[] cipher = enc.doFinal(plain);

        byte[] decrypted = SmartStreamParserHelper.decryptAes128Cbc(cipher, key, seqIv);
        assertArrayEquals(plain, decrypted);

        byte[] hexIv = SmartStreamParserHelper.parseHexIv("0x0000000000000000000000000000002a");
        assertNotNull(hexIv);
        assertArrayEquals(seqIv, hexIv);
    }

    @Test
    public void parsesDashSegmentTemplateSegmentTimelineSegmentListAndRejectsDrm() {
        // 1. SegmentTemplate with duration
        String mpdTmpl = "<MPD mediaPresentationDuration=\"PT10S\">"
            + "<Period><AdaptationSet mimeType=\"video/mp4\">"
            + "<SegmentTemplate timescale=\"1000\" duration=\"4000\" startNumber=\"1\" "
            + "initialization=\"init-$RepresentationID$.mp4\" media=\"chunk-$RepresentationID$-$Number%04d$.m4s\"/>"
            + "<Representation id=\"v720\" width=\"1280\" height=\"720\" bandwidth=\"2000000\"/>"
            + "</AdaptationSet>"
            + "<AdaptationSet mimeType=\"audio/mp4\">"
            + "<SegmentTemplate timescale=\"1000\" duration=\"4000\" startNumber=\"1\" "
            + "initialization=\"init-$RepresentationID$.mp4\" media=\"chunk-$RepresentationID$-$Number%04d$.m4s\"/>"
            + "<Representation id=\"a_opus\" codecs=\"opus\" bandwidth=\"128000\"/>"
            + "<Representation id=\"a_aac\" codecs=\"mp4a.40.2\" bandwidth=\"96000\"/>"
            + "</AdaptationSet></Period></MPD>";

        SmartStreamParserHelper.DashManifest m1 = SmartStreamParserHelper.parseDashMpd(
            mpdTmpl, "https://cdn.example.com/dash/stream.mpd");
        assertFalse(m1.hasDrm);
        assertEquals(1, m1.videos.size());
        assertEquals(2, m1.audios.size());
        assertEquals("a_aac", m1.audios.get(0).id); // mp4a preferred over opus
        assertEquals("https://cdn.example.com/dash/init-v720.mp4", m1.videos.get(0).initUrl);
        assertEquals(3, m1.videos.get(0).segmentUrls.size());
        assertEquals("https://cdn.example.com/dash/chunk-v720-0001.m4s", m1.videos.get(0).segmentUrls.get(0));
        assertEquals("https://cdn.example.com/dash/chunk-v720-0003.m4s", m1.videos.get(0).segmentUrls.get(2));

        // 2. SegmentTimeline with repeat
        String mpdTl = "<MPD><Period><AdaptationSet mimeType=\"video/mp4\">"
            + "<Representation id=\"v1080\" width=\"1920\" height=\"1080\" bandwidth=\"4000000\">"
            + "<SegmentTemplate timescale=\"1000\" initialization=\"init.m4s\" media=\"seg-$Time$.m4s\">"
            + "<SegmentTimeline><S t=\"0\" d=\"2000\" r=\"2\"/><S d=\"1500\"/></SegmentTimeline>"
            + "</SegmentTemplate></Representation></AdaptationSet></Period></MPD>";
        SmartStreamParserHelper.DashManifest m2 = SmartStreamParserHelper.parseDashMpd(
            mpdTl, "https://cdn.example.com/tl/manifest.mpd");
        assertEquals(4, m2.videos.get(0).segmentUrls.size());
        assertEquals("https://cdn.example.com/tl/seg-6000.m4s", m2.videos.get(0).segmentUrls.get(3));

        // 3. SegmentList
        String mpdList = "<MPD><Period><AdaptationSet mimeType=\"video/mp4\">"
            + "<Representation id=\"v480\" height=\"480\" bandwidth=\"900000\">"
            + "<SegmentList><Initialization sourceURL=\"i.mp4\"/>"
            + "<SegmentURL media=\"s1.m4s\"/><SegmentURL media=\"s2.m4s\"/></SegmentList>"
            + "</Representation></AdaptationSet></Period></MPD>";
        SmartStreamParserHelper.DashManifest m3 = SmartStreamParserHelper.parseDashMpd(
            mpdList, "https://cdn.example.com/sl/manifest.mpd");
        assertEquals("https://cdn.example.com/sl/i.mp4", m3.videos.get(0).initUrl);
        assertEquals(2, m3.videos.get(0).segmentUrls.size());

        // 4. Direct BaseURL equal to parent or standalone
        String mpdBase = "<MPD><Period><AdaptationSet mimeType=\"video/mp4\">"
            + "<Representation id=\"v1\" height=\"720\" bandwidth=\"1000000\">"
            + "<BaseURL>https://cdn.example.com/full_720.mp4</BaseURL>"
            + "</Representation></AdaptationSet></Period></MPD>";
        SmartStreamParserHelper.DashManifest m4 = SmartStreamParserHelper.parseDashMpd(
            mpdBase, "https://cdn.example.com/full_720.mp4");
        assertEquals(1, m4.videos.size());
        assertFalse(m4.videos.get(0).isSegmented);
        assertEquals("https://cdn.example.com/full_720.mp4", m4.videos.get(0).directBaseUrl);

        // 5. Widevine DRM ContentProtection must be skipped & flagged
        String mpdDrm = "<MPD><Period><AdaptationSet mimeType=\"video/mp4\">"
            + "<ContentProtection schemeIdUri=\"urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed\"/>"
            + "<Representation id=\"v1\" height=\"1080\" bandwidth=\"4000000\">"
            + "<BaseURL>https://drm.example.com/encrypted.mp4</BaseURL>"
            + "</Representation></AdaptationSet></Period></MPD>";
        SmartStreamParserHelper.DashManifest m5 = SmartStreamParserHelper.parseDashMpd(
            mpdDrm, "https://drm.example.com/drm.mpd");
        assertTrue(m5.hasDrm);
        assertTrue(m5.videos.isEmpty());
    }

    @Test
    public void extractHelperDetectsExpandedPatternsAndMpdUrls() {
        String html = "<source type=\"application/vnd.apple.mpegurl\" src=\"https://cdn.example.com/live/master\">"
            + "<script>var cfg={\"hls_playlist\":\"https:\\/\\/cdn.example.com\\/alt\\/playlist.m3u8\","
            + "\"video_alt_url2\":\"https:\\/\\/cdn.example.com\\/kvs\\/720p.mp4\","
            + "\"mpd_url\":\"https:\\/\\/cdn.example.com\\/dash\\/stream.mpd\"};</script>"
            + "<a href=\"https://youtu.be/blocked.mp4\">ignore</a>";

        List<SmartVideoExtractHelper.Candidate> cands =
            SmartVideoExtractHelper.extractStructuredPlayerMedia(html, "https://site.example.com/watch/1");
        boolean foundMimeHls = false, foundKvs = false, foundAltHls = false;
        for (SmartVideoExtractHelper.Candidate c : cands) {
            assertFalse(SmartStreamParserHelper.isBlockedYouTubeUrl(c.url));
            if (c.isHls && c.url.equals("https://cdn.example.com/live/master")) foundMimeHls = true;
            if (c.isHls && c.url.equals("https://cdn.example.com/alt/playlist.m3u8")) foundAltHls = true;
            if (c.url.equals("https://cdn.example.com/kvs/720p.mp4")) foundKvs = true;
        }
        assertTrue(foundMimeHls);
        assertTrue(foundAltHls);
        assertTrue(foundKvs);

        List<String> mpds = SmartVideoExtractHelper.extractMpdManifestUrls(html, "https://site.example.com/watch/1");
        assertEquals(1, mpds.size());
        assertEquals("https://cdn.example.com/dash/stream.mpd", mpds.get(0));
    }

    @Test
    public void validatesMediaContentTypesAndShortQualityLabels() {
        // Error/document responses must always be rejected
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("text/html; charset=utf-8", false));
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("text/html", true));
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("application/xml", false));
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("application/json", false));
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("image/jpeg", false));

        // Audio MIME types must be VALID for AUDIO rows and rejected for VIDEO rows
        assertTrue(SmartVideoExtractHelper.isBadMediaContentType("audio/mpeg", false));
        assertFalse(SmartVideoExtractHelper.isBadMediaContentType("audio/mpeg", true));
        assertFalse(SmartVideoExtractHelper.isBadMediaContentType("audio/mp4; codecs=mp4a.40.2", true));

        // Video MIME types and octet-stream are valid
        assertFalse(SmartVideoExtractHelper.isBadMediaContentType("video/mp4", false));
        assertFalse(SmartVideoExtractHelper.isBadMediaContentType("application/octet-stream", false));
        assertFalse(SmartVideoExtractHelper.isBadMediaContentType("", false));

        // CTA button short quality labels must preserve balanced parentheses
        assertEquals("720p (No WM)", SmartVideoExtractHelper.formatShortQualityLabel("720p (No WM)", false, "MP4"));
        assertEquals("4K (2160p)", SmartVideoExtractHelper.formatShortQualityLabel("4K (2160p)", false, "MP4"));
        assertEquals("2K (1440p)", SmartVideoExtractHelper.formatShortQualityLabel("2K (1440p)", false, "MP4"));
        assertEquals("1080p", SmartVideoExtractHelper.formatShortQualityLabel("Full HD (1080p)", false, "MP4"));
        assertEquals("720p", SmartVideoExtractHelper.formatShortQualityLabel("HD (720p)", false, "MP4"));
        assertEquals("480p", SmartVideoExtractHelper.formatShortQualityLabel("SD (480p)", false, "MP4"));
        assertEquals("MP3", SmartVideoExtractHelper.formatShortQualityLabel("Original MP3", true, "MP3"));
    }
}
