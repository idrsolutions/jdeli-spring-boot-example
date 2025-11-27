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
package com.idrsolutions.jdeliSpringBootExample.storage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

/**
 * File storage service
 * <p>
 * Handles storing and loading up files in storage
 */
@Service
public class FileStorageService {

    private final Path location;

    @Autowired
    public FileStorageService (StorageProperties properties) {

        if (properties.getLocation().trim().isEmpty()) {
            throw new RuntimeException("File upload location can not be Empty.");
        }

        this.location = Paths.get(properties.getLocation());
    }

    public void store (byte[] imageBytes, String name) {
        File destinationFile = new File(this.location.toAbsolutePath() + File.separator + name);
        try (FileOutputStream fos = new FileOutputStream(destinationFile)) {
            fos.write(imageBytes);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file." + e.getMessage(), e);
        }
    }


    public Stream<Path> loadAll () {
        try {
            return Files.walk(this.location, 1)
                    .filter(path -> !path.equals(this.location))
                    .map(this.location::relativize);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read stored files", e);
        }

    }

    public Path load (String filename) {
        return location.resolve(filename);
    }

    public Resource loadAsResource (String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file: " + filename);

            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file: " + filename, e);
        }
    }

    public void deleteAll () {
        FileSystemUtils.deleteRecursively(location.toFile());
    }

    public void init () {
        try {
            Files.createDirectories(location);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }
    }
}
