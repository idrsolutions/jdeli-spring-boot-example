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

import com.idrsolutions.image.utility.SupportedFormats;
import com.idrsolutions.jdeliSpringBootExample.storage.FileStorageService;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * File Conversion Controller
 * <p>
 * A controller for handling uploaded files that need converting and serves stored files
 */
@Controller
public class FileConvertController {

    private final FileStorageService storageService;
    private final ImageConversionService imageConversionService;

    /**
     * @param storageService storage system to store the image files
     * @param ics Image conversion service to convert the image
     */
    @Autowired
    public FileConvertController (FileStorageService storageService, ImageConversionService ics) {
        this.storageService = storageService;
        imageConversionService = ics;
    }

    /**
     * To return the thymeleaf page to be displayed
     * @param model model
     * @return the thymeleaf template to use
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("files", storageService.loadAll().map(
                        path -> MvcUriComponentsBuilder.fromMethodName(FileConvertController.class,
                                "serveFile", path.getFileName().toString()).build().toUri().toString())
                .collect(Collectors.toList()));

        // Renders a Thymeleaf template named "upload-images.html"
        return "upload-images";
    }

    /**
     * Serves the converted files
     * @param filename Name of the file
     * @return ResponseEntity
     */
    @GetMapping("/imageFiles/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile (@PathVariable String filename) {

        Resource file = storageService.loadAsResource(filename);

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + file.getFilename() + "\"").body(file);
    }

    /**
     * Handles the uploading of the converted file and hands the file to the image conversion service to convert
     * @param file the image file to be converted
     * @param format the format to convert to
     * @param store if the image file should be stored
     * @param redirectAttributes to redirect once the image is stored
     * @return ResponseEntity
     */
    @PostMapping(path = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> handleUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "format", defaultValue = "png") String format, @RequestParam(value = "store", required = false) String store, RedirectAttributes redirectAttributes) {

        // checks for empty file
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(("No file uploaded").getBytes());
        }

        // Normalize file name
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "input" : file.getOriginalFilename());

        // Check the format of the input file is supported
        if (!SupportedFormats.hasDecoderSupportForImageFormat(originalName.substring(originalName.indexOf('.') + 1))) {
            return ResponseEntity.badRequest().body(("The input file format is not supported : " + originalName.substring(originalName.indexOf('.') + 1)).getBytes());
        }

        byte[] imageBytes;
        try {
            imageBytes = imageConversionService.convert(file.getBytes(), format);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(("Could not convert file").getBytes());
        }
        // if the option to store the image is selected, store the converted file
        if (!store.isEmpty()) {
                storageService.store(imageBytes, originalName.substring(0, originalName.indexOf('.') + 1) + format);
                redirectAttributes.addFlashAttribute("message",
                "You successfully converted and uploaded " + originalName.substring(0, originalName.indexOf('.') + 1) + format);
//
                HttpHeaders headers = new HttpHeaders();
                headers.add("Location", "/");
                return new ResponseEntity<>(headers, HttpStatus.FOUND);
            }




        MediaType contentType = switch (format) {
            case "bmp" -> MediaType.parseMediaType("image/bmp");
            case "gif" -> MediaType.IMAGE_GIF;
            case "heic" -> MediaType.parseMediaType("image/heic");
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "jp2", "jpx"-> MediaType.parseMediaType("image/jpeg2000");
            case "png" -> MediaType.IMAGE_PNG;
            case "tif", "tiff" -> MediaType.parseMediaType("image/tiff");
            case "webp" -> MediaType.parseMediaType("image/webp");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalName + "\"")
                .body(imageBytes);
    }
}

