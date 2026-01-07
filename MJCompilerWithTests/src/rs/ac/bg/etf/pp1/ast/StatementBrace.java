// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class StatementBrace extends Statement {

    private StatementMD StatementMD;

    public StatementBrace (StatementMD StatementMD) {
        this.StatementMD=StatementMD;
        if(StatementMD!=null) StatementMD.setParent(this);
    }

    public StatementMD getStatementMD() {
        return StatementMD;
    }

    public void setStatementMD(StatementMD StatementMD) {
        this.StatementMD=StatementMD;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(StatementMD!=null) StatementMD.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(StatementMD!=null) StatementMD.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(StatementMD!=null) StatementMD.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("StatementBrace(\n");

        if(StatementMD!=null)
            buffer.append(StatementMD.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [StatementBrace]");
        return buffer.toString();
    }
}
