package visitor;

import java.util.List;

import abstractSyntaxTree.NodeAST;
import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeConvert;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;

/**
 * Interfaccia che rappresenta un Visitor per l'attraversamento e l'elaborazione
 * di nodi dell'abstract syntax tree (AST).
 * 
 * @see NodeAST
 * @see NodeAssign
 * @see NodeBinaryOperation
 * @see NodeConstant
 * @see NodeConvert
 * @see NodeDeclaration
 * @see NodeDereference
 * @see NodeId
 * @see NodePrint
 * @see NodeProgram
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public interface Visitor {
	
	/**
    * Verifica se il Visitor ha riscontrato errori durante l'elaborazione.
    * 
    * @return {@code true} se ci sono errori, {@code false} altrimenti
    */
	public abstract boolean hasErrors();
	
	/**
     * Restituisce la lista degli errori rilevati dal Visitor.
     * 
     * @return lista degli errori ({@link CompilerError})
     */
	public abstract List<CompilerError> getErrors();
	
	/**
     * Visita un nodo di tipo {@link NodeAssign}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeAssign node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeBinaryOperation}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeBinaryOperation node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeConstant}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeConstant node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeConvert}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeConvert node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeDeclaration}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeDeclaration node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeDereference}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeDereference node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeId}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeId node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodePrint}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodePrint node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeProgram}.
     * 
     * @param node il nodo da visitare
     */
	public abstract void visit (NodeProgram node) throws VisitorException;
	
}
