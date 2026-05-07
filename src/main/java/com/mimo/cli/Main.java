package com.mimo.cli;

import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * MiMo CLI - Command Line Interface for MiMo-V2.5 AI Model
 * 
 * Usage:
 *   java -jar mimo-cli.jar "Your prompt text here"
 *   
 * Options:
 *   --help, -h        Show help message
 *   --version, -v     Show version information
 *   --model, -m       Specify model version (default: v2.5)
 *   --max-tokens, -t  Maximum tokens to generate (default: 500)
 *   --temperature, -e Temperature setting (default: 0.7)
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final String VERSION = "1.0.0";
    private static final String APP_NAME = "MiMo CLI Toolkit";
    
    public static void main(String[] args) {
        logger.info("{} v{} starting...", APP_NAME, VERSION);
        
        // Parse command line arguments
        CommandLine cmd = parseArguments(args);
        if (cmd == null) {
            System.exit(1);
        }
        
        try {
            // Handle help and version options
            if (cmd.hasOption("help")) {
                printHelp();
                System.exit(0);
            }
            
            if (cmd.hasOption("version")) {
                System.out.println(APP_NAME + " v" + VERSION);
                System.exit(0);
            }
            
            // Get the prompt from remaining arguments
            String[] remainingArgs = cmd.getArgs();
            if (remainingArgs.length == 0) {
                System.err.println("Error: Please provide a prompt text.");
                printHelp();
                System.exit(1);
            }
            
            // Combine all remaining arguments as the prompt
            String prompt = String.join(" ", remainingArgs);
            
            // Handle file input
            if (cmd.hasOption("file")) {
                String filePath = cmd.getOptionValue("file");
                try {
                    prompt = readFileContent(filePath);
                    logger.info("Read prompt from file: {}", filePath);
                } catch (IOException e) {
                    logger.error("Failed to read file: {}", filePath, e);
                    System.err.println("Error: Failed to read file - " + e.getMessage());
                    System.exit(1);
                }
            }
            
            // Get options
            String model = cmd.getOptionValue("model", "v2.5");
            int maxTokens = Integer.parseInt(cmd.getOptionValue("max-tokens", "500"));
            double temperature = Double.parseDouble(cmd.getOptionValue("temperature", "0.7"));
            
            // Execute the MiMo request
            executeMiMoRequest(prompt, model, maxTokens, temperature);
            
        } catch (Exception e) {
            logger.error("Error occurred: {}", e.getMessage(), e);
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Execute the MiMo API request
     */
    private static void executeMiMoRequest(String prompt, String model, int maxTokens, double temperature) {
        logger.info("Sending request to MiMo model: {}", model);
        logger.info("Prompt: {}", prompt);
        logger.info("Parameters: maxTokens={}, temperature={}", maxTokens, temperature);
        
        try {
            // Create MiMo client
            MiMoClient client = new MiMoClient();
            
            // Generate text
            String response = client.generateText(prompt, model, maxTokens, temperature);
            
            // Print the response
            System.out.println("\n" + response + "\n");
            
            logger.info("Request completed successfully");
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute MiMo request: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parse command line arguments
     */
    private static CommandLine parseArguments(String[] args) {
        Options options = createOptions();
        
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        
        try {
            return parser.parse(options, args);
        } catch (ParseException e) {
            System.err.println("Error parsing arguments: " + e.getMessage());
            formatter.printHelp("mimo-cli [OPTIONS] PROMPT", options);
            return null;
        }
    }
    
    /**
     * Create command line options
     */
    private static Options createOptions() {
        Options options = new Options();
        
        // Help option
        options.addOption(Option.builder("h")
                .longOpt("help")
                .desc("Show this help message")
                .hasArg(false)
                .build());
        
        // Version option
        options.addOption(Option.builder("v")
                .longOpt("version")
                .desc("Show version information")
                .hasArg(false)
                .build());
        
        // Model option
        options.addOption(Option.builder("m")
                .longOpt("model")
                .desc("MiMo model version (default: v2.5)")
                .hasArg()
                .argName("MODEL")
                .build());
        
        // Max tokens option
        options.addOption(Option.builder("t")
                .longOpt("max-tokens")
                .desc("Maximum tokens to generate (default: 500)")
                .hasArg()
                .argName("TOKENS")
                .build());
        
        // Temperature option
        options.addOption(Option.builder("e")
                .longOpt("temperature")
                .desc("Temperature for generation (default: 0.7)")
                .hasArg()
                .argName("VALUE")
                .build());
        
        // File input option
        options.addOption(Option.builder("f")
                .longOpt("file")
                .desc("Read prompt from file")
                .hasArg()
                .argName("FILE")
                .build());
        
        return options;
    }
    
    /**
     * Print help message
     */
    private static void printHelp() {
        HelpFormatter formatter = new HelpFormatter();
        
        String header = "\nMiMo CLI Toolkit - Command Line Interface for MiMo-V2.5\n\n";
        String footer = "\nExamples:\n" +
                       "  mimo-cli \"Write a Java Hello World program\"\n" +
                       "  mimo-cli --model v2.5 --max-tokens 1000 \"Explain quantum computing\"\n" +
                       "  mimo-cli --temperature 0.3 \"Translate: Hello world to Chinese\"\n" +
                       "  mimo-cli --file input.txt                      # Read prompt from file\n" +
                       "\nFor more information, visit: https://github.com/liaozhe789/mimo-cli-toolkit\n";
        
        formatter.printHelp("mimo-cli [OPTIONS] PROMPT", 
                           header, 
                           createOptions(), 
                           footer);
    }
    
    /**
     * Read content from a file
     */
    private static String readFileContent(String filePath) throws IOException {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IOException("Failed to read file: " + filePath, e);
        }
    }
}