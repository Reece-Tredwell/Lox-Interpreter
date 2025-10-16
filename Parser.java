import java.util.ArrayList;
import java.util.List;


class Parser {
  private final List<Token> tokens;
  private int current = 0;

  Parser(List<Token> tokens) {
    this.tokens = tokens;
  }

  List<Stmt> parse() {
    List<Stmt> statements = new ArrayList<>();
    while (!isAtEnd()) {
      statements.add(declaration());
    }
    return statements;
  }

  private Stmt declaration() {
    if (match(TokenType.RIVER)) return riverDeclaration();
    if (match(TokenType.OUTPUT)) return outputDeclaration();
    if (check(TokenType.IDENTIFIER) && checkNext(TokenType.EQUAL)) {
      return assignmentDeclaration();
    }
    throw error(peek(), "Expected declaration.");
  }

  private Stmt riverDeclaration() {
    Token name = consume(TokenType.IDENTIFIER, "Expect river name.");
    consume(TokenType.SEMICOLON, "Expect ';' after river declaration.");
    return new Stmt.River(name);
  }

  private Stmt outputDeclaration() {
    Token equals = consume(TokenType.EQUAL, "Expect '='.");
    Token name = consume(TokenType.IDENTIFIER, "Expect river name.");
    consume(TokenType.SEMICOLON, "Expect ';'.");
    return new Stmt.Output(name);
  }

  private Stmt assignmentDeclaration() {
    Token name = consume(TokenType.IDENTIFIER, "Expect river/dam name.");
    consume(TokenType.EQUAL, "Expect '='.");
    Token left = consume(TokenType.IDENTIFIER, "Expect input river.");
    if (match(TokenType.ARROW)) {
      Token right = consume(TokenType.IDENTIFIER, "Expect dam name.");
      consume(TokenType.SEMICOLON, "Expect ';'.");
      return new Stmt.Dam(name, left, right);
    } else if (match(TokenType.PLUS_RIVER)) {
      List<Token> rivers = new ArrayList<>();
      rivers.add(left);
      do {
        rivers.add(consume(TokenType.IDENTIFIER, "Expect river name."));
      } while (match(TokenType.PLUS_RIVER));
      consume(TokenType.SEMICOLON, "Expect ';'.");
      return new Stmt.Combine(name, rivers);
    }
    throw error(peek(), "Invalid assignment.");
  }

  // helper methods (consume, match, check, etc.)

  private boolean match(TokenType... types) {
  for (TokenType type : types) {
    if (check(type)) {
      advance();
      return true;
    }
  }
  return false;
}

private Token consume(TokenType type, String message) {
  if (check(type)) return advance();
  throw error(peek(), message);
}

private boolean check(TokenType type) {
  if (isAtEnd()) return false;
  return peek().type == type;
}

private boolean checkNext(TokenType type) {
  if (isAtEnd()) return false;
  if (tokens.get(current + 1).type == TokenType.EOF) return false;
  return tokens.get(current + 1).type == type;
}

private Token advance() {
  if (!isAtEnd()) current++;
  return previous();
}

private boolean isAtEnd() {
  return peek().type == TokenType.EOF;
}

private Token peek() {
  return tokens.get(current);
}

private Token previous() {
  return tokens.get(current - 1);
}

private ParseError error(Token token, String message) {
  Lox.error(token.line, message);
  return new ParseError();
}

private static class ParseError extends RuntimeException {}

}
