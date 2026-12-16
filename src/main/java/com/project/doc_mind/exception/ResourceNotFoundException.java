package com.project.doc_mind.exception;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message){
        super(message);
    }
    public ResourceNotFoundException(){
        super("Resource not Found");
    }
    public ResourceNotFoundException(String m, Throwable ex){
        super(m, ex);
    }
}
