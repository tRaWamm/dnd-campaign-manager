package ru.sfedu.dndcampaign.utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.dndcampaign.exception.MyException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class FileErrorHandlerTest {

    private static final String TEST_FILE = "target/test-data/error-handler-test.txt";
    private FileErrorHandler handler;

    @Before
    public void setUp() throws IOException {
        handler = new FileErrorHandler();
        Files.createDirectories(Paths.get("target/test-data"));
        try (FileWriter writer = new FileWriter(TEST_FILE)) {
            writer.write("line one\n");
            writer.write("line two\n");
            writer.write("line three\n");
        }
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(Paths.get(TEST_FILE));
    }

    // ---------- uploadFile ----------

    @Test
    public void testUploadFilePositive() throws MyException {
        handler.uploadFile(TEST_FILE);
        Assert.assertTrue(new File(TEST_FILE).exists());
    }

    @Test(expected = MyException.class)
    public void testUploadFileInvalidPathNegative() throws MyException {
        handler.uploadFile("non_existent_path_12345.txt");
    }

    @Test(expected = MyException.class)
    public void testUploadFileNullNameNegative() throws MyException {
        handler.uploadFile(null);
    }

    // ---------- readFirstLine ----------

    @Test
    public void testReadFirstLinePositive() throws MyException {
        String line = handler.readFirstLine(TEST_FILE);
        Assert.assertEquals("line one", line);
    }

    @Test(expected = MyException.class)
    public void testReadFirstLineInvalidPathNegative() throws MyException {
        handler.readFirstLine("non_existent_path_12345.txt");
    }

    @Test(expected = MyException.class)
    public void testReadFirstLineBlankNameNegative() throws MyException {
        handler.readFirstLine("   ");
    }

    // ---------- getFileInfo ----------

    @Test
    public void testGetFileInfoPositive() throws MyException {
        long size = handler.getFileInfo(TEST_FILE);
        Assert.assertTrue(size > 0);
    }

    @Test(expected = MyException.class)
    public void testGetFileInfoNonExistentNegative() throws MyException {
        handler.getFileInfo("non_existent_path_12345.txt");
    }

    @Test(expected = MyException.class)
    public void testGetFileInfoDirectoryNegative() throws MyException {
        handler.getFileInfo("target/test-data"); // это директория, не файл
    }

    // ---------- countLines ----------

    @Test
    public void testCountLinesPositive() throws MyException {
        int lines = handler.countLines(TEST_FILE);
        Assert.assertEquals(3, lines);
    }

    @Test(expected = MyException.class)
    public void testCountLinesInvalidPathNegative() throws MyException {
        handler.countLines("non_existent_path_12345.txt");
    }

    @Test(expected = MyException.class)
    public void testCountLinesNullNameNegative() throws MyException {
        handler.countLines(null);
    }
}