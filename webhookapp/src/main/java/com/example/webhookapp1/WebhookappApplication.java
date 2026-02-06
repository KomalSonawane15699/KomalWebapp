package com.example.webhookapp1;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookappApplication implements CommandLineRunner {

    @Autowired
    private RestTemplate restTemplate;

    public static void main(String[] args) {
        SpringApplication.run(WebhookappApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    public void run(String... args) {

        try {
            

            String generateUrl =
                    "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "John Doe");
            requestBody.put("regNo", "90");
            requestBody.put("email", "john@example.com");

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(generateUrl, requestBody, Map.class);

            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null) {
                System.out.println("Failed to get webhook response");
                return;
            }

            String webhookUrl = responseBody.get("webhook").toString();
            String accessToken = responseBody.get("accessToken").toString();

           

            String regNo = "90";
            int lastTwoDigits =
                    Integer.parseInt(regNo.substring(regNo.length() - 2));

            boolean isEven = lastTwoDigits % 2 == 0;

           

            String finalQuery = null;

            if (isEven) {
            
                finalQuery = "select d.department_name AS DEPARTMENT_NAME SUM(p.amount) AS SALARY FROM employees e JOIN departments  ON e.department_id = d.department_id JOIN payments ON e.employee_id = p.employee_id ;"; 
       
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            Map<String, String> submitBody = new HashMap<>();
            submitBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(submitBody, headers);

            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Submission Response:");
            System.out.println(submitResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
