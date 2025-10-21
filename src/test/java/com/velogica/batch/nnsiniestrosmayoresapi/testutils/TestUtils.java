package com.velogica.batch.nnsiniestrosmayoresapi.testutils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Test Utils.
 * 
 * This method returns the contents of the file in string format.
 */
public class TestUtils {
    /**
	 * Read file.
	 * 
	 * This method returns the contents of the file in string format.
	 *
	 * @param fileName the file name
	 * @param bufferSize the buffer size
	 * @return the string
	 */
	public static String readFile(String fileName, Integer bufferSize) {
		String strFileContents =  "";

		try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(new File(fileName)))) {
			
			if (bufferSize == null) {
				bufferSize = 8192;
			}
			
			//read buffer with its size
			byte[] buffer = new byte[bufferSize];
			
			//number of bytes read
			int bytesRead = 0;
			
		
			// reads 8192 bytes at a time and buffers them until they are needed,
			// if end of the file, returns -1
			while ((bytesRead = bis.read(buffer)) != -1) {
				strFileContents += new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
			}
		} catch (IOException e) {
			System.err.println("Error when reading file with name:".concat(e.toString()));
		}

		return strFileContents;
	}

}
