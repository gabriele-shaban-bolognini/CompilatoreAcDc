package visitor;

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
     * Visita un nodo di tipo {@link NodeAssign}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeAssign node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeBinaryOperation}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeBinaryOperation node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeConstant}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeConstant node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeConvert}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeConvert node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeDeclaration}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeDeclaration node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeDereference}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeDereference node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeId}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeId node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodePrint}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodePrint node) throws VisitorException;
	
	/**
     * Visita un nodo di tipo {@link NodeProgram}.
     * 
     * @param node il nodo da visitare
     * @throws VisitorException se si verificano errori durante l'elaborazione
     */
	public abstract void visit (NodeProgram node) throws VisitorException;
	
}
