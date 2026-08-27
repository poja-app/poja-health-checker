package io.poja.health.service.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.util.List;
import java.util.function.BiFunction;
import org.springframework.stereotype.Component;

/**
 * Runs a piece of work against a real headless Chromium page. It owns the Playwright, browser and
 * page lifecycle, and the Lambda-specific Chromium flags, so callers only describe what they want
 * to read from the page.
 */
@Component
public class PlaywrightPageRunner {

  private static final List<String> CHROMIUM_LAMBDA_ARGS =
      List.of(
          // Lambda already is the sandbox, and the kernel features Chromium's own
          // sandbox needs are not there.
          "--no-sandbox",
          // /dev/shm is 64 MB on Lambda, far below what Chromium assumes.
          "--disable-dev-shm-usage",
          "--disable-gpu",
          // Lambda's PID namespace breaks Chromium's zygote, so renderers die at fork.
          // Running them in-process is what makes newPage() survive here.
          "--no-zygote",
          "--single-process");

  /**
   * Opens {@code url} in a fresh page, then hands the page and its browser to {@code onPage} and
   * returns whatever it produces. Everything is closed once {@code onPage} returns.
   */
  public <T> T onPage(String url, BiFunction<Page, Browser, T> onPage) {
    try (var playwright = Playwright.create();
        var browser =
            playwright
                .chromium()
                .launch(new LaunchOptions().setHeadless(true).setArgs(CHROMIUM_LAMBDA_ARGS))) {
      var page = browser.newPage();
      page.navigate(url);
      return onPage.apply(page, browser);
    }
  }
}
