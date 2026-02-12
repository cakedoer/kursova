package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import dao.CargoDao;
import dao.ClientDao;
import dao.CompanyDao;
import dao.DeliveryDao;
import dao.DriverDao;
import dao.VehicleDao;
import dto.DeliveryCreateRequest;
import entity.Cargo;
import entity.Client;
import entity.Company;
import entity.Driver;
import entity.DriverLicense;
import entity.Vehicle;
import exceptions.BusinessError;
import exceptions.MissingEntityException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import exceptions.NoEligibleDriverException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class DeliveryServiceTest {

  private static DeliveryDao deliveryDao;
  private static CompanyDao companyDao;
  private static ClientDao clientDao;
  private static DriverDao driverDao;
  private static VehicleDao vehicleDao;
  private static CargoDao cargoDao;

  private static DeliveryService deliveryService;

  @BeforeAll
  public static void setup() {
    deliveryDao = Mockito.mock(DeliveryDao.class);
    companyDao = Mockito.mock(CompanyDao.class);
    clientDao = Mockito.mock(ClientDao.class);
    driverDao = Mockito.mock(DriverDao.class);
    vehicleDao = Mockito.mock(VehicleDao.class);
    cargoDao = Mockito.mock(CargoDao.class);

    deliveryService =
        new DeliveryService(deliveryDao, companyDao, clientDao, driverDao, vehicleDao, cargoDao);
  }

  @Test
  void createDelivery() {
    DeliveryService deliveryService =
        new DeliveryService(deliveryDao, companyDao, clientDao, driverDao, vehicleDao, cargoDao);

    Client client = new Client();
    client.setId(1L);
    when(clientDao.findById(any())).thenReturn(Optional.of(client));
  }

  @Test
  void shouldThrowCorrectException_whenClientDoesNotExist() {
    when(clientDao.findById(any())).thenReturn(Optional.empty());

    var request = new DeliveryCreateRequest(1L, 1L, new Cargo());

    assertThrows(MissingEntityException.class, () -> deliveryService.createDelivery(request));
  }

  @Test
  void shouldThrowCorrectException_whenCompanyDoesNotExist() {
    when(clientDao.findById(any())).thenReturn(Optional.of(new Client()));

    when(companyDao.findById(any())).thenReturn(Optional.empty());

    var request = new DeliveryCreateRequest(1L, 1L, new Cargo());

    var exception =
        assertThrows(MissingEntityException.class, () -> deliveryService.createDelivery(request));

    assertTrue(exception.getMessage().contains(Company.class.getSimpleName()));
  }

  @Test
  void shouldThrowBusinessException_whenCompanyHasNoDrivers() {
    when(clientDao.findById(any())).thenReturn(Optional.of(new Client()));

    var company = new Company();
    company.setId(2L);

    when(companyDao.findById(any())).thenReturn(Optional.of(company));

    when(driverDao.findByCompanyId(any())).thenReturn(Collections.emptyList());

    var request = new DeliveryCreateRequest(1L, 1L, new Cargo());

    var exception =
            assertThrows(BusinessError.class, () -> deliveryService.createDelivery(request));
  }


  @Test
  void whenEligibleDriverIsFound_DeliveryRequestIsCreated() {
    when(clientDao.findById(any())).thenReturn(Optional.of(new Client()));

    var company = new Company();
    company.setId(2L);

    when(companyDao.findById(any())).thenReturn(Optional.of(company));

    DriverLicense driverLicense = new DriverLicense();
    Driver driver = new Driver();
    Cargo cargo = new Cargo();
    Vehicle vehicle = new Vehicle();

    driver.setId(1L);
    driverLicense.setMaxAllowedCargo(40);
    driverLicense.setMaxAllowedPassengers(2);
    driverLicense.setAllowedFlammable(false);
    driverLicense.setAllowedAnimals(false);
    driverLicense.setAllowedFood(false);

    driver.setDriverLicense(driverLicense);
    driver.setId(1L);

    cargo.setCargoSize(20);
    cargo.setPassengerCount(1);
    cargo.setId(1L);
    cargo.setIsFood(false);
    cargo.setIsFlammable(false);
    cargo.setIsAnimals(false);

    vehicle.setMaxCargoLoad(50);
    vehicle.setMaxPassengers(4);

    when(driverDao.findByCompanyId(any())).thenReturn(List.of(driver));
    when(vehicleDao.findByCompanyId(any())).thenReturn(List.of(vehicle));

    var request = new DeliveryCreateRequest(1L, 1L, cargo);
    assertDoesNotThrow(() -> deliveryService.createDelivery(request));
  }

  @Test
  void whenNoVehiclesWithSufficientCargoSize_NoEligibleDriversErrorThrown() {
    when(clientDao.findById(any())).thenReturn(Optional.of(new Client()));

    var company = new Company();
    company.setId(2L);

    when(companyDao.findById(any())).thenReturn(Optional.of(company));

    DriverLicense driverLicense = new DriverLicense();
    Driver driver = new Driver();
    Cargo cargo = new Cargo();
    Vehicle vehicle = new Vehicle();

    driver.setId(1L);
    driverLicense.setMaxAllowedCargo(40);
    driverLicense.setMaxAllowedPassengers(2);
    driverLicense.setAllowedFlammable(false);
    driverLicense.setAllowedAnimals(false);
    driverLicense.setAllowedFood(false);

    driver.setDriverLicense(driverLicense);
    driver.setId(1L);

    cargo.setCargoSize(20);
    cargo.setPassengerCount(1);
    cargo.setId(1L);
    cargo.setIsFood(false);
    cargo.setIsFlammable(false);
    cargo.setIsAnimals(false);

    vehicle.setMaxCargoLoad(1);
    vehicle.setMaxPassengers(4);

    when(driverDao.findByCompanyId(any())).thenReturn(List.of(driver));
    when(vehicleDao.findByCompanyId(any())).thenReturn(List.of(vehicle));

    var request = new DeliveryCreateRequest(1L, 1L, cargo);

    var exception =
            assertThrows(NoEligibleDriverException.class, () -> deliveryService.createDelivery(request));
  }
}
