// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ConC extends ConstDecl {

    private ConCC ConCC;
    private ConEnd ConEnd;

    public ConC (ConCC ConCC, ConEnd ConEnd) {
        this.ConCC=ConCC;
        if(ConCC!=null) ConCC.setParent(this);
        this.ConEnd=ConEnd;
        if(ConEnd!=null) ConEnd.setParent(this);
    }

    public ConCC getConCC() {
        return ConCC;
    }

    public void setConCC(ConCC ConCC) {
        this.ConCC=ConCC;
    }

    public ConEnd getConEnd() {
        return ConEnd;
    }

    public void setConEnd(ConEnd ConEnd) {
        this.ConEnd=ConEnd;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ConCC!=null) ConCC.accept(visitor);
        if(ConEnd!=null) ConEnd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ConCC!=null) ConCC.traverseTopDown(visitor);
        if(ConEnd!=null) ConEnd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ConCC!=null) ConCC.traverseBottomUp(visitor);
        if(ConEnd!=null) ConEnd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ConC(\n");

        if(ConCC!=null)
            buffer.append(ConCC.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConEnd!=null)
            buffer.append(ConEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ConC]");
        return buffer.toString();
    }
}
