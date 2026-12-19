package ru.student.blackjack.exception;
/** Raised when a player requests an action that is not legal in the current state. */
public class InvalidActionException extends RuntimeException {
    public InvalidActionException(String message) { super(message); }
}