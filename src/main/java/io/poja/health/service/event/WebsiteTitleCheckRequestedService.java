package io.poja.health.service.event;

import io.poja.health.endpoint.event.model.WebsiteTitleCheckRequested;
import io.poja.health.service.playwright.PlaywrightPageRunner;
import java.util.function.Consumer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Opens the requested website with a real Chromium driven by Playwright, and logs the document
 * title. It only reads the page, it submits nothing.
 */
@Service
@AllArgsConstructor
@Slf4j
public class WebsiteTitleCheckRequestedService implements Consumer<WebsiteTitleCheckRequested> {

  private final PlaywrightPageRunner pageRunner;

  @Override
  public void accept(WebsiteTitleCheckRequested event) {
    var url = event.getUrl();
    log.info("Checking website title, url={}, attemptNb={}", url, event.getAttemptNb());

    var title = pageRunner.onPage(url, (page, browser) -> page.title());
    log.info("Opened {}: title={}", url, title);
  }
}
