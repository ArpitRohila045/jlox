package com.lox;

import com.lox.Interpreter.Interpreter;
import com.lox.ast.AstPrinter;
import com.lox.ast.Expr;
import com.lox.parser.Parser;
import com.lox.scanner.Scanner;
import com.lox.scanner.Token;
import com.lox.scanner.TokenType;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import com.lox.error.RuntimeError;

public class Lox {

    private static final Interpreter interpreter = new Interpreter();
    static boolean hadError = false;
    static boolean hadRuntimeError = false;

    public static void main(String[] args) throws IOException{
        if(args.length > 1){
            System.out.println("Usage: jLox [script]");
            System.exit(64);
        }else if(args.length == 1){
            runFile(args[0]);
        }else {
            runPrompt();
        }
    }

    public static void runFile(String Path) throws IOException{
        byte[] bytes = Files.readAllBytes(Paths.get(Path));
        run(new String(bytes, Charset.defaultCharset()));

        if(hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);
    }

    public static void runPrompt() throws IOException{
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        for(;;){
            System.out.print(">> ");
            String line = reader.readLine();
            if(line == null) break;
            run(line);

            hadError = false;
        }
    }

    public static void run(String source){
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        Expr expr = parser.parse();

        // Stop if there was a syntax error.
        if (hadError) return;

        // System.out.println(new AstPrinter().print(expr));
        interpreter.interpret(expr);
    }

    public static void error(int line, String message) {
        report(line, "", message);
    }

    private static void report(int line, String where, String message) {
        System.err.println(
                "[line " + line + "] Error" + where + ": " + message);
        hadError = true;
    }

    public static void error(Token token, String message) {
        if (token.type == TokenType.EOF) {
            report(token.line, " at end", message);
        } else {
            report(token.line, " at '" + token.lexeme + "'", message);
        }
    }

    public static void runtimeError(RuntimeError error) {
        System.err.println(error.getMessage() +
                "\n[line " + error.token.line + "]");
        hadRuntimeError = true;
    }
}
