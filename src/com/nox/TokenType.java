package com.nox;

// To contain only constants
enum TokenType {
    // Single char tokens
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE,
    // LEFT_ANG, RIGHT_ANG,
    DOT, COMMA, STAR, MINUS, PLUS, SEMICOLON, SLASH,
    // F_SLASH, B_SLASH, QUOTE,

    // One or two character tokens
    LESS, LESS_EQUAL, GREATER, GREATER_EQUAL, EQUAL, EQUAL_EQUAL, BANG, BANG_EQUAL,

    // Reserved keywords
    FOR, WHILE, IF, ELSE, PRINT, RETURN, FUN, OR, AND, CLASS, TRUE, FALSE,
    NIL, SUPER, THIS, VAR,
    // ELSE_IF

    // Literals
    IDENTIFIER, STRING, NUMBER,

    EOF,
}
