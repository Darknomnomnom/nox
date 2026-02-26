# Nox
A custom programming language and compiler architecture built to explore the internal mechanics of instruction execution.  
Based on the Lox language from the book "Crafting Interpreters"

## Technical Focus
**Lexical Analysis:** Hand-rolled stateful scanner with support for nested block comments and multi-line strings.  
**Parsing:** Recursive descent parser generating an Abstract Syntax Tree (AST).  
**Roadmap:** Transitioning from a Java-based tree-walk interpreter to a low-level C Bytecode Virtual Machine to master manual memory management and ISA.