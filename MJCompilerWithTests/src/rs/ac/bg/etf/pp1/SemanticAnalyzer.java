package rs.ac.bg.etf.pp1;


import org.apache.log4j.Logger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;



public class SemanticAnalyzer extends VisitorAdaptor {
	
	private boolean errorDetected = false;
	private Obj currentProg;
	private int loopCnt;
	static List<Obj> classNodes = new ArrayList<>();
	Logger log = Logger.getLogger(getClass());
	private Struct currentType;
	private int constant;
	private Struct constantType;
	private Struct boolType=Tab.find("bool").getType();
	private Struct setType=Tab.find("set").getType();
	private Obj currentMethod;
	private List<Struct> actParsList = new ArrayList<>(); 
	private List<Obj> method=new ArrayList<>();
	static int nVars;
	private Obj mainMethod;
	private boolean hasReturn;
	private Struct currentClass;
	private Struct currentInterface;
	private Struct parentClass;
	private boolean classOrInterfaceFields;
	private int methodFormParsCnt;
	private Stack<List<Struct>> actParsSt=new Stack<List<Struct>>();
	private boolean classMethod;
	public static Map<String, Integer> classFieldOffsets = new HashMap<>();
    public static Map<String, Obj> methodAddresses = new HashMap<>();
	
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	public boolean passed() {
		return !errorDetected;
	}
	
