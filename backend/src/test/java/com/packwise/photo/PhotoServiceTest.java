package com.packwise.photo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.packwise.dto.ReferenceDtos.PhotoDto;
import org.junit.jupiter.api.Test;

/** Choix de la photo parmi les résultats Wikimedia Commons (format, orientation, licence). */
class PhotoServiceTest {

    @Test
    void choisitLaPremierePhotoHorizontaleSousLicenceLibre() throws Exception {
        String json = """
                {"query":{"pages":{
                  "1":{"index":1,"imageinfo":[{"mime":"image/png","width":3000,"height":2000,"thumburl":"png",
                       "extmetadata":{"LicenseShortName":{"value":"CC BY-SA 4.0"}}}]},
                  "2":{"index":2,"imageinfo":[{"mime":"image/jpeg","width":2000,"height":3000,"thumburl":"portrait",
                       "extmetadata":{"LicenseShortName":{"value":"CC BY-SA 4.0"}}}]},
                  "3":{"index":4,"imageinfo":[{"mime":"image/jpeg","width":4000,"height":2600,"thumburl":"ok-mais-moins-pertinent",
                       "extmetadata":{"LicenseShortName":{"value":"CC0"}}}]},
                  "4":{"index":3,"imageinfo":[{"mime":"image/jpeg","width":4000,"height":2600,"thumburl":"https://upload.wikimedia.org/x.jpg",
                       "descriptionurl":"https://commons.wikimedia.org/wiki/File:X.jpg",
                       "extmetadata":{"LicenseShortName":{"value":"CC BY-SA 4.0"},"Artist":{"value":"<a href='u'>Jane Doe</a>"}}}]},
                  "5":{"index":0,"imageinfo":[{"mime":"image/jpeg","width":4000,"height":2600,"thumburl":"non-libre",
                       "extmetadata":{"LicenseShortName":{"value":"Copyrighted"}}}]}
                }}}""";
        PhotoDto p = PhotoService.firstAcceptable(new ObjectMapper().readTree(json)).orElseThrow();
        assertThat(p.url()).isEqualTo("https://upload.wikimedia.org/x.jpg");
        assertThat(p.author()).isEqualTo("Jane Doe");
        assertThat(p.license()).isEqualTo("CC BY-SA 4.0");
        assertThat(p.sourcePage()).contains("commons.wikimedia.org");
    }

    @Test
    void reconnaitLesLicencesLibres() {
        assertThat(PhotoService.isFreeLicense("CC BY 2.0")).isTrue();
        assertThat(PhotoService.isFreeLicense("Public domain")).isTrue();
        assertThat(PhotoService.isFreeLicense("CC0")).isTrue();
        assertThat(PhotoService.isFreeLicense("Fair use")).isFalse();
    }
}
