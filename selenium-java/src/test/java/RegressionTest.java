/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;

public class RegressionTest {

  private WebDriver driver;

  @BeforeEach
  public void setUp() {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless");
    options.addArguments("--no-sandbox");

    // By default, the test uses the latest stable Chrome version.
    // Replace the "stable" with the specific browser version if needed,
    // e.g. 'canary', '115' or '144.0.7534.0' for example.
    options.setBrowserVersion("stable");

    ChromeDriverService service =
        new ChromeDriverService.Builder()
            .withLogFile(new java.io.File("chromedriver.log"))
            .withVerbose(true)
            .build();

    driver = new ChromeDriver(service, options);
  }

  @AfterEach
  public void tearDown() {
    if (driver != null) {
      driver.quit();
    }
  }

  @Test
  public void verifySetup_shouldBeAbleToNavigateToGoogleCom() {
    // Navigate to a URL
    driver.get("https://www.google.com");
    // Assert that the navigation was successful
    assertEquals("Google", driver.getTitle());
  }

\  @Test\n  public void crbug_364904758() {\n    // This test reproduces crbug.com/364904758.\n    // The bug is that ChromeDriver fails to start when the user data directory is a symbolic link.\n    // The test creates a temporary directory and a symbolic link to it.\n    // Then, it sets the user data directory to the symbolic link.\n    // The test is expected to fail with an exception.\n    java.io.File tmpDir = new java.io.File(System.getProperty("java.io.tmpdir"));\n    java.io.File userDataDir = new java.io.File(tmpDir, "user-data-dir");\n    userDataDir.mkdir();\n    java.io.File userDataDirLink = new java.io.File(tmpDir, "user-data-dir-link");\n    try {\n      java.nio.file.Files.createSymbolicLink(userDataDirLink.toPath(), userDataDir.toPath());\n    } catch (java.io.IOException e) {\n      throw new RuntimeException(e);\n    }\n    ChromeOptions options = new ChromeOptions();\n    options.addArguments("--headless");\n    options.addArguments("--no-sandbox");\n    options.addArguments("user-data-dir=" + userDataDirLink.getAbsolutePath());\n    options.setBrowserVersion("stable");\n    ChromeDriverService service =\n        new ChromeDriverService.Builder()\n            .withLogFile(new java.io.File("chromedriver.log"))\n            .withVerbose(true)\n            .build();\n    // This is expected to fail with an exception.\n    driver = new ChromeDriver(service, options);\n  }
}
