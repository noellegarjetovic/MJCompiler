// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class CondTermEndR extends CondTermEnd {

    private CondTermEnd CondTermEnd;
    private CondFact CondFact;

    public CondTermEndR (CondTermEnd CondTermEnd, CondFact CondFact) {
        this.CondTermEnd=CondTermEnd;
        if(CondTermEnd!=null) CondTermEnd.setParent(this);
        this.CondFact=CondFact;
        if(CondFact!=null) CondFact.setParent(this);
    }

    public CondTermEnd getCondTermEnd() {
        return CondTermEnd;
    }

    public void setCondTermEnd(CondTermEnd CondTermEnd) {
        this.CondTermEnd=CondTermEnd;
    }

    public CondFact getCondFact() {
        return CondFact;
    }

    public void setCondFact(CondFact CondFact) {
        this.CondFact=CondFact;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(CondTermEnd!=null) CondTermEnd.accept(visitor);
        if(CondFact!=null) CondFact.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(CondTermEnd!=null) CondTermEnd.traverseTopDown(visitor);
        if(CondFact!=null) CondFact.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(CondTermEnd!=null) CondTermEnd.traverseBottomUp(visitor);
        if(CondFact!=null) CondFact.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("CondTermEndR(\n");

        if(CondTermEnd!=null)
            buffer.append(CondTermEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CondFact!=null)
            buffer.append(CondFact.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [CondTermEndR]");
        return buffer.toString();
    }
}
