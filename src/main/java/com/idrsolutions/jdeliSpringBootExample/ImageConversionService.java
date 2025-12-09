/*
 * JDeli Spring boot example
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.idrsolutions.jdeliSpringBootExample;

import com.idrsolutions.image.JDeli;
import java.awt.image.BufferedImage;
import org.springframework.stereotype.Service;

/**
 * Image Conversion Service
 * <p>
 * A basic class that takes in an image byte array to convert to the given format
 * Here you can add more JDeli image processing and manipulation
 */
@Service
public class ImageConversionService {

    /**
     * Handles the conversion of the image
     * @param inputBytes byte array of image data
     * @param format image format to convert to
     * @return byte array of converted image
     */
    public byte[] convert (byte[] inputBytes, String format) throws Exception {

            // Convert the file with JDeli, make sure JDeli is on the classpath
            BufferedImage img = JDeli.read(inputBytes);


            // Here you can add processing operation to apply to the image like shown below
            // ImageProcessingOperations ops = new ImageProcessingOperations();
            // img = ops.blur().apply(img);


            return JDeli.write(img, format);
    }
}
