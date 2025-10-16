import java.util.List;
import  java.util.stream.Collectors;

class StmtPrinter implements Stmt.Visitor<String> {

    @Override
    public String visitRiverStmt(Stmt.River stmt) {
        return "River: " + stmt.name.lexeme;
    }

    @Override
    public String visitDamStmt(Stmt.Dam stmt) {
        return "Dam: " + stmt.name.lexeme + " from " + stmt.from.lexeme + " to " + stmt.to.lexeme;
    }

    @Override
    public String visitCombineStmt(Stmt.Combine stmt) {
        String riversList = stmt.rivers.stream()
                                       .map(t -> t.lexeme)
                                       .collect(Collectors.joining(", "));
        return "Combine: " + stmt.name.lexeme + " with rivers [" + riversList + "]";
    }

    @Override
    public String visitOutputStmt(Stmt.Output stmt) {
        return "Output: " + stmt.name.lexeme;
    }

    // Helper to print a list of statements nicely
    public String printStatements(List<Stmt> statements) {
        return statements.stream()
                         .map(stmt -> stmt.accept(this))
                         .collect(Collectors.joining("\n"));
    }
}
