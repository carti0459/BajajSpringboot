package com.bajaj.service;

import com.bajaj.dto.FinalQueryRequest;
import com.bajaj.dto.GenerateWebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private static final String NAME = "John Doe";
    private static final String REG = "REG12347";
    private static final String EMAIL = "john@example.com";

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {

        // Step 1: POST to generate webhook
        String requestBody = String.format("{\"name\": \"%s\", \"regNo\": \"%s\", \"email\": \"%s\"}",
                NAME, REG, EMAIL);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                GenerateWebhookResponse.class);

        GenerateWebhookResponse resp = response.getBody();
        assert resp != null;

        String webhookUrl = resp.getWebhook();
        String token = resp.getAccessToken();

        // Step 2: Final SQL query
        String sqlQuery = "SELECT d.DEPARTMENT_NAME, t.max_salary AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE " +
                "FROM DEPARTMENT d JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
                "JOIN (SELECT EMP_ID, SUM(AMOUNT) AS total_salary, DEPARTMENT, " +
                "MAX(SUM(AMOUNT)) OVER (PARTITION BY DEPARTMENT) AS max_salary " +
                "FROM PAYMENTS p JOIN EMPLOYEE e2 ON p.EMP_ID = e2.EMP_ID " +
                "WHERE DAY(p.PAYMENT_TIME) != 1 GROUP BY EMP_ID, DEPARTMENT) t " +
                "ON t.EMP_ID = e.EMP_ID AND t.DEPARTMENT = d.DEPARTMENT_ID " +
                "AND t.total_salary = t.max_salary ORDER BY d.DEPARTMENT_NAME;";

        // Step 3: POST answer to returned webhook with JWT
        HttpHeaders sendHeaders = new HttpHeaders();
        sendHeaders.setContentType(MediaType.APPLICATION_JSON);
        sendHeaders.set("Authorization", token);

        FinalQueryRequest queryReq = new FinalQueryRequest(sqlQuery);

        HttpEntity<FinalQueryRequest> finalEntity = new HttpEntity<>(queryReq, sendHeaders);

        restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                finalEntity,
                String.class);

        System.out.println("✔ SQL Query Successfully Submitted to Webhook!");
    }
}