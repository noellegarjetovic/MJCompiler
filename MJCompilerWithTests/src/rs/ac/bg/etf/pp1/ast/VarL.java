// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class VarL implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private Type Type;
    private VarVAL VarVAL;
    private VarEndL VarEndL;

    public VarL (Type Type, VarVAL VarVAL, VarEndL VarEndL) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.VarVAL=VarVAL;
        if(VarVAL!=null) VarVAL.setParent(this);
        this.VarEndL=VarEndL;
        if(VarEndL!=null) VarEndL.setParent(this);
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
    }

    public VarVAL getVarVAL() {
        return VarVAL;
    }

    public void setVarVAL(VarVAL VarVAL) {
        this.VarVAL=VarVAL;
    }

    public VarEndL getVarEndL() {
        return VarEndL;
    }

    public void setVarEndL(VarEndL VarEndL) {
        this.VarEndL=VarEndL;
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
        if(Type!=null) Type.accept(visitor);
        if(VarVAL!=null) VarVAL.accept(visitor);
        if(VarEndL!=null) VarEndL.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Type!=null) Type.traverseTopDown(visitor);
        if(VarVAL!=null) VarVAL.traverseTopDown(visitor);
        if(VarEndL!=null) VarEndL.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Type!=null) Type.traverseBottomUp(visitor);
        if(VarVAL!=null) VarVAL.traverseBottomUp(visitor);
        if(VarEndL!=null) VarEndL.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarL(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarVAL!=null)
            buffer.append(VarVAL.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarEndL!=null)
            buffer.append(VarEndL.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarL]");
        return buffer.toString();
    }
}
