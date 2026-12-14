package org.sg01.example.fc.fcs.helper;

import org.sg01.example.fc.fcs.service.FileConverterTxtToPdfService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class PdfConstant {

    private static final float FONT_SIZE = 12f;
    private static final float MARGIN = 50f;
    private static final float LEADING = 1.4f * FONT_SIZE;
    private final byte[] FONT_BYTES = loadFontBytes();

    private byte[] loadFontBytes() {
        try (InputStream in = FileConverterTxtToPdfService.class.getResourceAsStream("/font/DejaVuSans.ttf")) {
            if (in == null) {
                throw new IllegalStateException("Font not found");
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public byte[] getDefaultFont() {
        return FONT_BYTES;
    }

    public float getDefaultFontSize() {
        return FONT_SIZE;
    }

    public float getDefaultMargin() {
        return MARGIN;
    }

    public float getDefaultLeading() {
        return LEADING;
    }

}
