package lab2;

import org.testng.annotations.Test;

/**
 * Smoke test ensuring application entry can be invoked (optional lightweight check).
 */
public class Lab2ApplicationSmokeTest {

    /**
     * Main does not throw during demo run.
     *
     * @throws Exception any failure from main
     */
    @Test
    public void mainRuns() throws Exception {
        Lab2Application.main(new String[0]);
    }
}
