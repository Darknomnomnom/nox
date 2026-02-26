package com.nox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Nox {
    static boolean hadError = false;
    public static void main(String[] args) throws IOException {
        // Handle REPL and files
        if (args.length > 1) {
            System.out.println("Usage: jlox [script]");
            System.exit(64); // Command line usage error

        } else if (args.length == 1) {
            // Read the file
            runFile(args[0]);
        } else {
            runPrompt();
        }
    }

    public static void runFile(String path) throws IOException {
        // Store contents of file in an array
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        // decode the bytes (stored in buffer memory) into readable characters while running the contents
        run(new String(bytes, Charset.defaultCharset()));
        // If file contains an error
        if (hadError) System.exit(65); // Incorrect input data
    }

    public static void runPrompt() throws IOException {
        // System.in reads raw bytes from user input
        // InputStreamReader decodes bytes to readable characters
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        for (;;) {
            System.out.println("> ");
            String line = reader.readLine();
            if (line == null) break;
            run(line);
            hadError = false;
        }
    }

    // Main run function
    public static void run(String source) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        // Print the tokens
        for (Token token : tokens) {
            System.out.println(token);
        }
    }

    // Error handling
    static void error(int line, String message) {
        report(line, "", message);
    }

    private static void report(int line, String where, String message) {
        System.err.println("[line " + "] Error" + where + ": " + message);
        // flag to indicate if an error occured on given line
        hadError = true;
    }
}
