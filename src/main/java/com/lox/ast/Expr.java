package com.lox.ast;

import com.lox.scanner.Token;

/**
 * Base class for all expressions in the Lox language.
 * <p>
 * This class implements the Visitor Pattern to allow adding new operations
 * (like printing, evaluating, or type-checking) without modifying the
 * individual expression subclasses.
 */
public abstract class Expr {

    /**
     * Dispatches the expression to the appropriate visitor method.
     * * @param <R>     The return type of the visitor operation.
     * @param visitor The visitor implementation to execute.
     * @return        The result of the visitor's operation.
     */
    abstract <R> R accept(Visitor<R> visitor);

    /**
     * Interface for operations that can be performed on the AST.
     * Every new operation on expressions must implement this interface.
     */
    interface Visitor<R> {
        R visitBinaryExpr(Binary expr);
        R visitGroupingExpr(Grouping expr);
        R visitLiteralExpr(Literal expr);
        R visitUnaryExpr(Unary expr);
    }

    /**
     * Represents a binary operation like addition (1 + 2) or logic (true == false).
     */
    public static class Binary extends Expr {
        public Binary(Expr left, Token operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitBinaryExpr(this);
        }

        final Expr left;      // The left operand
        final Token operator; // The operator token (e.g., PLUS, MINUS)
        final Expr right;     // The right operand
    }

    /**
     * Represents an expression wrapped in parentheses: (expression).
     * This is used solely to affect the precedence of operations.
     */
    public static class Grouping extends Expr {
        public Grouping(Expr expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitGroupingExpr(this);
        }

        final Expr expression; // The inner expression being grouped
    }

    /**
     * Represents a literal value like a Number (123), String ("hello"),
     * Boolean (true), or null (nil).
     */
    public static class Literal extends Expr {
        public Literal(Object value) {
            this.value = value;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitLiteralExpr(this);
        }

        final Object value; // The raw Java value (Double, String, Boolean, or null)
    }

    /**
     * Represents a unary operation like negation (-5) or logical not (!true).
     */
    public static class Unary extends Expr {
        public Unary(Token operator, Expr right) {
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitUnaryExpr(this);
        }

        final Token operator; // The operator token (e.g., BANG, MINUS)
        final Expr right;      // The operand the operator acts upon
    }
}