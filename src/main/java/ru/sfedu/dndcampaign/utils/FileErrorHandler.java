package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.exception.MyException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class FileErrorHandler {
    private static final Logger log = LogManager.getLogger(FileErrorHandler.class);

    /**
     * Пример из методички: try-catch-finally с оборачиванием FileNotFoundException в MyException.
     */
    public void uploadFile(String fileName) throws MyException {
        log.debug("uploadFile[0]: fileName='{}'", fileName);
        if (fileName == null || fileName.isBlank()) {
            log.error("uploadFile[1]: fileName is null or blank");
            throw new MyException("File name must not be null or blank");
        }
        FileInputStream stream = null;
        try {
            log.debug("uploadFile[2]: opening file '{}'", fileName);
            stream = new FileInputStream(fileName);
            log.info("uploadFile[3]: file '{}' opened successfully", fileName);
        } catch (FileNotFoundException ex) {
            log.error("uploadFile[4]: file '{}' not found: {}", fileName, ex.getMessage(), ex);
            throw new MyException("File not found: " + fileName, ex);
        } finally {
            log.debug("uploadFile[5]: finally block, closing stream if opened");
            if (stream != null) {
                try {
                    stream.close();
                    log.debug("uploadFile[6]: stream closed");
                } catch (IOException closeEx) {
                    log.error("uploadFile[7]: failed to close stream: {}", closeEx.getMessage(), closeEx);
                }
            }
        }
    }

    public String readFirstLine(String fileName) throws MyException {
        log.debug("readFirstLine[0]: fileName='{}'", fileName);
        if (fileName == null || fileName.isBlank()) {
            log.error("readFirstLine[1]: fileName is null or blank");
            throw new MyException("File name must not be null or blank");
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            log.info("readFirstLine[2]: read line='{}'", line);
            return line;
        } catch (IOException ex) {
            log.error("readFirstLine[3]: failed to read '{}': {}", fileName, ex.getMessage(), ex);
            throw new MyException("Failed to read file: " + fileName, ex);
        }
    }

    public long getFileInfo(String fileName) throws MyException {
        log.debug("getFileInfo[0]: fileName='{}'", fileName);
        if (fileName == null || fileName.isBlank()) {
            log.error("getFileInfo[1]: fileName is null or blank");
            throw new MyException("File name must not be null or blank");
        }
        File file = new File(fileName);
        if (!file.exists()) {
            log.error("getFileInfo[2]: file '{}' does not exist", fileName);
            throw new MyException("File does not exist: " + fileName);
        }
        if (!file.isFile()) {
            log.error("getFileInfo[3]: '{}' is not a regular file", fileName);
            throw new MyException("Path is not a file: " + fileName);
        }
        long length = file.length();
        log.info("getFileInfo[4]: file '{}' size={} bytes", fileName, length);
        return length;
    }

    public int countLines(String fileName) throws MyException {
        log.debug("countLines[0]: fileName='{}'", fileName);
        if (fileName == null || fileName.isBlank()) {
            log.error("countLines[1]: fileName is null or blank");
            throw new MyException("File name must not be null or blank");
        }
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            while (reader.readLine() != null) {
                count++;
            }
            log.info("countLines[2]: file '{}' has {} lines", fileName, count);
            return count;
        } catch (IOException ex) {
            log.error("countLines[3]: failed to count lines in '{}': {}", fileName, ex.getMessage(), ex);
            throw new MyException("Failed to count lines in file: " + fileName, ex);
        }
    }
}