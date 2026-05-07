package com.mimo.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * MiMo API Client for interacting with MiMo-V2.5
 * 
 * This class handles HTTP communication with the MiMo API.
 * For production use, you should add proper error handling,
 * retry logic, and configuration management.
 */
public class MiMoClient {
    private static final Logger logger = LoggerFactory.getLogger(MiMoClient.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // Configuration - TODO: Move to config file
    private static final String DEFAULT_API_URL = "https://api.xiaomimimo.com/v1/chat/completions";
    private static final String API_KEY = System.getenv("MIMO_API_KEY");
    
    /**
     * Generate text using MiMo model
     * 
     * @param prompt The text prompt to send
     * @param model The model version to use
     * @param maxTokens Maximum tokens to generate
     * @param temperature Temperature setting
     * @return Generated text response
     * @throws IOException If API call fails
     * @throws RuntimeException If API key is not set
     */
    public String generateText(String prompt, String model, int maxTokens, double temperature) 
            throws IOException {
        
        // Check API key
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            throw new RuntimeException(
                "MIMO_API_KEY environment variable is not set. " +
                "Please set it with: export MIMO_API_KEY=your_api_key"
            );
        }
        
        // Create HTTP client
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // Create HTTP POST request
            HttpPost httpPost = new HttpPost(DEFAULT_API_URL);
            
            // Set headers
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + API_KEY);
            httpPost.setHeader("User-Agent", "MiMo-CLI/1.0.0");
            
            // Create request body
            String requestBody = createRequestBody(prompt, model, maxTokens, temperature);
            logger.debug("Request body: {}", requestBody);
            
            httpPost.setEntity(new StringEntity(requestBody, "UTF-8"));
            
            // Execute request
            logger.info("Sending request to MiMo API...");
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                // Check response status
                int statusCode = response.getStatusLine().getStatusCode();
                logger.info("Response status: {}", statusCode);
                
                if (statusCode != 200) {
                    throw new IOException("API request failed with status: " + statusCode);
                }
                
                // Parse response
                HttpEntity entity = response.getEntity();
                String responseBody = EntityUtils.toString(entity, "UTF-8");
                logger.debug("Response body: {}", responseBody);
                
                // Extract generated text from response
                return extractGeneratedText(responseBody);
            }
        } catch (Exception e) {
            logger.error("Failed to call MiMo API", e);
            throw new IOException("Failed to call MiMo API: " + e.getMessage(), e);
        }
    }
    
    /**
     * Create the JSON request body for MiMo API
     */
    private String createRequestBody(String prompt, String model, int maxTokens, double temperature) 
            throws IOException {
        
        ObjectNode requestNode = objectMapper.createObjectNode();
        
        // Model parameter
        requestNode.put("model", model);
        
        // Messages array
        JsonNode messagesNode = objectMapper.createArrayNode()
                .add(objectMapper.createObjectNode()
                        .put("role", "user")
                        .put("content", prompt));
        requestNode.set("messages", messagesNode);
        
        // Generation parameters
        requestNode.put("max_tokens", maxTokens);
        requestNode.put("temperature", temperature);
        requestNode.put("top_p", 0.95);
        requestNode.put("frequency_penalty", 0.0);
        requestNode.put("presence_penalty", 0.0);
        requestNode.put("stream", false);
        
        return objectMapper.writeValueAsString(requestNode);
    }
    
    /**
     * Extract generated text from API response
     */
    private String extractGeneratedText(String responseBody) throws IOException {
        JsonNode rootNode = objectMapper.readTree(responseBody);
        
        // Check for errors
        if (rootNode.has("error")) {
            String errorMsg = rootNode.get("error").get("message").asText();
            throw new IOException("API returned error: " + errorMsg);
        }
        
        // Extract choices
        JsonNode choicesNode = rootNode.get("choices");
        if (choicesNode == null || !choicesNode.isArray() || choicesNode.size() == 0) {
            throw new IOException("No choices in API response");
        }
        
        JsonNode firstChoice = choicesNode.get(0);
        JsonNode messageNode = firstChoice.get("message");
        
        if (messageNode == null) {
            throw new IOException("No message in choice");
        }
        
        JsonNode contentNode = messageNode.get("content");
        if (contentNode == null) {
            throw new IOException("No content in message");
        }
        
        return contentNode.asText().trim();
    }
    
    /**
     * Simple test method for demonstration
     * This method simulates API response for testing without actual API key
     */
    public String generateTextMock(String prompt, String model, int maxTokens, double temperature) {
        logger.info("Using mock mode - no actual API call");
        
        // Simulate API processing delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        // Return mock response based on prompt
        String lowerPrompt = prompt.toLowerCase();
        
        if (lowerPrompt.contains("hello") || lowerPrompt.contains("你好")) {
            return "Hello! I'm MiMo-V2.5, and I'm here to help you. How can I assist you today?";
        } else if (lowerPrompt.contains("java") && lowerPrompt.contains("program")) {
            return "Here's a simple Java Hello World program:\n\n" +
                   "public class HelloWorld {\n" +
                   "    public static void main(String[] args) {\n" +
                   "        System.out.println(\"Hello, World!\");\n" +
                   "    }\n" +
                   "}\n\n" +
                   "To compile and run:\n" +
                   "1. Save as HelloWorld.java\n" +
                   "2. javac HelloWorld.java\n" +
                   "3. java HelloWorld";
        } else if (lowerPrompt.contains("explain") || lowerPrompt.contains("解释")) {
            return "I'd be happy to explain that! Based on your query \"" + 
                   prompt.substring(0, Math.min(50, prompt.length())) + 
                   "...\", here's a detailed explanation.\n\n" +
                   "This is a demonstration of MiMo CLI toolkit's capabilities. " +
                   "With an actual API key, I would provide a complete and accurate response.";
        } else {
            return "Generated response for: \"" + prompt + "\"\n\n" +
                   "This is a mock response from MiMo CLI toolkit. " +
                   "To get real responses, set the MIMO_API_KEY environment variable with your actual API key.";
        }
    }
}