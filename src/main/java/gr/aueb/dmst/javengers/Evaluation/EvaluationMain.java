package gr.aueb.dmst.javengers.Evaluation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import gr.aueb.dmst.javengers.Evaluation.Generator.RandomGenerator;
import gr.aueb.dmst.javengers.Evaluation.Handlers.EvaluationClient;
import gr.aueb.dmst.javengers.Evaluation.Handlers.EvaluationHandler;
import gr.aueb.dmst.javengers.Evaluation.MathEvaluator.MathEvaluator;
import gr.aueb.dmst.javengers.Evaluation.Storage.DataStorage;
import gr.aueb.dmst.javengers.common.dto.ConfigResponse;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;

public class EvaluationMain {
  public static void main(String[] args) throws Exception {

    int port = 9000;
    String centralBaseUrl = "http://localhost:8080";
    int baseElevatorPort = 8081;

    HttpClient httpClient = HttpClient.newHttpClient();
    ObjectMapper objectMapper = new ObjectMapper();

    DataStorage dataStorage = new DataStorage();
    MathEvaluator mathEvaluator = new MathEvaluator();
    EvaluationClient evaluationClient =
        new EvaluationClient(centralBaseUrl, baseElevatorPort, httpClient, objectMapper);

    ConfigResponse configResponse = evaluationClient.getCentralConfig();
    int totalFloors = configResponse.getTotalFloors();

    RandomGenerator randomGenerator = new RandomGenerator(evaluationClient, totalFloors);
    evaluationClient.setDataStorage(dataStorage);
    evaluationClient.setRandomGenerator(randomGenerator);

    EvaluationHandler evaluationHandler =
        new EvaluationHandler(
            objectMapper, randomGenerator, mathEvaluator, dataStorage, evaluationClient);
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/api/v1/evaluation", evaluationHandler);
    server.setExecutor(null);
    server.start();
  }
}
