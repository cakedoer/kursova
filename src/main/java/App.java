import dao.CargoDao;
import dao.ClientDao;
import dao.CompanyDao;
import dao.DeliveryDao;
import dao.DriverDao;
import dao.VehicleDao;
import dto.DeliveryCreateDto;
import dto.DriverCreateDto;
import entity.Cargo;
import entity.Client;
import entity.Company;
import entity.DriverLicense;
import entity.Vehicle;
import entity.VehicleType;
import lombok.extern.slf4j.Slf4j;
import service.CargoService;
import service.ClientService;
import service.CompanyService;
import service.DeliveryService;
import service.DriverService;
import service.VehicleService;
import util.HibernateUtil;

@Slf4j
public class App {

  private static DriverService driverService;
  private static CompanyService companyService;
  private static CargoService cargoService;
  private static DeliveryService deliveryService;
  private static VehicleService vehicleService;
  private static ClientService clientService;

  public static void main(String[] args){
    var x = HibernateUtil.getSessionFactory();
    x = null;

    initServices();
    seed();


    HibernateUtil.shutdown();
  }

  private static void initServices() {
    DriverDao driverDao = new DriverDao();
    driverService = new DriverService(driverDao);

    CompanyDao companyDao = new CompanyDao();
    companyService = new CompanyService(companyDao);

    CargoDao cargoDao = new CargoDao();
    cargoService = new CargoService(cargoDao);

    VehicleDao vehicleDao = new VehicleDao();
    vehicleService = new VehicleService(vehicleDao);

    ClientDao clientDao = new ClientDao();
    clientService = new ClientService(clientDao);

    DeliveryDao deliveryDao = new DeliveryDao();
    deliveryService = new DeliveryService(deliveryDao, companyDao,clientDao,driverDao,vehicleDao, cargoDao);

    log.info("Services Initialized");
  }

  public static void seed() {
    companyService.create("Company First");
    companyService.create("Company Cool");
    companyService.create("Company Not Cool");

    DriverCreateDto driverCreateDto = new DriverCreateDto("Driver One", 1L);
    var driver1 = driverService.createDriver(driverCreateDto);

    var driverLicense1 = new DriverLicense();

    driverLicense1.setAllowedAnimals(false);
    driverLicense1.setAllowedFood(false);
    driverLicense1.setAllowedFlammable(false);
    driverLicense1.setMaxAllowedPassengers(2);
    driverLicense1.setMaxAllowedCargo(45);

    driverService.setDriverLicense(driver1.getId(), driverLicense1);

    Vehicle vehicle = new Vehicle();
    vehicle.setCompany(Company.referenceFromId(1L));
    vehicle.setVehicleType(VehicleType.TRUCK);
    vehicle.setMaxPassengers(2);
    vehicle.setMaxCargoLoad(50);

    vehicleService.createVehicle(vehicle);

    Cargo cargo = new Cargo();
    cargo.setCargoSize(40);
    cargo.setIsAnimals(false);
    cargo.setIsFood(false);
    cargo.setIsFlammable(false);
    cargo.setPassengerCount(1);

    cargo = cargoService.createVehicle(cargo);

    Client client = new Client();
    client.setName("CLIENT GUY");
    client = clientService.createClient(client);

    DeliveryCreateDto deliveryCreateDto = new DeliveryCreateDto(1L, 1L, cargo);
    deliveryService.createDelivery(deliveryCreateDto);
  }
}
