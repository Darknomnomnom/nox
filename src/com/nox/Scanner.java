package com.nox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import static com.nox.TokenType.*;

public class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    // First char of lexeme
    private int start = 0;
    // char being considered
    private int current = 0;
    private int line = 1;
    // nested comment flag
    int level = 1;
    // reserved keywords hash map
    // maximal munch
    private static final Map<String, TokenType> keywords;

    public Scanner(String source) {
        this.source = source;
    }

    static {
        keywords = new HashMap<>();
        keywords.put("or", OR);
        keywords.put("and", AND);
        keywords.put("for", FOR);
        keywords.put("while", WHILE);
        keywords.put("if", IF);
        keywords.put("else", ELSE);
        keywords.put("fun", FUN);
        keywords.put("return", RETURN);
        keywords.put("print", PRINT);
        keywords.put("class", CLASS);
        keywords.put("var", VAR);
        keywords.put("true", TRUE);
        keywords.put("false", FALSE);
        keywords.put("nil", NIL);
        keywords.put("super", SUPER);
        keywords.put("this", THIS);
    }


    // package-private because it needs to communicate in the whole package using the Scanner instance
    List<Token> scanTokens() {
        while (!isAtEnd()) {
            // Consume all tokens until we reach end of file
            start = current;
            scanToken();
        }
        // Consume EOF token
        tokens.add(new Token(EOF, "", null, line));
        return tokens;
    }

    private void scanToken() {
        // each character makes the pointer move ahead, until EOF
        char c = advance();
        switch (c) {
            // single char tokens
            case '(': addToken(LEFT_PAREN); break;
            case ')': addToken(RIGHT_PAREN); break;
            case '{': addToken(LEFT_BRACE); break;
            case '}': addToken(RIGHT_BRACE); break;
            case '.': addToken(DOT); break;
            case ',': addToken(COMMA); break;
            case '+': addToken(PLUS); break;
            case '-': addToken(MINUS); break;
            case '*': addToken(STAR); break;
            case ';': addToken(SEMICOLON); break;
            // single or double char tokens
            case '!': addToken(match('=') ? BANG_EQUAL : BANG); break;
            case '=': addToken(match('=') ? EQUAL_EQUAL : EQUAL); break;
            case '<': addToken(match('=') ? LESS_EQUAL: LESS); break;
            case '>': addToken(match('=') ? GREATER_EQUAL: GREATER); break;
            // whitespaces
            case '\r': case ' ': case '\t': break;
            // next line
            case '\n': line++; break;
            // Comments
            case '/':
                if (match('/')) {
                // ignore if true
                while (!isAtEnd() && peek() != '\n') advance();
                } else if (match('*')) {
                    // this is for C-style /*...*/ comments
                    // match() moves the current pointer and returns true
                    // this works for both single and multi-line comments
                    // need to consider nested comments
//                    while (!isAtEnd()) {
//                        if (peek() == '*' && peekNext() == '/') {
//                            advance();
//                            advance();
//                            break;
//                        }
//                        else advance();
//                    }
                    while (!isAtEnd()) {
                        // each nested comment increments the depth
                        if (peek() == '/' && peekNext() == '*') level++;
                        // each exit from a nested comment decrements the depth
                        if (peek() == '*' && peekNext() == '/') level--;
                        if (level == 1) {
                            if (peek() == '*' && peekNext() == '/') {
                                advance();
                                advance();
                                break;
                            } else advance();
                        }
                    }
                }
                else {
                // division
                addToken(SLASH);
                }
                break;
            // Strings
            case '"': string(); break;
            // Identifiers, numbers and unexpected characters
            default:
                // number
                if (isDigit(c)) { number();}
                // identifier
                // if token starts with _ or letter ---> identifier
                else if (isAlpha(c)) { identifier();}
                // also applies to reserved words - maximal match
                // writing case for every keyword is tedious

                // unexpected character
                else { Nox.error(line, "unexpected character");}
                break;
        }

    }

    private char advance() {
        return source.charAt(current++);
    }

    // look at current character without consuming
    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    // look at (current + 1) character without consuming
    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    // for double char tokens
    private boolean match(char expected) {
     // includes out of bounds check
        if (isAtEnd()) return false;
        if (peek() != expected) return false;
        // if true
        current++;
        return true;

    }

    // for numbers
    private void number() {
        // keep consuming digits
        while (isDigit(peek())) advance();
        // if number has a fractional part, consume the dot
        if (peek() == '.' && isDigit(peekNext())) {
            advance();
            // consume the numbers beyond the dot
            while (isDigit(peek())) advance();
        }

        addToken(NUMBER, Double.parseDouble(source.substring(start, current)));
    }

    // for strings (be mindful of quotation marks)
    private void string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++;
            advance();
        }
        // if user forgot to add closing quotation mark
        if (isAtEnd()) {
            Nox.error(line, "Unterminated string.");
        }
        // now peek() == '"'
        advance();
        // Trim the quotation marks for the literal
        String literal = source.substring(start + 1, current - 1);
        addToken(STRING, literal);
    }

    // for identifiers (they have no literals)
    private void identifier() {
        while (isAlphanumeric(peek()) && !isAtEnd()) advance();
        String text = source.substring(start, current);
        TokenType keywordValue = keywords.get(text);
        // if true ---> not a reserved keyword
        if (keywordValue == null) keywordValue = IDENTIFIER;
        addToken(keywordValue);
    }


    // if char is digit
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // if char is alphabet
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <=
                'Z') || c == '_';
    }

    // if char is either digit or alphabet
    private boolean isAlphanumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    // for single char tokens
    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }


}
