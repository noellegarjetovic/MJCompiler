package rs.ac.bg.etf.pp1;

import rs.ac.bg.etf.pp1.ast.*;
import rs.ac.bg.etf.pp1.ast.VisitorAdaptor;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

import java.util.List;
import java.util.ArrayList;
import java.util.Stack;
import java.util.HashMap;
import java.util.Map;

public class CodeGenerator extends VisitorAdaptor {
	private int startt=-1;
	private int mainPc;
	private Stack<Obj> functionNodes = new Stack<Obj>(); 
	private Struct setType=Tab.find("set").getType();
	private Map<String, Integer> classTVFAddresses = new HashMap<String, Integer>();
    private List<Obj> virtualMethods = new ArrayList<>();
    private int nV = SemanticAnalyzer.nVars;
	private List<Obj> classNodes = new ArrayList<>();
	private int userCodeStartPC;
	public int getUserCodeAdr() {
		return this.userCodeStartPC;
	}
    


private void createTVF() {
	int addr=nV;
    for(Obj classNode : classNodes) {
        classTVFAddresses.put(classNode.getName(),addr);
        for (Obj member : classNode.getType().getMembers()) {
            if(member.getKind() == Obj.Meth) {
                
                
                for(int i = 0; i < member.getName().length(); i++) {
                    Code.loadConst(member.getName().charAt(i));
                    Code.put(Code.putstatic);
                    Code.put2(addr);
                    addr++;
                }
                
                
                Code.loadConst(-1);
                Code.put(Code.putstatic);
                Code.put2(addr);
                addr++;
                
                
                Code.loadConst(member.getAdr());
                Code.put(Code.putstatic);
                Code.put2(addr);
                addr++;
            }
        }
        
        
        Code.loadConst(-2);
        Code.put(Code.putstatic);
        Code.put2(addr);
        addr++;
    }
    SemanticAnalyzer.nVars=addr;
}
    private boolean isVirtualMethod(Obj method) {
        return virtualMethods.contains(method);
    }
    
	public int getMainPc() {
		return this.mainPc;
	}
	
	
	@Override 
	public void visit(ProgramName program) {
		Obj len=Tab.find("len");
		len.setAdr(Code.pc);
		len();
		Obj add=Tab.find("add");
		add.setAdr(Code.pc);
		add();
		Obj addAll=Tab.find("addAll");
		addAll.setAdr(Code.pc);
		addAll();
		
		userCodeStartPC=Code.pc;
		
		
	}
	
	
	
	
	@Override
	public void visit(Program program) {
		System.out.println("Ukupno generisanih bajtova: " + Code.pc);
		for(Obj meth: virtualMethods) {
			System.out.println(meth.getName());
		}
	}
	
	@Override
	public void visit(MethodSignatureV metSign) {
		metSign.obj.setAdr(Code.pc);
		if(metSign.getI1().equalsIgnoreCase("main")) {
			this.mainPc=Code.pc;
			startt=Code.pc;
		}
		if (currentClass != null || currentInterface!=null) {
	        virtualMethods.add(metSign.obj);
	    }
		Code.put(Code.enter);
		Code.put(metSign.obj.getLevel());
		Code.put(metSign.obj.getLocalSymbols().size());
		if (startt!=-1) createTVF();
	}
	@Override
	public void visit(MethodSignatureT metSign) {
		metSign.obj.setAdr(Code.pc);
		if (currentClass != null || currentInterface!=null) {
	        virtualMethods.add(metSign.obj);
	    }
		Code.put(Code.enter);
		Code.put(metSign.obj.getLevel());
		Code.put(metSign.obj.getLocalSymbols().size());
		if (startt!=-1) createTVF();
	}
	
	
	
