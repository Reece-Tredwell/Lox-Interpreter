import java.util.List;

abstract class Stmt {
  interface Visitor<R> {
    R visitRiverStmt(River stmt);
    R visitDamStmt(Dam stmt);
    R visitCombineStmt(Combine stmt);
    R visitOutputStmt(Output stmt);
  }
  static class River extends Stmt {
    River(Token name) {
      this.name = name;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitRiverStmt(this);
    }

    final Token name;
  }
  static class Dam extends Stmt {
    Dam(Token name, Token from, Token to) {
      this.name = name;
      this.from = from;
      this.to = to;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitDamStmt(this);
    }

    final Token name;
    final Token from;
    final Token to;
  }
  static class Combine extends Stmt {
    Combine(Token name, List<Token> rivers) {
      this.name = name;
      this.rivers = rivers;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitCombineStmt(this);
    }

    final Token name;
    final List<Token> rivers;
  }
  static class Output extends Stmt {
    Output(Token name) {
      this.name = name;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitOutputStmt(this);
    }

    final Token name;
  }

  abstract <R> R accept(Visitor<R> visitor);
}
