package com.webank.streaming;

import com.webank.streaming.example.ChatServiceExample;

/**
 * Streaming Client Main Class
 */
public class Main {
    
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }
        
        try {
            switch (args[0].toLowerCase()) {
                case "chat":
                    // Remove "chat" parameter, pass remaining arguments
                    String[] chatArgs = new String[args.length - 1];
                    System.arraycopy(args, 1, chatArgs, 0, chatArgs.length);
                    ChatServiceExample.main(chatArgs);
                    break;
                case "help":
                default:
                    printUsage();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void printUsage() {
        System.out.println("Streaming Client Usage:");
        System.out.println();
        System.out.println("Chat Service Example:");
        System.out.println("  java -jar streaming-client.jar chat server   # Start chat server");
        System.out.println("  java -jar streaming-client.jar chat client   # Start chat client");
        System.out.println();
        System.out.println("For more information, refer to: docs/user/001_quick_start.md");
    }
}