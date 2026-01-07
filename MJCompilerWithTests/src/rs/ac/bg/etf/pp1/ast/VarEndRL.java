// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class VarEndRL extends VarEndL {

    private VarEndL VarEndL;
    private VarVAL VarVAL;

    public VarEndRL (VarEndL VarEndL, VarVAL VarVAL) {
        this.VarEndL=VarEndL;
        if(VarEndL!=null) VarEndL.setParent(this);
        this.VarVAL=VarVAL;
        if(VarVAL!=null) VarVAL.setParent(this);
    }

    public VarEndL getVarEndL() {
        return VarEndL;
    }

    public void setVarEndL(VarEndL VarEndL) {
        this.VarEndL=VarEndL;
    }

    public VarVAL getVarVAL() {
        return VarVAL;
    }

    public void setVarVAL(VarVAL VarVAL) {
        this.VarVAL=VarVAL;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarEndL!=null) VarEndL.accept(visitor);
        if(VarVAL!=null) VarVAL.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarEndL!=null) VarEndL.traverseTopDown(visitor);
        if(VarVAL!=null) VarVAL.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarEndL!=null) VarEndL.traverseBottomUp(visitor);
        if(VarVAL!=null) VarVAL.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarEndRL(\n");

        if(VarEndL!=null)
            buffer.append(VarEndL.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarVAL!=null)
            buffer.append(VarVAL.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarEndRL]");
        return buffer.toString();
    }
}
