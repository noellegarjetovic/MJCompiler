// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ConEndR extends ConEnd {

    private ConEnd ConEnd;
    private String I2;
    private NumCharBool NumCharBool;

    public ConEndR (ConEnd ConEnd, String I2, NumCharBool NumCharBool) {
        this.ConEnd=ConEnd;
        if(ConEnd!=null) ConEnd.setParent(this);
        this.I2=I2;
        this.NumCharBool=NumCharBool;
        if(NumCharBool!=null) NumCharBool.setParent(this);
    }

    public ConEnd getConEnd() {
        return ConEnd;
    }

    public void setConEnd(ConEnd ConEnd) {
        this.ConEnd=ConEnd;
    }

    public String getI2() {
        return I2;
    }

    public void setI2(String I2) {
        this.I2=I2;
    }

    public NumCharBool getNumCharBool() {
        return NumCharBool;
    }

    public void setNumCharBool(NumCharBool NumCharBool) {
        this.NumCharBool=NumCharBool;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ConEnd!=null) ConEnd.accept(visitor);
        if(NumCharBool!=null) NumCharBool.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ConEnd!=null) ConEnd.traverseTopDown(visitor);
        if(NumCharBool!=null) NumCharBool.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ConEnd!=null) ConEnd.traverseBottomUp(visitor);
        if(NumCharBool!=null) NumCharBool.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ConEndR(\n");

        if(ConEnd!=null)
            buffer.append(ConEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(" "+tab+I2);
        buffer.append("\n");

        if(NumCharBool!=null)
            buffer.append(NumCharBool.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ConEndR]");
        return buffer.toString();
    }
}
