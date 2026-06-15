package com.example.social.media.exceptionalHandling;

public class BadFriendRequestException extends RuntimeException{
    public BadFriendRequestException(String message){
        super(message);
    }
}
