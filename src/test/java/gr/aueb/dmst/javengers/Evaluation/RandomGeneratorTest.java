package gr.aueb.dmst.javengers.Evaluation;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import gr.aueb.dmst.javengers.Evaluation.Generator.RandomGenerator;
import gr.aueb.dmst.javengers.Evaluation.Handlers.EvaluationClient;
import gr.aueb.dmst.javengers.common.dto.PassengerRequest;

public class RandomGeneratorTest {
    
    private static class FakeEvaluationClient extends EvaluationClient {
        List<PassengerRequest> sentRequests = new ArrayList<>();
        RandomGenerator randomGenerator;

        FakeEvaluationClient() {
            super("http://localhost:8080", null, null);
        }

        @Override 
        public void sendPassengerRequestAsync(PassengerRequest passengerRequest) {
            sentRequests.add(passengerRequest);
            if (randomGenerator != null) {
                randomGenerator.RequestSentSuccessfully();
            }
        }
    }

    private FakeEvaluationClient fakeClient;
    private RandomGenerator randomGenerator;
    private static final int TOTAL_FLOORS = 10;

    @Before
    public void setUp() {
        fakeClient = new FakeEvaluationClient();
        randomGenerator = new RandomGenerator(fakeClient, TOTAL_FLOORS);
        fakeClient.randomGenerator = randomGenerator;
    }

    @After 
    public void tearDown() {
        if (randomGenerator != null) {
            randomGenerator.stop();
        }
        if (fakeClient != null) {
            fakeClient.sentRequests.clear();
            fakeClient.randomGenerator = null;
        }
        randomGenerator = null;
        fakeClient = null;
    }

    @Test
    public void testGenerateRequests() {
        int totalRequests = 5;
        randomGenerator.start(totalRequests);

        Assert.assertEquals(totalRequests, fakeClient.sentRequests.size());

        for (PassengerRequest request : fakeClient.sentRequests) {
            Assert.assertTrue(request.getSourceFloor() >= 0 && request.getSourceFloor() <= TOTAL_FLOORS);
            Assert.assertTrue(request.getDestinationFloor() >= 0 && request.getDestinationFloor() <= TOTAL_FLOORS);
            Assert.assertNotEquals(request.getSourceFloor(), request.getDestinationFloor());
        }
    }
}



