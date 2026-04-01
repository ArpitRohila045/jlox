package com.lox.ast;

import com.lox.scanner.Token;
import com.lox.scanner.TokenType;

/**
 * A visitor that converts an Abstract Syntax Tree (AST) into a
 * Lisp-style parenthesized string (S-expression).
 * * Example: (- 123) * (group 45.67) -> (* (- 123) (group 45.67))
 */
public class AstPrinter implements Expr.Visitor<String> {

    /**
     * The entry point for printing. It initiates the recursive
     * traversal of the expression tree.
     */
    public String print(Expr expr) {
        return expr.accept(this);
    }

    /**
     * Formats a binary expression (e.g., +, -, *, /).
     */
    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return parenthesize(expr.operator.lexeme,
                expr.left, expr.right);
    }

    /**
     * Formats a grouping expression (expressions inside parentheses).
     */
    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    /**
     * Formats literal values (numbers, strings, booleans, nil).
     */
    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    /**
     * Formats a unary expression (e.g., - negation or ! logic).
     */
    @Override
    public String visitUnaryExpr(Expr.Unary expr) {
        return parenthesize(expr.operator.lexeme, expr.right);
    }

    /**
     * A helper method that wraps an operation and its sub-expressions in
     * parentheses. It uses recursion by calling 'accept' on every sub-expression.
     * * @param name  The operator or name of the grouping.
     * @param exprs The sub-expressions to be nested inside.
     * @return      A formatted string like "(op expr1 expr2 ...)"
     */
    private String parenthesize(String name, Expr... exprs) {
        StringBuilder builder = new StringBuilder();

        builder.append("(").append(name);
        for (Expr expr : exprs) {
            builder.append(" ");
            // This is where the magic happens: it sends the visitor
            // back down into the next level of the tree.
            builder.append(expr.accept(this));
        }
        builder.append(")");

        return builder.toString();
    }

    /**
     * Manual test to ensure the printer correctly nests expressions.
     */
    public static void main(String[] args) {
        // Construct: -123 * (45.67)
        Expr expression = new Expr.Binary(
                new Expr.Unary(
                        new Token(TokenType.MINUS, "-", null, 1),
                        new Expr.Literal(123)),
                new Token(TokenType.STAR, "*", null, 1),
                new Expr.Grouping(
                        new Expr.Literal(45.67)));

        System.out.println(new AstPrinter().print(expression));
    }
}