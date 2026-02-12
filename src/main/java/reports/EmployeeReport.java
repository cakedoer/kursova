package reports;

public record EmployeeReport(
    Long id,
    String name,
    Double wage,
    Boolean allowedAnimals,
    Boolean allowedFlammable,
    Boolean allowedFood,
    Integer maxAllowedCargo,
    Integer maxAllowedPassengers) {}
