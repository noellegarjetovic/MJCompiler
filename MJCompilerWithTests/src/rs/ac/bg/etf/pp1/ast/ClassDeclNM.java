// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ClassDeclNM extends ClassDecl {

    private ClassName ClassName;
    private VarMD VarMD;
    private CloseBrace CloseBrace;

    public ClassDeclNM (ClassName ClassName, VarMD VarMD, CloseBrace CloseBrace) {
        this.ClassName=ClassName;
        if(ClassName!=null) ClassName.setParent(this);
        this.VarMD=VarMD;
        if(VarMD!=null) VarMD.setParent(this);
        this.CloseBrace=CloseBrace;
        if(CloseBrace!=null) CloseBrace.setParent(this);
    }

    public ClassName getClassName() {
        return ClassName;
    }

    public void setClassName(ClassName ClassName) {
        this.ClassName=ClassName;
    }

    public VarMD getVarMD() {
        return VarMD;
    }

    public void setVarMD(VarMD VarMD) {
        this.VarMD=VarMD;
    }

    public CloseBrace getCloseBrace() {
        return CloseBrace;
    }

    public void setCloseBrace(CloseBrace CloseBrace) {
        this.CloseBrace=CloseBrace;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ClassName!=null) ClassName.accept(visitor);
        if(VarMD!=null) VarMD.accept(visitor);
        if(CloseBrace!=null) CloseBrace.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ClassName!=null) ClassName.traverseTopDown(visitor);
        if(VarMD!=null) VarMD.traverseTopDown(visitor);
        if(CloseBrace!=null) CloseBrace.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ClassName!=null) ClassName.traverseBottomUp(visitor);
        if(VarMD!=null) VarMD.traverseBottomUp(visitor);
        if(CloseBrace!=null) CloseBrace.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ClassDeclNM(\n");

        if(ClassName!=null)
            buffer.append(ClassName.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarMD!=null)
            buffer.append(VarMD.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CloseBrace!=null)
            buffer.append(CloseBrace.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ClassDeclNM]");
        return buffer.toString();
    }
}
