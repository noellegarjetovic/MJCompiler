// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class Var extends VarDecl {

    private VarG1 VarG1;
    private VarEnd VarEnd;

    public Var (VarG1 VarG1, VarEnd VarEnd) {
        this.VarG1=VarG1;
        if(VarG1!=null) VarG1.setParent(this);
        this.VarEnd=VarEnd;
        if(VarEnd!=null) VarEnd.setParent(this);
    }

    public VarG1 getVarG1() {
        return VarG1;
    }

    public void setVarG1(VarG1 VarG1) {
        this.VarG1=VarG1;
    }

    public VarEnd getVarEnd() {
        return VarEnd;
    }

    public void setVarEnd(VarEnd VarEnd) {
        this.VarEnd=VarEnd;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarG1!=null) VarG1.accept(visitor);
        if(VarEnd!=null) VarEnd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarG1!=null) VarG1.traverseTopDown(visitor);
        if(VarEnd!=null) VarEnd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarG1!=null) VarG1.traverseBottomUp(visitor);
        if(VarEnd!=null) VarEnd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Var(\n");

        if(VarG1!=null)
            buffer.append(VarG1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarEnd!=null)
            buffer.append(VarEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Var]");
        return buffer.toString();
    }
}
