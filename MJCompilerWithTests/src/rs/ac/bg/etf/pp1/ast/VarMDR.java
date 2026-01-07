// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class VarMDR extends VarMD {

    private VarMD VarMD;
    private VarL VarL;

    public VarMDR (VarMD VarMD, VarL VarL) {
        this.VarMD=VarMD;
        if(VarMD!=null) VarMD.setParent(this);
        this.VarL=VarL;
        if(VarL!=null) VarL.setParent(this);
    }

    public VarMD getVarMD() {
        return VarMD;
    }

    public void setVarMD(VarMD VarMD) {
        this.VarMD=VarMD;
    }

    public VarL getVarL() {
        return VarL;
    }

    public void setVarL(VarL VarL) {
        this.VarL=VarL;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarMD!=null) VarMD.accept(visitor);
        if(VarL!=null) VarL.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarMD!=null) VarMD.traverseTopDown(visitor);
        if(VarL!=null) VarL.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarMD!=null) VarMD.traverseBottomUp(visitor);
        if(VarL!=null) VarL.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarMDR(\n");

        if(VarMD!=null)
            buffer.append(VarMD.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarL!=null)
            buffer.append(VarL.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarMDR]");
        return buffer.toString();
    }
}
