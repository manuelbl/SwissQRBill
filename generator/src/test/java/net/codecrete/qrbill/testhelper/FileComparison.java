//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.testhelper;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Compares a generated file with a reference file.
 */
public class FileComparison {

    /**
     * Asserts that the specified file content matches the content of a reference
     * file.
     * <p>
     * If the actual content differs from the expected file content, an assertion
     * exception is thrown and the actual content is saved to a file starting with
     * the name "actual_".
     * </p>
     * <p>
     * If the actual content matches the expected file content, the file system is
     * checked for a file starting with the name "actual_". If it exists, it is
     * deleted.
     * </p>
     *
     * @param actualContent    content of actual file
     * @param expectedFileName file name of expected file (reference file)
     */
    public static void assertFileContentsEqual(byte[] actualContent, String expectedFileName) {

        try {
            String fileExtension = expectedFileName.substring(expectedFileName.lastIndexOf('.'));
            byte[] expectedContent = loadReferenceFile(expectedFileName, fileExtension.equals(".svg"));

            if (fileExtension.equals(".pdf")) {
                clearPdfID(expectedContent);
                clearPdfID(actualContent);
            }
            assertArrayEquals(expectedContent, actualContent);

        } catch (AssertionError e) {
            saveActualFile(actualContent, expectedFileName);
            throw e;
        } catch (IOException e) {
            saveActualFile(actualContent, expectedFileName);
            throw new RuntimeException(e);
        }

        deleteActualFile(expectedFileName);
    }

    public static void assertGrayscaleImageContentsEqual(byte[] actualContent, String expectedFileName, int maxDiff) {

        try {
            byte[] expectedContent = loadReferenceFile(expectedFileName, false);
            ImageComparison.assertGrayscaleImageContentEquals(expectedContent, actualContent, maxDiff);

        } catch (AssertionError e) {
            saveActualFile(actualContent, expectedFileName);
            throw e;
        } catch (IOException e) {
            saveActualFile(actualContent, expectedFileName);
            throw new RuntimeException(e);
        }

        deleteActualFile(expectedFileName);
    }

    private static byte[] loadReferenceFile(String filename, boolean doRemoveCR) throws IOException {
        try (InputStream is = FileComparison.class.getResourceAsStream("/" + filename)) {
            if (is == null)
                throw new FileNotFoundException(filename);
            byte[] data = is.readAllBytes();
            return doRemoveCR ? removeCR(data) : data;
        }
    }

    private static byte[] removeCR(byte[] data) {
        int tgt = 0;
        for (byte b : data) {
            if (b != '\r') {
                data[tgt] = b;
                tgt++;
            }
        }
        return Arrays.copyOf(data, tgt);
    }

    private static void saveActualFile(byte[] data, String expectedFileName) {
        Path file = Paths.get("actual_" + expectedFileName);
        try (OutputStream os = Files.newOutputStream(file, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            os.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void deleteActualFile(String expectedFileName) {
        Path file = Paths.get("actual_" + expectedFileName);
        try {
            if (Files.exists(file))
                Files.delete(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void clearPdfID(byte[] pdfData) {
        int offset = pdfData.length - 74;
        while (offset > 0) {
            // search backwards for "/ID [<"
            if (pdfData[offset] == '/' && pdfData[offset + 1] == 'I' && pdfData[offset + 2] == 'D'
                    && pdfData[offset + 3] == ' ' && pdfData[offset + 4] == '[' && pdfData[offset + 5] == '<')
                break;
            offset -= 1;
        }

        if (offset == 0)
            throw new AssertionError("PDF ID not found");

        // overwrite ID with '0' until ">" is found
        offset += 6;
        while (pdfData[offset] != '>') {
            pdfData[offset] = '0';
            offset++;
        }

        // skip "> <" and overwrite again
        if (pdfData[offset] == '>' || pdfData[offset + 1] == ' ' || pdfData[offset + 2] == '<') {
            offset += 3;
            while (pdfData[offset] != '>') {
                pdfData[offset] = '0';
                offset++;
            }
        }
    }
}
