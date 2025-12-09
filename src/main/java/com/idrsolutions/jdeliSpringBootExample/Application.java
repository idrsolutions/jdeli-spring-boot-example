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

import com.idrsolutions.jdeliSpringBootExample.storage.FileStorageService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.idrsolutions.jdeliSpringBootExample.storage.StorageProperties;

/**
 * Application
 * <p>
 * Sets up the spring application along with storage
 */
@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	/**
	 * Initialize the storage service
	 * <p>
	 * @param storageService FileStorageService
	 * @return CommandLineRunner
	 */
	@Bean
	CommandLineRunner init(FileStorageService storageService) {
		return args -> {
			storageService.deleteAll();
			storageService.init();
		};
	}
}
