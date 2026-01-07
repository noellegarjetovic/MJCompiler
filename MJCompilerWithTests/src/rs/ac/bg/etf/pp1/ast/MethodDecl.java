// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class MethodDecl implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private MethodSignature MethodSignature;
    private VarMD VarMD;
    private StatementMD StatementMD;

    public MethodDecl (MethodSignature MethodSignature, VarMD VarMD, StatementMD StatementMD) {
        this.MethodSignature=MethodSignature;
        if(MethodSignature!=null) MethodSignature.setParent(this);
        this.VarMD=VarMD;
        if(VarMD!=null) VarMD.setParent(this);
        this.StatementMD=StatementMD;
        if(StatementMD!=null) StatementMD.setParent(this);
    }

    public MethodSignature getMethodSignature() {
        return MethodSignature;
    }

    public void setMethodSignature(MethodSignature MethodSignature) {
        this.MethodSignature=MethodSignature;
    }

    public VarMD getVarMD() {
        return VarMD;
    }

    public void setVarMD(VarMD VarMD) {
        this.VarMD=VarMD;
    }

    public StatementMD getStatementMD() {
        return StatementMD;
    }

    public void setStatementMD(StatementMD StatementMD) {
        this.StatementMD=StatementMD;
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
        if(MethodSignature!=null) MethodSignature.accept(visitor);
        if(VarMD!=null) VarMD.accept(visitor);
        if(StatementMD!=null) StatementMD.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(MethodSignature!=null) MethodSignature.traverseTopDown(visitor);
        if(VarMD!=null) VarMD.traverseTopDown(visitor);
        if(StatementMD!=null) StatementMD.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(MethodSignature!=null) MethodSignature.traverseBottomUp(visitor);
        if(VarMD!=null) VarMD.traverseBottomUp(visitor);
        if(StatementMD!=null) StatementMD.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodDecl(\n");

        if(MethodSignature!=null)
            buffer.append(MethodSignature.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarMD!=null)
            buffer.append(VarMD.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(StatementMD!=null)
            buffer.append(StatementMD.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodDecl]");
        return buffer.toString();
    }
}
