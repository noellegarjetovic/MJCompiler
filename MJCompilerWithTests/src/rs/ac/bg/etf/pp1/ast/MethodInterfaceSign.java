// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class MethodInterfaceSign extends MethodInterface {

    private MethodInterface MethodInterface;
    private MethodSignature MethodSignature;
    private CloseScope CloseScope;

    public MethodInterfaceSign (MethodInterface MethodInterface, MethodSignature MethodSignature, CloseScope CloseScope) {
        this.MethodInterface=MethodInterface;
        if(MethodInterface!=null) MethodInterface.setParent(this);
        this.MethodSignature=MethodSignature;
        if(MethodSignature!=null) MethodSignature.setParent(this);
        this.CloseScope=CloseScope;
        if(CloseScope!=null) CloseScope.setParent(this);
    }

    public MethodInterface getMethodInterface() {
        return MethodInterface;
    }

    public void setMethodInterface(MethodInterface MethodInterface) {
        this.MethodInterface=MethodInterface;
    }

    public MethodSignature getMethodSignature() {
        return MethodSignature;
    }

    public void setMethodSignature(MethodSignature MethodSignature) {
        this.MethodSignature=MethodSignature;
    }

    public CloseScope getCloseScope() {
        return CloseScope;
    }

    public void setCloseScope(CloseScope CloseScope) {
        this.CloseScope=CloseScope;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(MethodInterface!=null) MethodInterface.accept(visitor);
        if(MethodSignature!=null) MethodSignature.accept(visitor);
        if(CloseScope!=null) CloseScope.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(MethodInterface!=null) MethodInterface.traverseTopDown(visitor);
        if(MethodSignature!=null) MethodSignature.traverseTopDown(visitor);
        if(CloseScope!=null) CloseScope.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(MethodInterface!=null) MethodInterface.traverseBottomUp(visitor);
        if(MethodSignature!=null) MethodSignature.traverseBottomUp(visitor);
        if(CloseScope!=null) CloseScope.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodInterfaceSign(\n");

        if(MethodInterface!=null)
            buffer.append(MethodInterface.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(MethodSignature!=null)
            buffer.append(MethodSignature.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CloseScope!=null)
            buffer.append(CloseScope.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodInterfaceSign]");
        return buffer.toString();
    }
}
