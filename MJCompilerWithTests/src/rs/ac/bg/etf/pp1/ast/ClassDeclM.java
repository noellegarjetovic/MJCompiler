// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class ClassDeclM extends ClassDecl {

    private ClassName ClassName;
    private VarMD VarMD;
    private Openbrace Openbrace;
    private MethodDeclList MethodDeclList;

    public ClassDeclM (ClassName ClassName, VarMD VarMD, Openbrace Openbrace, MethodDeclList MethodDeclList) {
        this.ClassName=ClassName;
        if(ClassName!=null) ClassName.setParent(this);
        this.VarMD=VarMD;
        if(VarMD!=null) VarMD.setParent(this);
        this.Openbrace=Openbrace;
        if(Openbrace!=null) Openbrace.setParent(this);
        this.MethodDeclList=MethodDeclList;
        if(MethodDeclList!=null) MethodDeclList.setParent(this);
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

    public Openbrace getOpenbrace() {
        return Openbrace;
    }

    public void setOpenbrace(Openbrace Openbrace) {
        this.Openbrace=Openbrace;
    }

    public MethodDeclList getMethodDeclList() {
        return MethodDeclList;
    }

    public void setMethodDeclList(MethodDeclList MethodDeclList) {
        this.MethodDeclList=MethodDeclList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ClassName!=null) ClassName.accept(visitor);
        if(VarMD!=null) VarMD.accept(visitor);
        if(Openbrace!=null) Openbrace.accept(visitor);
        if(MethodDeclList!=null) MethodDeclList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ClassName!=null) ClassName.traverseTopDown(visitor);
        if(VarMD!=null) VarMD.traverseTopDown(visitor);
        if(Openbrace!=null) Openbrace.traverseTopDown(visitor);
        if(MethodDeclList!=null) MethodDeclList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ClassName!=null) ClassName.traverseBottomUp(visitor);
        if(VarMD!=null) VarMD.traverseBottomUp(visitor);
        if(Openbrace!=null) Openbrace.traverseBottomUp(visitor);
        if(MethodDeclList!=null) MethodDeclList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ClassDeclM(\n");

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

        if(Openbrace!=null)
            buffer.append(Openbrace.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(MethodDeclList!=null)
            buffer.append(MethodDeclList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ClassDeclM]");
        return buffer.toString();
    }
}
