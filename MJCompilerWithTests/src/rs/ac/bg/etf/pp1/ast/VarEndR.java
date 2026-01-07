// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class VarEndR extends VarEnd {

    private VarEnd VarEnd;
    private VarVAG VarVAG;

    public VarEndR (VarEnd VarEnd, VarVAG VarVAG) {
        this.VarEnd=VarEnd;
        if(VarEnd!=null) VarEnd.setParent(this);
        this.VarVAG=VarVAG;
        if(VarVAG!=null) VarVAG.setParent(this);
    }

    public VarEnd getVarEnd() {
        return VarEnd;
    }

    public void setVarEnd(VarEnd VarEnd) {
        this.VarEnd=VarEnd;
    }

    public VarVAG getVarVAG() {
        return VarVAG;
    }

    public void setVarVAG(VarVAG VarVAG) {
        this.VarVAG=VarVAG;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarEnd!=null) VarEnd.accept(visitor);
        if(VarVAG!=null) VarVAG.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarEnd!=null) VarEnd.traverseTopDown(visitor);
        if(VarVAG!=null) VarVAG.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarEnd!=null) VarEnd.traverseBottomUp(visitor);
        if(VarVAG!=null) VarVAG.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarEndR(\n");

        if(VarEnd!=null)
            buffer.append(VarEnd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarVAG!=null)
            buffer.append(VarVAG.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarEndR]");
        return buffer.toString();
    }
}