	private void add() {
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		Code.put(Code.load_n);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.loadConst(0);
		int check=Code.pc;
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup2);
		Code.putFalseJump(Code.ge, 0);
		int patchLoop=Code.pc-2;
		Code.put(Code.load_n);
		Code.put(Code.dup2);
		Code.put(Code.pop);
		Code.put(Code.aload);
		Code.put(Code.load_1);
		Code.putFalseJump(Code.eq, check);
		int end=Code.pc;
		Code.put(Code.pop);
		Code.put(Code.pop);
		int ret=Code.pc;
		Code.put(Code.exit);
		Code.put(Code.return_);
		Code.fixup(patchLoop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		//provera je l ima mesta u setu?
		/*Code.put(Code.load_n);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.putFalseJump(Code.ne, ret);*/
		Code.put(Code.load_n);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.load_n);
		Code.put(Code.dup2);
		Code.put(Code.pop);
		Code.put(Code.load_1);
		Code.put(Code.astore);
		Code.put(Code.load_n);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.loadConst(0);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.astore);
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	private void addAll() {
		Obj add=Tab.find("add");
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		Code.put(Code.load_1);
		Code.put(Code.arraylength);
		Code.loadConst(-1);
		int check=Code.pc;
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup2);
		Code.putFalseJump(Code.gt, 0);
		int patchLoop=Code.pc-2;
		Code.put(Code.load_n);
		Code.put(Code.dup2);
		Code.put(Code.pop);
		Code.put(Code.load_1);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.aload);
		Code.put(Code.call);
		Code.put2(-(Code.pc-add.getAdr()-1));
		Code.putJump(check);
		Code.fixup(patchLoop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
	}

	private void len() {
		Code.put(Code.enter);
		Code.put(1);
		Code.put(1);
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
	}

	@Override
	public void visit(MethodDecl metDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(StatementReturn metDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	@Override
	public void visit(StatementReturnExpr metDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(StatementPrint1 print) {
		Code.loadConst(0);
		if(print.getExpr().struct.equals(setType)) {
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.loadConst(0);
			int check=Code.pc;
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup2);
			Code.putFalseJump(Code.ge, 0);
			int patchLoop=Code.pc-2;
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.aload);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.put(Code.print);
			Code.loadConst(32);
			Code.loadConst(0);
			Code.put(Code.bprint);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.putJump(check);
			Code.fixup(patchLoop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
		}else {
			if(print.getExpr().struct.equals(Tab.charType)) Code.put(Code.bprint);
			else
				Code.put(Code.print);
		}
	}
	@Override
	public void visit(StatementPrint2 print) {
		Code.loadConst(print.getN2());
		if(print.getExpr().struct.equals(setType)) {
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.loadConst(0);
			int check=Code.pc;
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup2);
			Code.putFalseJump(Code.ge, 0);
			int patchLoop=Code.pc-2;
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.aload);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.put(Code.print);
			Code.loadConst(32);
			Code.loadConst(0);
			Code.put(Code.bprint);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.putJump(check);
			Code.fixup(patchLoop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
		}else {
			if(print.getExpr().struct.equals(Tab.charType)) Code.put(Code.bprint);
			else
				Code.put(Code.print);
		}
		
	}
	
	@Override
	public void visit(FactorNum factor) {
		Code.loadConst(factor.getN1());
	}
	@Override
	public void visit(FactorM factor) {
		Code.put(Code.neg);
	}
	@Override
	public void visit(FactorChar factor) {
		Code.loadConst(factor.getC1());
	}
	@Override
	public void visit(FactorBool factor) {
		Code.loadConst(factor.getB1());
		
	}
	@Override
	public void visit(FactorDes factor) {
		Code.load(factor.getDesignator().obj);
	}
	
	@Override
	public void visit(FactorNew factor) {
		if(!factor.getType().struct.equals(setType)) {
			Code.put(Code.newarray);
			if(factor.getType().struct.equals(Tab.charType)) {
				Code.put(0);
			}else {
				Code.put(1);
			}
		}else {
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.newarray);
			Code.put(1);
		}
	}
	
	@Override
	public void visit(FunctionName func) {
		functionNodes.push(func.obj);
		if(isVirtualMethod(func.obj)) {
			Code.put(Code.dup);
		}
	}
	
	@Override
	public void visit(FactorMeth factor) {
		if(factor.getFunctionName().obj.getName()!="ord" && factor.getFunctionName().obj.getName()!="chr") {
			if(virtualMethods.contains(factor.getFunctionName().obj)) {
			
				Code.put(Code.getfield);
				Code.put2(0);
				Code.put(Code.invokevirtual);
				for(char c:factor.getFunctionName().obj.getName().toCharArray()) {
					Code.put4(c);
				}
				Code.put4(-1);
			}else {
				Code.put(Code.call);
				Code.put2(factor.getFunctionName().obj.getAdr()-Code.pc+1);
			}
			functionNodes.pop();
		}
	}
	
	@Override
	public void visit(FirstActPars actPars) {
		if(isVirtualMethod(functionNodes.peek())) {
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
		}
	}
	@Override
	public void visit(ExprEndR actPars) {
		if(isVirtualMethod(functionNodes.peek())) {
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
		}
	}
	
	@Override
	public void visit(DesignatorStMeth desSt) {
	    if(!desSt.getFunctionName().obj.getName().equals("ord") && !desSt.getFunctionName().obj.getName().equals("chr")) {
	        
	        if (virtualMethods.contains(desSt.getFunctionName().obj)) {
	        	
	            Code.put(Code.getfield); //tvf
	            Code.put2(0); 
	            
	            Code.put(Code.invokevirtual);
	            
	            
	            for(char c : desSt.getFunctionName().obj.getName().toCharArray()) {
	                Code.put4(c);
	            }
	            Code.put4(-1); 
	            
	        	if(desSt.getFunctionName().obj.getType()!=Tab.noType) Code.put(Code.pop);
	        }
        	else {
        		Code.put(Code.call); 
        		Code.put2(desSt.getFunctionName().obj.getAdr()-Code.pc+1);
        		if(desSt.getFunctionName().obj.getType() != Tab.noType) {
    				Code.put(Code.pop);
    			}
        	}
        	functionNodes.pop();
	        }
	    }
	
	@Override
	public void visit(AddopTermR term) {
		if(term.getAddop() instanceof AddopP) {
			Code.put(Code.add);
		}else {
			Code.put(Code.sub);
		}
	}
	
	@Override
	public void visit(MulopFactorR factor) {
		if(factor.getMulop() instanceof MulopMul) {
			Code.put(Code.mul);
		}else { if(factor.getMulop() instanceof MulopD){
			Code.put(Code.div);
		}else {
			Code.put(Code.rem);
		}
		}
	}
	
	@Override
	public void visit(DesignatorAN desName) {
		if (desName.obj.getKind() == Obj.Fld){
            Code.put(Code.load_n);
        }
		Code.load(desName.obj);
	}
	
	
	
	
	
	@Override
	public void visit(DesignatorStAAE desSt) {
		Code.store(desSt.getDesignator().obj);
	}
	
	
	
	@Override
	public void visit(DesignatorStInc desSt) {
		if(desSt.getDesignator().obj.getKind()==Obj.Elem) {
			Code.put(Code.dup2);
		}else if(desSt.getDesignator().obj.getKind()==Obj.Fld) {
			Code.put(Code.dup);
		}
		Code.load(desSt.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(desSt.getDesignator().obj);
	}
	
	
	
	@Override
	public void visit(DesignatorStDec desSt) {
		if(desSt.getDesignator().obj.getKind()==Obj.Elem) {
			Code.put(Code.dup2);
		}else if(desSt.getDesignator().obj.getKind()==Obj.Elem) {
			Code.put(Code.dup);
		}
		Code.load(desSt.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(desSt.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStD desSt) {
		if(desSt.getSetop() instanceof SetopU) {
			Obj addAll=Tab.find("addAll");
			Code.load(desSt.getDesignator().obj);
			Code.put(Code.dup);
			Code.load(desSt.getDesignator1().obj);
			Code.putFalseJump(Code.ne, 0);
			int patch1=Code.pc-2;
			Code.put(Code.dup);
			Code.load(desSt.getDesignator2().obj);
			Code.putFalseJump(Code.ne, 0);
			int patch2=Code.pc-2;
			Code.loadConst(0);
			Code.loadConst(0);
			Code.put(Code.astore);
			Code.fixup(patch1);
			Code.fixup(patch2);
			Code.load(desSt.getDesignator().obj);
			Code.load(desSt.getDesignator1().obj);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.call);
			Code.put2(-(Code.pc-addAll.getAdr()-1));
			Code.load(desSt.getDesignator().obj);
			Code.load(desSt.getDesignator2().obj);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.call);
			Code.put2(-(Code.pc-addAll.getAdr()-1));
		}
	}
	
	@Override
	public void visit(StatementRead st) {
		if(st.getDesignator().obj.getType().equals(Tab.charType)) {
			Code.put(Code.bread);
		}else {
			Code.put(Code.read);
		}
		Code.store(st.getDesignator().obj);
	}
	
	private Stack<Integer> skipCondFact=new Stack<>();
	private Stack<Integer> thenCondTerm=new Stack<>();
	private Stack<Integer> elseCondition=new Stack<>();
	private Stack<Integer> skipElse=new Stack<>();
	
	@Override
	public void visit(CondFactE cond) {
		Code.loadConst(1);
		Code.putFalseJump(Code.eq, 0);
		skipCondFact.push(Code.pc-2);
		
	}
	
	@Override
	public void visit(CondFactR cond) {
		if(cond.getRelop() instanceof RelopEQ) {
			Code.putFalseJump(Code.eq, 0);
		}else if(cond.getRelop() instanceof RelopNE) {
			Code.putFalseJump(Code.ne, 0);
		}else if(cond.getRelop() instanceof RelopGT) {
			Code.putFalseJump(Code.gt, 0);
		}else if(cond.getRelop() instanceof RelopGE) {
			Code.putFalseJump(Code.ge, 0);
		}else if(cond.getRelop() instanceof RelopLT) {
			Code.putFalseJump(Code.lt, 0);
		}else if(cond.getRelop() instanceof RelopLE) {
			Code.putFalseJump(Code.le, 0);
		}
		skipCondFact.push(Code.pc-2);
	}
	
	@Override
	public void visit(CondTerm cond) {
		Code.putJump(0);
		thenCondTerm.push(Code.pc-2);
		
		while(!skipCondFact.empty()) {
			Code.fixup(skipCondFact.pop());
		}//ako nije tacan CondTerm (tj neki od CondFact nije bio okej) mi cemo da iskocimo iz daljeg proveravanja jer je u pitanju AND
		//vraticemo se ovde, jer odavde krece sledeci condTerm
	}
	
	@Override
	public void visit(Condition cond) {
		Code.putJump(0);
		elseCondition.push(Code.pc-2);
		
		//bar jedan or je tacan
		while(!thenCondTerm.empty()) {
			Code.fixup(thenCondTerm.pop());
		}//ako nije tacan CondTerm (tj neki od CondFact nije bio okej) mi cemo da iskocimo iz daljeg proveravanja jer je u pitanju AND
		//vraticemo se ovde, jer odavde krece sledeci condTerm
	}
	
	@Override
	public void visit(ElseStE els) {
		Code.fixup(elseCondition.pop());
	}
	
	@Override
	public void visit(Else els) {
		Code.putJump(0);
		skipElse.push(Code.pc-2);
		Code.fixup(elseCondition.pop());
	}
	
	@Override
	public void visit(ElseStR els) {
		Code.fixup(skipElse.pop());
	}
	
	
	private Stack<Integer> doBegin=new Stack<>();
	private Stack<List<Integer>> breaks=new Stack<>();
	private Stack<List<Integer>> continues=new Stack<>();
	private Obj currentInterface;
	private Obj currentClass;
	private Struct parentClass;
	
	@Override
	public void visit(DoSt doS) {
		doBegin.push(Code.pc);
		breaks.push(new ArrayList<Integer>());
		continues.push(new ArrayList<Integer>());
	}
	
	@Override
	public void visit(StatementDoWhileCon doS) {
		Code.putJump(doBegin.pop());//ovde su one koje su mi u ifu isle u then (to bi bile skipElse)
		Code.fixup(elseCondition.pop());
		
		while(!breaks.peek().isEmpty()) {
			Code.fixup(breaks.peek().remove(0));
		}
		breaks.pop();
	}
	
	@Override
	public void visit(StatementBreak brk) {
		Code.putJump(0);
		breaks.peek().add(Code.pc-2);
	}
	
	@Override
	public void visit(StatementContinue con) {
		Code.putJump(0);
		continues.peek().add(Code.pc-2);
	}
	
	@Override
	public void visit(While whil) {
		while(!continues.peek().isEmpty()) {
			Code.fixup(continues.peek().remove(0));
		}
		continues.pop();
	}
	
	@Override
	public void visit(SemiColon dowhile) {
		Code.putJump(doBegin.peek());
		if(!elseCondition.isEmpty()) Code.fixup(elseCondition.pop());
		ArrayList<Integer> breakAddresses = (ArrayList<Integer>)(breaks.pop());
        while (!breakAddresses.isEmpty()){
            Code.fixup(breakAddresses.remove(0));
        }
	}
	
	
	
	
	@Override
	public void visit(Expr2 expr) {
		int adr=expr.getDesignator().obj.getAdr();
		Obj arr=expr.getDesignator1().obj;
		Code.loadConst(0);
		Code.loadConst(-1);
		int check=Code.pc;
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup);
		Code.load(arr);
		Code.put(Code.arraylength);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.putFalseJump(Code.gt, 0);
		int patch=Code.pc-2;
		Code.load(arr);
		Code.put(Code.dup2);
		Code.put(Code.pop);
		Code.put(Code.aload);
		Code.put(Code.call);
		Code.put2(-(Code.pc-adr-1));
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.add);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.putJump(check);
		Code.fixup(patch);
		Code.put(Code.pop);
	}
	
	
	@Override
    public void visit(DesignatorV des){
        if (des.obj.getKind() == Obj.Fld){
        	if(des.getParent() instanceof DesignatorStatement || des.getParent() instanceof FactorDes)
        		Code.put(Code.load_n + 0);
        }
    	if(virtualMethods.contains(des.obj)){
    		if(des.getParent() instanceof FunctionName) {
				Code.put(Code.load_n + 0);
			}
		}
		
    }
	

    @Override
    public void visit(DesignatorDot des) {
        Code.load(des.getDesignator().obj);
    }
    
    @Override
    public void visit(DesignatorOAN des) {
    	Code.load(des.getDesignator().obj);
    }
	
    
    @Override
    public void visit(FactorNewObject factor){
    	
    	String className = factor.getType().getTypeName();
        
        

        Code.put(Code.new_);
        Code.put2((factor.struct.getNumberOfFields() ) * 4);
        
        Code.put(Code.dup);
        if (classTVFAddresses.get(className) != null) {
            Code.loadConst(classTVFAddresses.get(className));
        } else {
        	
        	
            Code.loadConst(0);
        }
        Code.put(Code.putfield);
        Code.put2(0); //tvf
        
    }
    
    @Override
    public void visit(ClassName clas) {
    	currentClass=clas.obj;
    	classNodes.add(currentClass);
    }
    


    @Override
    public void visit(InterfaceDecl interfac){
        currentInterface=null;
    }
    
    @Override
    public void visit(InterfaceName interfac) {
    	currentInterface=interfac.obj;
    	classNodes.add(currentInterface);
    }

    @Override
    public void visit(Extends extend){
        parentClass=extend.struct;
    }

    @Override
    public void visit(ClassDeclNM clas) {
    	currentClass = null;
        
    }


    @Override
    public void visit(ClassDeclM clas){
        currentClass = null;

    }
    
    
   

}