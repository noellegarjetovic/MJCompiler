// generated with ast extension for cup
// version 0.8
// 16/11/2025 4:33:32


package rs.ac.bg.etf.pp1.ast;

public class InterfaceDecl implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    public rs.etf.pp1.symboltable.concepts.Struct struct = null;

    private InterfaceName InterfaceName;
    private MethodInterface MethodInterface;

    public InterfaceDecl (InterfaceName InterfaceName, MethodInterface MethodInterface) {
        this.InterfaceName=InterfaceName;
        if(InterfaceName!=null) InterfaceName.setParent(this);
        this.MethodInterface=MethodInterface;
        if(MethodInterface!=null) MethodInterface.setParent(this);
    }

    public InterfaceName getInterfaceName() {
        return InterfaceName;
    }

    public void setInterfaceName(InterfaceName InterfaceName) {
        this.InterfaceName=InterfaceName;
    }

    public MethodInterface getMethodInterface() {
        return MethodInterface;
    }

    public void setMethodInterface(MethodInterface MethodInterface) {
        this.MethodInterface=MethodInterface;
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
        if(InterfaceName!=null) InterfaceName.accept(visitor);
        if(MethodInterface!=null) MethodInterface.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(InterfaceName!=null) InterfaceName.traverseTopDown(visitor);
        if(MethodInterface!=null) MethodInterface.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(InterfaceName!=null) InterfaceName.traverseBottomUp(visitor);
        if(MethodInterface!=null) MethodInterface.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("InterfaceDecl(\n");

        if(InterfaceName!=null)
            buffer.append(InterfaceName.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(MethodInterface!=null)
            buffer.append(MethodInterface.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [InterfaceDecl]");
        return buffer.toString();
    }
}
