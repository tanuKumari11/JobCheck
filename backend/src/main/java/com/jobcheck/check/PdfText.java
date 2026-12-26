package com.jobcheck.check;

import com.jobcheck.common.ApiException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Gets the text out of a PDF offer letter. The file is read in memory and never saved. */
@Component
public class PdfText {

    private static final int MAX_PAGES = 10;

    public String read(byte[] file) {
        // Look at the content, because a file name can say anything
        if (file.length < 5 || file[0] != '%' || file[1] != 'P' || file[2] != 'D' || file[3] != 'F') {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This file is not a PDF.");
        }
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setEndPage(MAX_PAGES);
            return stripper.getText(document).trim();
        } catch (IOException e) { // broken, or locked with a password
            throw new ApiException(HttpStatus.BAD_REQUEST, "This PDF could not be opened. It may be damaged or locked.");
        }
    }
}
