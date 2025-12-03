// Copyright 2025 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

using NUnit.Framework;
using OpenQA.Selenium;
using OpenQA.Selenium.Chrome;
using System;
using System.IO;

namespace RegressionTest;

public class Tests
{
    [Test]
    public void ShouldBeAbleToNavigateAfterDeletingNetworkConditions()
    {
        var options = new ChromeOptions();
        options.AddArgument("--headless");
        options.AddArgument("--no-sandbox");
        // By default, the test uses the latest stable Chrome version.
        // Replace the "stable" with the specific browser version if needed,
        // e.g. 'canary', '115' or '144.0.7534.0' for example.
        options.BrowserVersion = "stable";

        var service = ChromeDriverService.CreateDefaultService();
        service.LogPath = "d:\\chromedriver.log";
        service.EnableVerboseLogging = true;

        IWebDriver driver = new ChromeDriver(service, options);

        try
        {
            driver.Navigate().GoToUrl("https://www.google.com");
            Assert.That(driver.Title, Is.EqualTo("Google"));
        }
        finally
        {
            driver.Quit();
                }
            }
        
            [Test]
            public void ShouldNotSwitchToNTPLocalWindow()
            {
                // This test reproduces the issue described in crbug.com/364904758.
                // The bug report states that "NTP local" is not a valid top-level browsing context.
                // Therefore, attempting to switch to a window with this title should fail.
                var options = new ChromeOptions();
                options.AddArgument("--headless");
                options.AddArgument("--no-sandbox");
                options.BrowserVersion = "stable";
        
                var service = ChromeDriverService.CreateDefaultService();
                service.LogPath = "d:\\chromedriver.log";
                service.EnableVerboseLogging = true;
        
                IWebDriver driver = new ChromeDriver(service, options);
        
                try
                {
                    // Open a new tab, which should be the "NTP local" page.
                    ((IJavaScriptExecutor)driver).ExecuteScript("window.open();");
                    System.Threading.Thread.Sleep(1000); // Wait for the new tab to open
        
                    string originalHandle = driver.CurrentWindowHandle;
                    string ntpHandle = "";
        
                    // Find the handle of the "NTP local" window.
                    foreach (string handle in driver.WindowHandles)
                    {
                        if (handle != originalHandle)
                        {
                            driver.SwitchTo().Window(handle);
                            if (driver.Title == "NTP  local")
                            {
                                ntpHandle = handle;
                                break;
                            }
                        }
                    }
        
                    Assert.That(ntpHandle, Is.Not.Empty, "Could not find the 'NTP  local' window.");
        
                    // Attempt to switch to the "NTP local" window and perform an action.
                    // This is expected to throw an exception if the bug is present.
                    driver.SwitchTo().Window(ntpHandle);
                    Assert.Throws<WebDriverException>(() => driver.Navigate().GoToUrl("https://www.google.com"),
                        "Navigating from 'NTP local' should have failed.");
                }
                finally
                {
                    driver.Quit();
                }
            }
        }
        
