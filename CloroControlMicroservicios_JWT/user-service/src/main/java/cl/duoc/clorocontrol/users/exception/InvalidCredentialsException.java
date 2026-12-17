package cl.duoc.clorocontrol.users.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() { super("Correo o contraseña incorrectos."); }
}
