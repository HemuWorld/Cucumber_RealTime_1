package org.example.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.example.core.retry.RetryTransformer;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

@Listeners({RetryTransformer.class})
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {
                "org.example.steps",
                "org.example.hooks"
        },
        plugin = {
                "pretty",
                "summary",
                "org.example.hooks.CucumberStepListener"
        },
        monochrome = true,
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class TestRunner extends AbstractTestNGCucumberTests {
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
