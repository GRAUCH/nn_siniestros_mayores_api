package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;

@Slf4j

/** File Utils */
public class FileUtils {

    private FileUtils() {
        // To fix sonar error
    }

    /**
     * Creates the directory if not exists.
     *
     * @param dir the dir
     */
    private static void createDirectoryIfNotExists(String dir) {
        File temDirectory = new File(dir);
        if (!temDirectory.exists()) {
            try {
                Files.createDirectory(Paths.get(dir));
            } catch (IOException e) {
                log.error("Failed to create directory! : ", e);
            }
        }
    }

    /**
     * Gets the file name.
     *
     * @param stCode    the ST code
     * @param operation the operation
     * @return the file name
     */
    public static String getFileName(String pathfile, String stCode, String operation) {

        String dir = pathfile.concat(LocalDate.now().toString().replace("-", ""));

        // If base path doesn't exists, it is created
        createDirectoryIfNotExists(dir);

        Long numFiles = Long.valueOf(0);

        try (Stream<Path> files = Files.list(Paths.get(dir))) {
            numFiles = files.map(Path::toFile).filter(File::isFile).count();

        } catch (Exception e) {
            log.error("Failed to read directory! : ", e);
        }

        return numFiles > 0
                ? dir.concat("/").concat(stCode).concat("_").concat(operation).concat(String.valueOf((numFiles + 1)))
                : dir.concat("/").concat(stCode).concat("_").concat(operation).concat("1");

    }

    /**
     * Save string in file.
     *
     * @param string the string
     * @param path   the path
     */
    public static void saveStringInFile(String string, String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(string);
        } catch (IOException e) {
            log.error("Failed to create file! : {}", e);
        }
    }

    /**
     * Read file.
     * 
     * This method returns the contents of the file in string format.
     *
     * @param fileName   the file name
     * @param bufferSize the buffer size
     * @return the string
     */
    public static String readFile(String fileName, Integer bufferSize) throws IOException {
        String strFileContents = "";

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(new File(fileName)))) {

            if (bufferSize == null) {
                bufferSize = 8192;
            }

            // read buffer with its size
            byte[] buffer = new byte[bufferSize];

            // number of bytes read
            int bytesRead = 0;

            // reads 8192 bytes at a time and buffers them until they are needed,
            // if end of the file, returns -1
            while ((bytesRead = bis.read(buffer)) != -1) {
                strFileContents += new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            }
        }
        // } catch (IOException e) {
        // log.error("Error when reading file with name {} : {}", e);
        // }

        return strFileContents;
    }

}
