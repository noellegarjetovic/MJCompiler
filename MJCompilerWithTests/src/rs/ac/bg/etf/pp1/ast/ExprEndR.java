// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ExprEndR extends ExprEnd {

    private ExprEnd ExprEnd;
    private Expr Expr;

    public ExprEndR (ExprEnd ExprEnd, Expr Expr) {
        this.ExprEnd=ExprEnd;
        if(ExprEnd!=null) ExprEnd.setParent(this);
        this.Expr=Expr;
        if(Expr!=null) Expr.setParent(this);
    }

    public ExprEnd getExprEnd() {
        return ExprEnd;
    }

    public void setExprEnd(ExprEnd ExprEnd) {
        this.ExprEnd=ExprEnd;
    }

    public Expr getExpr() {
        return Expr;
    }

    public void setExpr(Expr Expr) {
        this.Expr=Expr;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ExprEnd!=null) ExprEnd.accept(visitor);
        if(Expr!=null) Expr.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ExprEnd!=null) ExprEnd.traverseTopDown(visitor);
        if(Expr!=null) Expr.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ExprEnd!=null) ExprEnd.traverseBottomUp(visitor);
        if(Expr!=null) Expr.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ExprEndR(\n");

        if(ExprEnd!=null)
            buffer.append(ExprEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Expr!=null)
            buffer.append(Expr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ExprEndR]");
        return buffer.toString();
    }
}