	@Override
	public void visit(ProgramName programI) {
		currentProg = Tab.insert(Obj.Prog, programI.getI1(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Program program) {
		nVars=Tab.currentScope.getnVars();
		Tab.chainLocalSymbols(currentProg);
		Tab.closeScope();
		if(mainMethod==null || mainMethod.getLevel()>0) {
			report_error("Neadekvatna main metoda", program);
		}
		currentProg=null;
	}
	
	
	@Override
	public void visit(InterfaceDecl interfac) {
		interfac.struct=interfac.getInterfaceName().obj.getType();
		if(currentInterface!=Tab.noType) {
			Tab.chainLocalSymbols(currentInterface);
		}
		Tab.closeScope();
		currentInterface=null;
	}
	
	@Override
	public void visit(InterfaceName interfac) {
		Obj name=Tab.find(interfac.getI1());
		if(name!=Tab.noObj) {
			report_error("Vec postoji deklarisano ime interfejsa "+interfac.getI1(), interfac);
			currentInterface=Tab.noType;
			interfac.obj=Tab.noObj;
		}else {
			currentInterface=new Struct(Struct.Interface);
			interfac.obj=Tab.insert(Obj.Type, interfac.getI1(), currentInterface);
		}
		Tab.openScope();
		Tab.insert(Obj.Fld, "$tvf", Tab.intType);
	}
	
	@Override
	public void visit(ClassName clas) {
		Obj name=Tab.find(clas.getClassName());
		if(name!=Tab.noObj) {
			report_error("Vec postoji deklarisano ime klase "+clas.getClassName(), clas);
			currentClass=Tab.noType;
			parentClass=Tab.noType;
			clas.obj=Tab.noObj;
			Tab.openScope();
		}else {
			currentClass=new Struct(Struct.Class);
			
			
			parentClass=clas.getExtends().struct;
			if(parentClass.getKind()==Struct.Class) {
				currentClass.setElementType(parentClass);}
			else {
				currentClass.addImplementedInterface(parentClass);
			}
			
			Obj help=clas.obj=Tab.insert(Obj.Type, clas.getClassName(), currentClass);
			classNodes.add(help);
			Tab.openScope();
			Tab.insert(Obj.Fld, "$tvf", Tab.intType);
			 
		    for (Obj member : parentClass.getMembers()) {
		        if (member.getKind() == Obj.Fld && !"VTF_address".equals(member.getName())) {
		            Tab.insert(Obj.Fld, member.getName(), member.getType());
		        }
		    }
		    classOrInterfaceFields=true;
		}
		
	}
	
	@Override
	public void visit(ClassDeclM clas) {
	    clas.struct = currentClass;
	    if(currentClass != Tab.noType) {
	        Tab.chainLocalSymbols(currentClass);
	        
	        for (Struct iface : currentClass.getImplementedInterfaces()) {
	            for (Obj ifaceMethod : iface.getMembers()) {
	                if (ifaceMethod.getKind() == Obj.Meth && ifaceMethod.getFpPos() == 5) {
	                    Obj implementedMethod = null;
	                    
	                    for (Obj classMethod : currentClass.getMembers()) {
	                        if (classMethod.getKind() == Obj.Meth && 
	                            classMethod.getName().equals(ifaceMethod.getName())) {
	                            implementedMethod = classMethod;
	                            break;
	                        }
	                    }
	                    if (implementedMethod == null && currentClass.getElemType() != null) {
	                        for (Obj parentMethod : currentClass.getElemType().getMembers()) {
	                            if (parentMethod.getKind() == Obj.Meth && 
	                                parentMethod.getName().equals(ifaceMethod.getName())) {
	                                implementedMethod = parentMethod;
	                                break;
	                            }
	                        }
	                    }
	                    
	                    if (implementedMethod == null) {
	                        report_error("Klasa nije implementirala metodu '" + 
	                                   ifaceMethod.getName() + "' iz interfejsa", clas);
	                    } else if (implementedMethod.getFpPos() == 5) {
	                        report_error("Metoda '" + ifaceMethod.getName() + 
	                                   "' nije implementirana (samo deklaracija)", clas);
	                    } else {
	                        if (!areMethodsCompatible(implementedMethod, ifaceMethod)) {
	                            report_error("Metoda '" + ifaceMethod.getName() + 
	                                       "' nije kompatibilna sa interfejsom (pogrešan potpis)", clas);
	                        }
	                    }
	                }
	            }
	        }
	    }
	    Tab.closeScope();
	    currentClass = null;
	    parentClass = Tab.noType;
	}
	@Override
	public void visit(ClassDeclNM clas) {
	    clas.struct = currentClass;
	    if(currentClass != Tab.noType) {
	        Tab.chainLocalSymbols(currentClass);
	        
	        for (Struct iface : currentClass.getImplementedInterfaces()) {
	            for (Obj ifaceMethod : iface.getMembers()) {
	                if (ifaceMethod.getKind() == Obj.Meth && ifaceMethod.getFpPos() == 5) {
	                    Obj implementedMethod = null;
	                    
	                    for (Obj classMethod : currentClass.getMembers()) {
	                        if (classMethod.getKind() == Obj.Meth && 
	                            classMethod.getName().equals(ifaceMethod.getName())) {
	                            implementedMethod = classMethod;
	                            break;
	                        }
	                    }
	                    
	                    // Proveri i nasleđene metode iz parent klase
	                    if (implementedMethod == null && currentClass.getElemType() != null) {
	                        for (Obj parentMethod : currentClass.getElemType().getMembers()) {
	                            if (parentMethod.getKind() == Obj.Meth && 
	                                parentMethod.getName().equals(ifaceMethod.getName())) {
	                                implementedMethod = parentMethod;
	                                break;
	                            }
	                        }
	                    }
	                    
	                    if (implementedMethod == null) {
	                        report_error("Klasa nije implementirala metodu '" + 
	                                   ifaceMethod.getName() + "' iz interfejsa", clas);
	                    } else if (implementedMethod.getFpPos() == 5) {
	                        report_error("Metoda '" + ifaceMethod.getName() + 
	                                   "' nije implementirana (samo deklaracija)", clas);
	                    } else {
	                        // Metoda postoji i implementirana je, proveri kompatibilnost
	                        if (!areMethodsCompatible(implementedMethod, ifaceMethod)) {
	                            report_error("Metoda '" + ifaceMethod.getName() + 
	                                       "' nije kompatibilna sa interfejsom (pogrešan potpis)", clas);
	                        }
	                    }
	                }
	            }
	        }
	    }
	    Tab.closeScope();
	    currentClass = null;
	    parentClass = Tab.noType;
	}

	private boolean areMethodsCompatible(Obj classMethod, Obj ifaceMethod) {
	    if (classMethod.getType() == null && ifaceMethod.getType() == null) {
	        return true;
	    } else if (classMethod.getType() == null || ifaceMethod.getType() == null) {
	        return false;
	    } else if (classMethod.getType() == ifaceMethod.getType()) {
	        // Isti objekat - OK
	    } else if (classMethod.getType().getKind() == ifaceMethod.getType().getKind()) {
	        if (classMethod.getType().getKind() == Struct.Int || 
	            classMethod.getType().getKind() == Struct.Char || 
	            classMethod.getType().getKind() == Struct.Bool) {
	            // Primitivni tipovi istog kind-a - OK
	        } else if (!classMethod.getType().assignableTo(ifaceMethod.getType())) {
	            return false;
	        }
	    } else {
	        return false;
	    }
	    
	    int classParamCount = 0;
	    int ifaceParamCount = 0;
	    
	    for (Obj param : classMethod.getLocalSymbols()) {
	        if (!param.getName().equals("this")) {
	            classParamCount++;
	        }
	    }
	    
	    for (Obj param : ifaceMethod.getLocalSymbols()) {
	        if (!param.getName().equals("this")) {
	            ifaceParamCount++;
	        }
	    }
	    
	    if (classParamCount != ifaceParamCount) {
	        return false;
	    }
	    
	    List<Struct> classParamTypes = new ArrayList<>();
	    List<Struct> ifaceParamTypes = new ArrayList<>();
	    
	    for (Obj param : classMethod.getLocalSymbols()) {
	        if (!param.getName().equals("this")) {
	            classParamTypes.add(param.getType());
	        }
	    }
	    
	    for (Obj param : ifaceMethod.getLocalSymbols()) {
	        if (!param.getName().equals("this")) {
	            ifaceParamTypes.add(param.getType());
	        }
	    }
	    
	    for (int i = 0; i < classParamTypes.size(); i++) {
	        Struct classParam = classParamTypes.get(i);
	        Struct ifaceParam = ifaceParamTypes.get(i);
	        
	        if (classParam == null && ifaceParam == null) {
	            continue;
	        } else if (classParam == null || ifaceParam == null) {
	            return false;
	        } else if (classParam == ifaceParam) {
	            continue;
	        } else if (classParam.getKind() == ifaceParam.getKind()) {
	            if (classParam.getKind() == Struct.Int || 
	                classParam.getKind() == Struct.Char || 
	                classParam.getKind() == Struct.Bool) {
	                continue;
	            } else if (!classParam.assignableTo(ifaceParam)) {
	                return false;
	            }
	        } else {
	            return false;
	        }
	    }
	    
	    return true;
	}
	
	@Override
	public void visit(ExtendsT extend) {
		Obj extendObj=Tab.find(extend.getType().getTypeName());
		if(extendObj==Tab.noObj) {
			report_error("Klasa ili interfejs jos uvek nisu deklarisani: "+extend.getType().getTypeName(), extend);
			extend.struct=Tab.noType;
		}else {
			if(currentType.getKind()!=Struct.Class && extend.getType().struct.getKind()!=Struct.Interface) {
				report_error("Klasa se izvodi od tipa koji nije ni klasa ni interfejs: "+extend.getType().getTypeName(), extend);
				extend.struct=Tab.noType;
			}else {
				extend.struct=extendObj.getType();
				
			}
		}
	}
	
	@Override
	public void visit(ExtendsE extend) {
		extend.struct=Tab.noType;
	}
	
	@Override
	public void visit(ConCC conC) {
		Obj conO=Tab.find(conC.getI2());
		if(conO==Tab.noObj) {
			if(constantType.assignableTo(currentType)) {
				conO=Tab.insert(Obj.Con, conC.getI2(), currentType);
				conO.setAdr(constant);
			}else {
				report_error("Neadekvatna dodela konstanti: "+conC.getI2(), conC);
			}
		}else {
			report_error("Vec definisana konstanta: "+conC.getI2(), conC);
		}
	}
	@Override
	public void visit(ConEndR conEndR) {
		Obj conO=Tab.find(conEndR.getI2());
		if(conO==Tab.noObj) {
			if(constantType.assignableTo(currentType)) {
				conO=Tab.insert(Obj.Con, conEndR.getI2(), currentType);
				conO.setAdr(constant);
			}else {
				report_error("Neadekvatna dodela konstanti: "+conEndR.getI2(), conEndR);
			}
		}else {
			report_error("Vec definisana konstanta: "+conEndR.getI2(), conEndR);
		}
	}
	

	@Override 
	public void visit(VarVL var) {
		Obj varO=Tab.currentScope().findSymbol(var.getI1());
		if(varO==null) {	
			if(classOrInterfaceFields) {
				varO=Tab.insert(Obj.Fld, var.getI1(), currentType);
			}else {
				varO=Tab.insert(Obj.Var, var.getI1(), currentType);
			}
				
		}else {
			report_error("Vec definisana promenljiva: "+var.getI1(), var);
		}
	}
	@Override
	public void visit(VarAL varArr) {
		Obj varO=Tab.currentScope().findSymbol(varArr.getI1());
		if(varO==null) {
			if(classOrInterfaceFields) {
				varO=Tab.insert(Obj.Fld, varArr.getI1(), new Struct(Struct.Array, currentType));
			}else {
				varO=Tab.insert(Obj.Var, varArr.getI1(), new Struct(Struct.Array, currentType));
			}
				
		}else {
			report_error("Vec definisana promenljiva: "+varArr.getI1(), varArr);
		}
	}
	@Override 
	public void visit(VarVG var) {
		Obj varO=Tab.find(var.getI1());
		if(varO==Tab.noObj) {
			varO=Tab.insert(Obj.Var, var.getI1(), currentType);
				
		}else {
			report_error("Vec definisana promenljiva: "+var.getI1(), var);
		}
	}
	@Override
	public void visit(VarAG varArr) {
		Obj varO=Tab.find(varArr.getI1());
		if(varO==Tab.noObj) {
			varO=Tab.insert(Obj.Var, varArr.getI1(), new Struct(Struct.Array, currentType));
		}else {
			report_error("Vec definisana promenljiva: "+varArr.getI1(), varArr);
		}
	}
	
	@Override 
	public void visit(VarG1V var) {
		Obj varO=Tab.find(var.getI2());
		if(varO==Tab.noObj) {
			varO=Tab.insert(Obj.Var, var.getI2(), currentType);
		}else {
			report_error("Vec definisana promenljiva: "+var.getI2(), var);
		}
	}
	@Override
	public void visit(VarG1A varArr) {
		Obj varO=Tab.find(varArr.getI2());
		if(varO==Tab.noObj) {
			varO=Tab.insert(Obj.Var, varArr.getI2(), new Struct(Struct.Array, currentType));
		}else {
			report_error("Vec definisana promenljiva: "+varArr.getI2(), varArr);
		}
	}
	
	
	
	@Override
	public void visit(NumCharBoolN num) {
		constant=num.getN1();
		constantType=Tab.intType;
	}
	@Override
	public void visit(NumCharBoolC charc) {
		constant=charc.getC1();
		constantType=Tab.charType;
	}
	@Override
	public void visit(NumCharBoolB bool) {
		constant=bool.getB1();
		constantType=boolType;
	}
	
	@Override
	public void visit(Type type) {
	    
	    Obj typeObj = Tab.find(type.getTypeName());
	    
	    if (typeObj == Tab.noObj) {
	        report_error("Ne postojeci tip podatka: " + type.getTypeName(), type);
	        type.struct = currentType = Tab.noType;
	    } else if (typeObj.getKind() != Obj.Type) {
	        report_error("Neadekvatan tip podatka: " + type.getTypeName(), type);
	        type.struct = currentType = Tab.noType;
	    } else {
	        type.struct = currentType = typeObj.getType();
	    }
	    
	}
	
	
	@Override
	public void visit(CloseScope meth) {
		currentMethod.setFpPos(5);// 5 je ako je nije implementiran metod u interfejsu
		Tab.chainLocalSymbols(currentMethod);
		Tab.closeScope();
		currentMethod=null;
		methodFormParsCnt=0;
	}
	
	@Override
	public void  visit(MethodSignatureV metSign) {
		Obj metSignObj = Tab.currentScope().findSymbol(metSign.getI1());
    	if(metSignObj!=null) {
    		if(currentClass == null) {
				report_error("Ime metode je vec deklarisano: "+metSign.getI1(), metSign);    
				currentMethod=Tab.noObj;
				metSign.obj=Tab.noObj;
				Tab.openScope();
				return;
			} else {
				Tab.currentScope().getLocals().deleteKey(metSign.getI1());
	    		currentMethod = Tab.insert(Obj.Meth, metSign.getI1(), Tab.noType);
			}	    		
    	}else {
    		currentMethod = Tab.insert(Obj.Meth, metSign.getI1(), Tab.noType);
    		if(metSign.getI1().equalsIgnoreCase("main")) {
    			mainMethod=currentMethod;
    		}
    	}
    	metSign.obj=currentMethod;
    	Tab.openScope();
    	if(currentClass!=null || currentInterface!=null) {
    		Tab.insert(Obj.Var, "this", currentClass);
    		methodFormParsCnt++;
    	}

	}
	
	@Override
	public void visit(CloseBrace cb) {
	    if(parentClass != Tab.noType){
	        for (Obj member: parentClass.getMembers()){
	            if(member.getKind() == Obj.Meth){
	                Tab.currentScope().addToLocals(member);
	            }
	        }
	    }
	    classOrInterfaceFields=false;
	}
	
	@Override
	public void  visit(MethodSignatureT metSign) {
		Obj metSignObj = Tab.currentScope().findSymbol(metSign.getI2());
    	if(metSignObj!=null) {
    		if(currentClass == null) {
				report_error("Ime metode je vec deklarisano: "+metSign.getI2(), metSign);    
				currentMethod=Tab.noObj;
				metSign.obj=Tab.noObj;
				Tab.openScope();
				return;
			} else {
				Tab.currentScope().getLocals().deleteKey(metSign.getI2());
	    		currentMethod = Tab.insert(Obj.Meth, metSign.getI2(), metSign.getType().struct);
			}	    		
    	}else {
    		currentMethod = Tab.insert(Obj.Meth, metSign.getI2(), metSign.getType().struct);
    	}
    	metSign.obj=currentMethod;
    	Tab.openScope();
    	if(currentClass!=null || currentInterface!=null) {
    		Tab.insert(Obj.Var, "this", currentClass);
    		methodFormParsCnt++;
    	}
	}
	
	@Override
	public void  visit(MethodSignature metSign) {
		metSign.obj=currentMethod;
	}
	
	@Override
	public void visit(Openbrace op) {
		if(parentClass != Tab.noType ){
	        for (Obj member: parentClass.getMembers()){
	            if(member.getKind() == Obj.Meth){
	                Tab.currentScope().addToLocals(member);
	            }
	        }
	    }
	    classOrInterfaceFields=false;
	}
	
	
	
	@Override
	public void visit(FormParsHelpV formPars) {
		methodFormParsCnt++;
		Obj formParsV=Tab.currentScope().findSymbol(formPars.getI2());
		if(formParsV==Tab.noObj || formParsV==null) {
			formParsV=Tab.insert(Obj.Var, formPars.getI2(),currentType);
				
		}else {
			report_error("Vec definisan formalni parametar: "+formPars.getI2(), formPars);
		}
	}
	
	@Override
	public void visit(FormParsHelpA formPars) {
		methodFormParsCnt++;
		Obj formParsV=Tab.currentScope().findSymbol(formPars.getI2());
		if(formParsV==Tab.noObj || formParsV==null) {
			formParsV=Tab.insert(Obj.Var, formPars.getI2(),new Struct(Struct.Array, currentType));
				
		}else {
			report_error("Vec definisan formalni parametar: "+formPars.getI2(), formPars);
		}
	}
	
	@Override
	public void visit(MethodDecl metDecl) {
		currentMethod.setLevel(methodFormParsCnt);
		if(currentClass != null ){
            currentMethod.setFpPos(4);//samo da ne bude 5 jer je sad implementiran
        }
		if(!currentMethod.getType().equals(Tab.noType) && hasReturn==false) {
			report_error("Metoda "+currentMethod.getName()+" nema return iskaz", metDecl);
		}
		
		Tab.chainLocalSymbols(currentMethod);
		
		Tab.closeScope();
		
		hasReturn=false;
		methodFormParsCnt=0;
		currentMethod=null;
	}
	
	@Override
	public void visit(StatementReturnExpr st) {
		hasReturn=true;
		if(currentMethod==null) {
			report_error("Return iskaz se ne nalazi ni u jednoj metodi", st);
		}else {
			if(currentMethod.getType()==Tab.noType) {
				report_error("Return vraca ispravan tip vrednosti u metodi koja je void "+currentMethod.getName(), st);
			}else {
				if(!st.getExpr().struct.equals(currentMethod.getType())) {
					report_error("Return ne vraca ispravan tip vrednosti u metodi "+currentMethod.getName(), st);
				}
			}
		}
	}
	
	@Override
	public void visit(StatementReturn st) {
		hasReturn=true;
		if(currentMethod==null) {
			report_error("Return iskaz se ne nalazi ni u jednoj metodi", st);
		}else {
			if(!currentMethod.getType().equals(Tab.noType)) {
				report_error("Return ne vraca ispravan tip vrednosti u metodi "+currentMethod.getName(), st);
			}
		}
	}
	
	@Override
	public void visit(CondFactE cond) {
		if(cond.getExpr().struct.equals(boolType)) cond.struct=boolType;
		else cond.struct=Tab.noType;
	}
	@Override
	public void visit(CondFactR cond) {
		if(!cond.getExpr1().struct.equals(cond.getExpr().struct)) {
			cond.struct=Tab.noType;
			report_error("Ne mogu se porediti izrazi koji nemaju isti tip", cond);
		}
		else {
			if(cond.getExpr().struct.isRefType() || cond.getExpr1().struct.isRefType()) {
				if(cond.getRelop() instanceof RelopEQ || cond.getRelop() instanceof RelopNE) {
					cond.struct=boolType;
				}else {
					cond.struct=Tab.noType;
					report_error("Poredjenje nizova sa neodgovarajucim relacionim operatorom", cond);
				}
			}else {
				cond.struct=boolType;
			}
		}
	}
	
	@Override
	public void visit(CondTermEndR cond) {
		if(cond.getCondFact().struct.equals(boolType) && cond.getCondTermEnd().struct.equals(boolType)) cond.struct=boolType;
		else  cond.struct=Tab.noType;
	}
	@Override
	public void visit(CondTermEndE cond) {
		if(cond.getCondFact().struct.equals(boolType)) cond.struct=boolType;
		else cond.struct=Tab.noType;
	}
	@Override
	public void visit(CondTerm cond) {
		cond.struct=cond.getCondTermEnd().struct;
	}
	@Override
	public void visit(ConditionEndE cond) {
		if(cond.getCondTerm().struct.equals(boolType) ) cond.struct=boolType;
		else {
			report_error("Uslov nije bool tipa", cond);
			cond.struct=Tab.noType;
		}
	}
	@Override
	public void visit(ConditionEndR cond) {
		if(cond.getCondTerm().struct.equals(boolType) && cond.getConditionEnd().struct.equals(boolType)) cond.struct=boolType;
		else {
			report_error("Uslov nije bool tipa", cond);
			cond.struct=Tab.noType;
		}
	}
	@Override
	public void visit(Condition cond) {
		cond.struct=cond.getConditionEnd().struct;
	}
	
	
	@Override
	public void visit(StatementIfElse st) {
		if(!st.getCondition().struct.equals(boolType)) {
			report_error("U IF iskazu je poslat uslov koji nije bool tipa", st);
		}
	}
	
	@Override
	public void visit (DoSt doS) {
		loopCnt++;
	}
	
	@Override
	public void visit (StatementDoWhileCon doS) {
		loopCnt--;
	}
	@Override
	public void visit (StatementDoWhile doS) {
		loopCnt--;
	}
	
	@Override
	public void visit (StatementBreak doS) {
		if(loopCnt==0) {
			report_error("Poziv BREAK van petlje", doS);
		}
	}
	
	@Override
	public void visit (StatementContinue doS) {
		if(loopCnt==0) {
			report_error("Poziv CONTINUE van petlje", doS);
		}
	}
	
	@Override
	public void visit(Expr2 ex) {
		if(ex.getDesignator().obj.getKind()!=Obj.Meth) {
			report_error("Ne moze se pozivati MAP ako se ne radi o funkciji: ", ex);
			ex.struct=Tab.noType;
		}else {
			if(ex.getDesignator().obj.getType()==Tab.intType && ex.getDesignator().obj.getLevel()==1) {
				if(!ex.getDesignator().obj.getLocalSymbols().iterator().next().getType().equals(Tab.intType)) {
					report_error("Metoda koja se koristi pri pozivu MAX ne treba int parametar", ex);
					ex.struct=Tab.noType;
				}else {
					ex.struct=Tab.intType;
				}
			}else {
				report_error("Neodgovarajuca funkcija pri pozivu MAP: "+ex.getDesignator().obj.getName(), ex);
				ex.struct=Tab.noType;
			}
		}
		
		if(ex.getDesignator1().obj.getType().getKind()!=Struct.Array || ex.getDesignator1().obj.getType().getElemType()!=Tab.intType) {
			report_error("Neodgovarajuci niz pri pozivu MAP: "+ex.getDesignator1().obj.getName(), ex);
			ex.struct=Tab.noType;
		}
		
	}
	
	
	
	
	@Override
	public void visit(FactorChar factor) {
		factor.struct=Tab.charType;
	}
	@Override
	public void visit(FactorNum factor) {
		factor.struct=Tab.intType;
	}
	@Override
	public void visit(FactorBool factor) {
		factor.struct=boolType;
	}
	
	@Override
	public void visit(FactorDes factor) {
		if(factor.getDesignator().obj.getKind()!=Obj.Var && factor.getDesignator().obj.getKind()!=Obj.Con && factor.getDesignator().obj.getKind()!=Obj.Elem && factor.getDesignator().obj.getKind()!=Obj.Fld) {
			report_error("Ne radi se o promenljivoj ili konstanti: ", factor);
			factor.struct=Tab.noType;			
		}else
			factor.struct=factor.getDesignator().obj.getType();
	}
	
	@Override
	public void visit(FunctionName func) {
		func.obj=func.getDesignator().obj;
		actParsSt.push(new ArrayList<Struct>());
	}
	
	@Override
	public void visit(FactorMeth factor) {
		factor.struct=factor.getFunctionName().obj.getType();
		check(factor.getFunctionName().obj,factor);
	}
	
	
	@Override
	public void visit(FactorNew factor) {
		if(!factor.getExpr().struct.equals(Tab.intType)) {
			report_error("Indeksiranje sa neint vrednosti", factor);
			factor.struct=Tab.noType;
		}else if(currentType==setType) {
			factor.struct=currentType;
		}
		else {
			factor.struct=new Struct(Struct.Array,currentType);
		}
	}
	
	@Override
	public void visit(FactorNewObject factor) {
		if(currentType.equals(Tab.noType)) {
			report_error("Nije ispravna vrednost tipa za kreiranje novog objekta", factor);
			factor.struct=Tab.noType;
		}else if(currentType.getKind()!=Struct.Class) {
			report_error("Nije vrednost tipa klasa kod kreiranje novog objekta", factor);
			factor.struct=Tab.noType;
		}
		else {
			factor.struct=currentType;
		}
	}
	
	
	
	@Override
	public void visit(FactorExp factor) {
		factor.struct=factor.getExpr().struct;
	}
	
	
	@Override
	public void visit(FactorM factor) {
		if(!(factor.getFactorU().struct.equals(Tab.intType))) {
			report_error("Negacija ne int elementa", factor);
			factor.struct=Tab.noType;
		}
		else {
			factor.struct=Tab.intType;
		}
	}
	
	@Override
	public void visit(FactorE factor) {
		factor.struct=factor.getFactorU().struct;
	}
	
	@Override
	public void visit(DesignatorV des) {
		Obj var=Tab.find(des.getI1());
		if(var==Tab.noObj) {
			report_error("Ne postoji promenljiva: "+des.getI1(), des);
			des.obj=Tab.noObj;
		}
		else if(var.getKind()!=Obj.Var && var.getKind()!=Obj.Con && var.getKind()!=Obj.Meth && var.getKind()!=Obj.Fld) {
			report_error("Promenljiva "+des.getI1()+" nije odgovarajuceg tipa", des);
			des.obj=Tab.noObj;
		}
		else {
			des.obj=var;
			if(var.getKind()==Obj.Meth) {
				method.add(var);
			}
		}
	}
	 
	 private Obj checkFieldConstraintAndReturnItsObjec(Obj classReference, String classField, SyntaxNode info) {
	    	if(currentClass == classReference.getType()) {
	    		Obj currentClassField = Tab.currentScope().getOuter().findSymbol(classField);
	    		if(currentClassField != null) { 
	        		return currentClassField;
	    		} else {
	    			report_error(classField + " ne predstavlja polje na klase " + "!", info);       	        
	    	    	return Tab.noObj;    			
	    		}
	    	} else {
	    		for(Obj classMember: classReference.getType().getMembers()) {
	    			if(classMember.getName().equals(classField)) {
	    				return classMember;
	    			}
	    		}
	    	}
	    	report_error(classField + " ne predstavlja polje na klase " + classReference.getName() + "!", info);
	    	return Tab.noObj;
	    	
		}
	
	@Override
    public void visit(DesignatorDot des) {
		
    	
    	Obj objDes = des.getDesignator().obj;
    	
    	if(objDes==Tab.noObj || objDes==null) {
    		des.obj = Tab.noObj;
    		return;
    	}
    	if(objDes.getType().getKind()!=Struct.Class && objDes.getType().getKind()!=Struct.Interface) {
    		report_error("Ne predstavlja referencu na klasu: "+objDes.getName(), des);
    		return;
    	}
    	
    	if(currentClass == objDes.getType()) {
    		Obj currentClassField = Tab.currentScope().getOuter().findSymbol(des.getRightField());
    		if(currentClassField != null) { 
        		des.obj=currentClassField;
        		return;
    		} else {
    			report_error("Ne predstavlja polje klase: "+des.getRightField(), des);       	        
    	    	des.obj=Tab.noObj;
    	    	return;
    		}
    	} else {
    		for(Obj member: objDes.getType().getMembers()) {
    			if(member.getName().equals(des.getRightField())) {
    				des.obj=member;
    				return;
    			}
    		}
    	}
    	report_error("Ne predstavlja polje klase: "+des.getRightField() , des);
    	des.obj=Tab.noObj;
    	
    	
    }
	
	@Override
    public void visit(DesignatorArr des) {
    	if(des.getDesignatorOAN().getDesignator().obj.getType().getKind() != Struct.Array) {
    		report_error("Promenjiva " + des.getDesignatorOAN().getDesignator().obj.getName() + " mora biti nizovskog tipa" , des);        	
        	des.obj = Tab.noObj;
        	return;
    	}
    	if(des.getExpr().struct != Tab.intType) {
    		report_error("Indeks niza mora biti tipa int", des);        	
        	des.obj = Tab.noObj;
        	return;
    	}
    	
    	des.obj = new Obj(Obj.Elem, des.getDesignatorOAN().getDesignator().obj.getName(), des.getDesignatorOAN().getDesignator().obj.getType().getElemType());
    
    }
	
	
	
	
	
	@Override
	public void visit(MulopFactorR mulopFactor) {
		
		if(!mulopFactor.getFactor().struct.equals(Tab.intType) || !mulopFactor.getMulopFactor().struct.equals(Tab.intType)) {
			report_error("Ne mnozi se sa int vrednostima", mulopFactor);
			mulopFactor.struct=Tab.noType;
		}else {
			mulopFactor.struct=Tab.intType;
		}
	}
	
	@Override
	public void visit(MulopFactorF mulopFactor) {
		mulopFactor.struct=mulopFactor.getFactor().struct;
	}
	@Override
	public void visit(Term term) {
		term.struct=term.getMulopFactor().struct;
	}
	
	@Override
	public void visit(AddopTermR addopTerm) {
		if(!addopTerm.getTerm().struct.equals(Tab.intType) || !addopTerm.getAddopTerm().struct.equals(Tab.intType)) {
			report_error("Ne sabiraju se int vrednosti", addopTerm);
			addopTerm.struct=Tab.noType;
		}else {
			addopTerm.struct=Tab.intType;
		}
	}
	
	@Override
	public void visit(AddopTermT addopTerm) {
		addopTerm.struct=addopTerm.getTerm().struct;
	}
	
	@Override
	public void visit(Expr1 expr) {
		expr.struct=expr.getAddopTerm().struct;
	}
	
	@Override
	public void visit(DesignatorStA desSt) {
		desSt.struct=desSt.getExpr().struct;
	}
	
	
	private boolean classAssignableTo(Struct src, Struct dst) {
	    if (src == null || dst == null) return false;
	    
	    if (src.assignableTo(dst)) return true;
	    
	    if (src.getKind() == Struct.Class && dst.getKind() == Struct.Class) {
	        Struct curr = src;
	        while (curr != null) {
	            if (curr == dst) return true;  // KORISTI ==
	            curr = curr.getElemType();
	        }
	    }
	    
	    if (src.getKind() == Struct.Class && dst.getKind() == Struct.Interface) {
	        for (Struct iface : src.getImplementedInterfaces()) {
	            if (iface == dst) return true;  // KORISTI ==
	        }
	    }
	    
	    return false;
	}
	
	@Override
	public void visit(DesignatorStAAE desSt) {
	    Obj designatorObj = desSt.getDesignator().obj;
	    
	    if (designatorObj == null) {
	        report_error("Nedefinisan designator: " + desSt.getDesignator(), desSt);
	        return;
	    }
	    
	    if (designatorObj.getName().equals("this")) {
	        report_error("'this' ne može biti lvalue (ne može mu se dodeliti vrednost)", desSt);
	        return;
	    }
	    
	    if(designatorObj.getKind()!=Obj.Var && designatorObj.getKind()!=Obj.Elem && designatorObj.getKind()!=Obj.Fld) {
	        report_error("Neodgovarajuci pomenljiva pri pokusaju dodele "+designatorObj.getName(), desSt);	
	        return;
	    }
	    
	    // Proveri da li je struct null
	    Struct sourceStruct = desSt.getDesignatorStAE().struct;
	    if (sourceStruct == null) {
	        report_error("Izraz sa desne strane nema definisan tip", desSt);
	        return;
	    }
	    
	    if(!classAssignableTo(sourceStruct, designatorObj.getType())) {
	        report_error("Pokusaj dodele neodgovarajucem tipu "+designatorObj.getName(), desSt);
	        return;
	    }
	}
	
	@Override
	public void visit(DesignatorStInc desSt) {
		if(desSt.getDesignator().obj.getKind()!=Obj.Var && desSt.getDesignator().obj.getKind()!=Obj.Elem && desSt.getDesignator().obj.getKind()!=Obj.Fld) {
			report_error("Neodgovarajuci pomenljiva pri pokusaju inkrementiranja "+desSt.getDesignator().obj.getName(), desSt);		
		}else if(!desSt.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Pokusaj inkrementiranja neint promenljive: "+desSt.getDesignator().obj.getName(), desSt);
		}
	}
	
	@Override
	public void visit(DesignatorStDec desSt) {
		if(desSt.getDesignator().obj.getKind()!=Obj.Var && desSt.getDesignator().obj.getKind()!=Obj.Elem && desSt.getDesignator().obj.getKind()!=Obj.Fld){
			report_error("Neodgovarajuci pomenljiva pri pokusaju dekrementiranja "+desSt.getDesignator().obj.getName(), desSt);		
		}else if(!desSt.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Pokusaj dekrementiranja neint promenljive: "+desSt.getDesignator().obj.getName(), desSt);
		}
	}
	
	@Override
	public void visit(DesignatorStMeth desSt) {
		check(desSt.getFunctionName().obj, desSt);
		
	}
	
	@Override
	public void visit(DesignatorStD desSt) {
		if(!desSt.getDesignator().obj.getType().equals(setType)) {
			report_error("Pokusaj skupovne operacije na ne skupu "+desSt.getDesignator().obj.getName(), desSt);
		} if(!desSt.getDesignator1().obj.getType().equals(setType)) {
			report_error("Pokusaj skupovne operacije na ne skupu "+desSt.getDesignator1().obj.getName(), desSt);
		} if(!desSt.getDesignator2().obj.getType().equals(setType)) {
			report_error("Pokusaj skupovne operacije na ne skupu "+desSt.getDesignator2().obj.getName(), desSt);
		}
	}
	
	@Override 
	public void visit(StatementRead read) {
		if(read.getDesignator().obj.getKind()!=Obj.Var && read.getDesignator().obj.getKind()!=Obj.Elem && read.getDesignator().obj.getKind()!=Obj.Fld) {
			report_error("Neodgovarajuci pomenljiva pri pokusaju read operacije"+read.getDesignator().obj.getName(), read);		
		}else if(!read.getDesignator().obj.getType().equals(Tab.intType) && !read.getDesignator().obj.getType().equals(Tab.charType) && !read.getDesignator().obj.getType().equals(boolType)) {
			report_error("Pokusaj read operacije na neodgovarajucem tipu promenljive: "+read.getDesignator().obj.getName(), read);
		}
	}
	
	@Override
	public void visit(StatementPrint1 print) {
		if(!print.getExpr().struct.equals(Tab.intType) && !print.getExpr().struct.equals(Tab.charType) && !print.getExpr().struct.equals(boolType) && !print.getExpr().struct.equals(setType)) {
			report_error("Izraz nije odgovaarajuceg tipa za print operaciju ", print);
		}
		
	}
	@Override
	public void visit(StatementPrint2 print) {
		if(!print.getExpr().struct.equals(Tab.intType) && !print.getExpr().struct.equals(Tab.charType) && !print.getExpr().struct.equals(boolType) && !print.getExpr().struct.equals(setType)) {
			report_error("Izraz nije odgovaarajuceg tipa za print operaciju ", print);
		}
		
	}
	
	@Override
	public void visit(ActPars actP) {
		actParsList.add(actP.getExprF().struct);
	}
	@Override
	public void visit(FirstActPars actP) {
		actParsSt.peek().add(actP.getExpr().struct);
	}
	
	@Override 
	public void visit(ExprEndR expr) {
		actParsSt.peek().add(expr.getExpr().struct);
		
	}
	private Struct check(Obj candidateFunction, SyntaxNode callInfo) {
	    
	    if (candidateFunction.getKind() != Obj.Meth) {
	        report_error(candidateFunction.getName() + " nije funkcija/metod", callInfo);
	        return Tab.noType;
	    }

	    List<Struct> actualArgs = actParsSt.pop();
	    int actualCount = actualArgs.size();

	    List<Obj> formalArgs = new ArrayList<>();
	    int expectedCount = candidateFunction.getLevel();
	    int index = 0;

	    for (Iterator<Obj> it = candidateFunction.getLocalSymbols().iterator(); 
	            index < expectedCount && it.hasNext();) {
	        formalArgs.add(it.next());
	        index++;
	    }

	    boolean isClassMethod = false;
	    if (!formalArgs.isEmpty() && "this".equals(formalArgs.get(0).getName())) {
	        isClassMethod = true;
	    }

	    if (actualCount != expectedCount) {
	        if (actualCount == expectedCount - 1 && isClassMethod) {
	            formalArgs.remove(0); // this
	        } else {
	            report_error(
	                "Neispravan broj argumenata: stvarnih (" + actualCount + 
	                "), formalnih (" + (expectedCount - (isClassMethod ? 1 : 0)) + ")", 
	                callInfo
	            );
	            return Tab.noType;
	        }
	    }

	    for (int i = 0; i < actualCount; i++) {
	        if (!actualArgs.get(i).assignableTo(formalArgs.get(i).getType())) {
	            report_error("Tip stvarnog argumenta na poziciji " + (i + 1) + 
	                         " nije dodeljiv formalnom parametru", callInfo);
	            return Tab.noType;
	        }
	    }

	    return candidateFunction.getType();
	}

	
	
}
