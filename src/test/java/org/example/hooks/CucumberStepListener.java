package org.example.hooks;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.TestStepFinished;
import io.cucumber.plugin.event.TestStepStarted;
import org.example.core.reporting.ExtentContext;
import org.example.core.reporting.ReporterManager;
import org.example.core.services.FailureContext;
import org.example.core.services.FailureHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CucumberStepListener implements ConcurrentEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(CucumberStepListener.class);

    @Override
    public void setEventPublisher(EventPublisher publisher) {

        publisher.registerHandlerFor(TestStepStarted.class, this::handleStepStarted);
        publisher.registerHandlerFor(TestStepFinished.class, this::handleStepFinished);
    }

    private void handleStepStarted(TestStepStarted event) {

        if (event.getTestStep() instanceof PickleStepTestStep step) {

            String stepText = step.getStep().getKeyword()
                    + step.getStep().getText();

            ReporterManager.createStep(stepText);

            // Optional: Log step start
            log.info("STEP STARTED -> {}", stepText);
        }
    }

    private void handleStepFinished(TestStepFinished event) {

        if (event.getTestStep() instanceof PickleStepTestStep step) {

            var result = event.getResult();
            long duration = result.getDuration().toMillis();

            String stepText = step.getStep().getKeyword()
                    + step.getStep().getText();

            var stepNode = ExtentContext.getStep();

            switch (result.getStatus()) {

                case PASSED -> {
                    if (stepNode != null) {
                        stepNode.pass("Duration: " + duration + " ms");
                    }
                    log.info("STEP PASSED  -> {} ({} ms)", stepText, duration);
                }

                case FAILED -> {
                    FailureContext context =
                            new FailureContext(stepText, result.getError());

                    FailureHandler.handle(context);
                }


                case SKIPPED -> {
                    if (stepNode != null) {
                        stepNode.skip("Step Skipped");
                    }
                    log.warn("STEP SKIPPED -> {}", stepText);
                }

                default -> {
                    if (stepNode != null) {
                        stepNode.info("Step Finished");
                    }
                    log.debug("STEP FINISHED -> {}", stepText);
                }
            }
        }
    }
}
