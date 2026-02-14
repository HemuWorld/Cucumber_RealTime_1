package org.example.pages;

import org.example.core.driver.BrowserActions;
import org.openqa.selenium.By;

public class AmazonHomePage extends BrowserActions {

    private final By searchBox =
            By.id("twotabsearchtextbox");

    private final By searchButton =
            By.id("nav-search-submit-button");

    private final By searchResults =
            By.cssSelector("div.s-result-item");

    public void enterSearchText(String product) {
        type(searchBox, product);
    }

    public void clickSearchButton() {
        click(searchButton);
    }

    public boolean isResultDisplayed() {
        return isElementDisplayed(searchResults);
    }

    public boolean pageContainsText(String text) {
        return getPageSource()
                .toLowerCase()
                .contains(text.toLowerCase());
    }
}
