package com.project.doc_mind.exception;

public class DocumentProcessingException extends RuntimeException{

    public DocumentProcessingException(String message){
        super(message);
    }

    public DocumentProcessingException(){
        super("Error in Processing Document");
    }

    public DocumentProcessingException(String message, Throwable ex){
        super(message, ex);
    }
}
