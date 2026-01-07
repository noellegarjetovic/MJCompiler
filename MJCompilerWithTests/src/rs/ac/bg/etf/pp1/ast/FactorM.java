// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class FactorM extends Factor {

    private FactorU FactorU;

    public FactorM (FactorU FactorU) {
        this.FactorU=FactorU;
        if(FactorU!=null) FactorU.setParent(this);
    }

    public FactorU getFactorU() {
        return FactorU;
    }

    public void setFactorU(FactorU FactorU) {
        this.FactorU=FactorU;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(FactorU!=null) FactorU.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(FactorU!=null) FactorU.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(FactorU!=null) FactorU.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("FactorM(\n");

        if(FactorU!=null)
            buffer.append(FactorU.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [FactorM]");
        return buffer.toString();
    }
}
