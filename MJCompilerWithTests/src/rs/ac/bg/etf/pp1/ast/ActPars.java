// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ActPars implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private ExprF ExprF;
    private ExprEnd ExprEnd;

    public ActPars (ExprF ExprF, ExprEnd ExprEnd) {
        this.ExprF=ExprF;
        if(ExprF!=null) ExprF.setParent(this);
        this.ExprEnd=ExprEnd;
        if(ExprEnd!=null) ExprEnd.setParent(this);
    }

    public ExprF getExprF() {
        return ExprF;
    }

    public void setExprF(ExprF ExprF) {
        this.ExprF=ExprF;
    }

    public ExprEnd getExprEnd() {
        return ExprEnd;
    }

    public void setExprEnd(ExprEnd ExprEnd) {
        this.ExprEnd=ExprEnd;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ExprF!=null) ExprF.accept(visitor);
        if(ExprEnd!=null) ExprEnd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ExprF!=null) ExprF.traverseTopDown(visitor);
        if(ExprEnd!=null) ExprEnd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ExprF!=null) ExprF.traverseBottomUp(visitor);
        if(ExprEnd!=null) ExprEnd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ActPars(\n");

        if(ExprF!=null)
            buffer.append(ExprF.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ExprEnd!=null)
            buffer.append(ExprEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ActPars]");
        return buffer.toString();
    }
}
