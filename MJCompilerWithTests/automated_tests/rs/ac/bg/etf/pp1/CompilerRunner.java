package rs.ac.bg.etf.pp1;

import java.io.*;

import java_cup.runtime.Symbol;
import rs.ac.bg.etf.pp1.ast.Program;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Scope;
import rs.etf.pp1.symboltable.concepts.Struct;
import rs.etf.pp1.mj.runtime.Code;

public class CompilerRunner {

    /** 
     * Kompajlira jedan .mj fajl u .obj (bez korišćenja Compiler.java)
     * i vraća putanju generisanog .obj fajla.
     */
	
	static int userCodeStartPc;
    public static String compile(String mjPath) throws Exception {
    	
    	 
        Code.pc = 0;
        Code.mainPc = 0;
        Code.dataSize = 0;

        File source = new File(mjPath);
        String objPath = mjPath.replace(".mj", ".obj");

        Reader br = new BufferedReader(new FileReader(source));
        Yylex lexer = new Yylex(br);

        MJParser parser = new MJParser(lexer);
        Symbol sym = parser.parse();
        Program prog = (Program) sym.value;

        Tab.init();
		Struct boolType=new Struct(Struct.Bool);
		Obj boolObj=Tab.insert(Obj.Type, "bool", boolType);
		boolObj.setAdr(-1);
		boolObj.setLevel(-1);
		
		Struct setType=new Struct(Struct.Enum);
		Obj setObj=Tab.insert(Obj.Type, "set", setType);
		setObj.setAdr(-1);
		setObj.setLevel(-1);
		
		Obj addObj, addAllObj, greaterThanObj;
		Scope universe = Tab.currentScope;
		
		universe.addToLocals(addObj = new Obj(Obj.Meth, "add", Tab.noType, 0, 1));
		{
			Tab.openScope();
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "a", setType, 0, 1));
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "b", Tab.intType, 0, 1));
			addObj.setLocals(Tab.currentScope.getLocals());
			addObj.setLevel(2);
			Tab.closeScope();
		}
		
		universe.addToLocals(addAllObj = new Obj(Obj.Meth, "addAll", Tab.noType, 0, 1));
		{
			Tab.openScope();
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "a", setType, 0, 1));
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "b", new Struct(Struct.Array,Tab.intType), 0, 1));
			addAllObj.setLocals(Tab.currentScope.getLocals());
			addAllObj.setLevel(2);
			Tab.closeScope();
		}
		
		universe.addToLocals(greaterThanObj = new Obj(Obj.Meth, "greaterThan", Tab.intType, 0, 1));
		{
			Tab.openScope();
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "a", setType, 0, 1));
			Tab.currentScope.addToLocals(new Obj(Obj.Var, "b", Tab.intType, 1, 1));
			greaterThanObj.setLocals(Tab.currentScope.getLocals());
			greaterThanObj.setLevel(2);
			Tab.closeScope();
		}
        SemanticAnalyzer sa = new SemanticAnalyzer();
        prog.traverseBottomUp(sa);

        if (parser.errorDetected || !sa.passed()) {
            throw new RuntimeException("Semantic error in " + mjPath);
        }

        CodeGenerator cg = new CodeGenerator();
        prog.traverseBottomUp(cg);
        
        userCodeStartPc=cg.getUserCodeAdr();
        Code.dataSize = sa.nVars;
        Code.mainPc = cg.getMainPc();

        File objFile = new File(objPath);
        if (objFile.exists()) objFile.delete();

        Code.write(new FileOutputStream(objFile));

        br.close();
        return objPath;
    }
}
