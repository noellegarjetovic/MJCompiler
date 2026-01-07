package rs.ac.bg.etf.pp1;

import static org.junit.Assert.*;
import java.io.*;

import java_cup.runtime.Symbol;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


import rs.ac.bg.etf.pp1.*;
import rs.ac.bg.etf.pp1.ast.Program;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Scope;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemanticTests {

    // ---------------------------
    // HELPER METODA
    // ---------------------------
    private boolean runSemanticAnalysis(String filePath) throws Exception {
        Reader br = new BufferedReader(new FileReader(filePath));
        

        Yylex lexer = new Yylex(br);
        MJParser parser = new MJParser(lexer);
        Symbol s = parser.parse();
        

        Program prog = (Program) s.value;

        // inicijalizacija tabele simbola (kopirano iz Compiler.java)
        Tab.init();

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
        System.out.println("File: " + filePath + ", ok=" + (!parser.errorDetected && sa.passed()));

        br.close();
        
        System.out.println("File: " + filePath + ", ok=" + (!parser.errorDetected && sa.passed()));


        return !parser.errorDetected && sa.passed();
    }

    // ---------------------------
    // TESTOVI
    // ---------------------------

    @TestFactory
    public Collection<DynamicTest> testAllValidPrograms() {
        File folder = new File("automated_tests/resources/tests/semantic/valid");

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".mj"));
        List<DynamicTest> tests = new ArrayList<>();

        for (File file : files) {
            tests.add(DynamicTest.dynamicTest("VALID: " + file.getName(), () -> {
                boolean ok = runSemanticAnalysis(file.getPath());
                assertTrue(ok, "Treba da bude valid, a nije: " + file.getName());
            }));
        }

        return tests;
    }


   @TestFactory
    public Collection<DynamicTest> testAllInvalidPrograms() {
        File folder = new File("automated_tests/resources/tests/semantic/invalid");

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".mj"));
        List<DynamicTest> tests = new ArrayList<>();

        for (File file : files) {
            tests.add(DynamicTest.dynamicTest("INVALID: " + file.getName(), () -> {
                boolean ok = runSemanticAnalysis(file.getPath());
                assertFalse(ok, "Treba da bude nevalid: " + file.getName());
            }));
        }

        return tests;
    }


}
