package exceptions;

public class MissingEntityException extends RuntimeException {
  public MissingEntityException(String identifier, Class clazz) {
    super("Unable to find " + clazz.getSimpleName() + " by " + identifier);
  }

  public MissingEntityException(Long identifier, Class clazz) {
    super("Unable to find " + clazz.getSimpleName() + " by " + identifier);
  }
}
