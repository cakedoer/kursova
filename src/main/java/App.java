import dao.CargoDao;
import dao.ClientDao;
import dao.CompanyDao;
import dao.DeletionDao;
import dao.DeliveryDao;
import dao.DriverDao;
import dao.VehicleDao;
import dto.DeliveryCreateRequest;
import dto.DriverCreateRequest;
import entity.Cargo;
import entity.Client;
import entity.Company;
import entity.DriverLicense;
import entity.Vehicle;
import entity.enums.VehicleType;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import lombok.extern.slf4j.Slf4j;
import reports.ReportDao;
import reports.ReportExporter;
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

  private static final List<Cargo> testCargoList = new ArrayList<>();

  public static void main(String[] args) {

    initServices();
    //seed(); Uncomment this when first starting up the database
    //deletionTest();
    createDriver();
    createDelivery();
    //acceptTestDelivery();
    createDriver();

    reportTest();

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

  public static void createDriver() {

    DriverCreateRequest driverCreateRequest = new DriverCreateRequest("Driver Two", 1L);
    var driver1 = driverService.createDriver(driverCreateRequest);

    var driverLicense1 = new DriverLicense();

    driverLicense1.setAllowedAnimals(false);
    driverLicense1.setAllowedFood(false);
    driverLicense1.setAllowedFlammable(false);
    driverLicense1.setMaxAllowedPassengers(2);
    driverLicense1.setMaxAllowedCargo(45);
    driverService.setDriverLicense(driver1.id(), driverLicense1);

  }

  public static void seed() {
    companyService.create("Company First");
    companyService.create("Company Cool");
    companyService.create("Company Not Cool");

    DriverCreateRequest driverCreateRequest = new DriverCreateRequest("Driver One", 1L);
    var driver1 = driverService.createDriver(driverCreateRequest);

    var driverLicense1 = new DriverLicense();

    driverLicense1.setAllowedAnimals(false);
    driverLicense1.setAllowedFood(false);
    driverLicense1.setAllowedFlammable(false);
    driverLicense1.setMaxAllowedPassengers(2);
    driverLicense1.setMaxAllowedCargo(45);

    driverService.setDriverLicense(driver1.id(), driverLicense1);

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
    cargo = cargoService.create(cargo);
    testCargoList.add(cargo);

    Cargo cargo2 = new Cargo();
    cargo2.setCargoSize(5);
    cargo2.setIsAnimals(true);
    cargo2.setIsFood(false);
    cargo2.setIsFlammable(true);
    cargo2.setPassengerCount(1);
    cargo2 = cargoService.create(cargo2);
    testCargoList.add(cargo2);

    Cargo cargo3 = new Cargo();
    cargo3.setCargoSize(0);
    cargo3.setIsAnimals(false);
    cargo3.setIsFood(false);
    cargo3.setIsFlammable(false);
    cargo3.setPassengerCount(4);
    cargo3 = cargoService.create(cargo3);
    testCargoList.add(cargo3);

    createClients(10);

  }

  public static void createDelivery() {
    var clients = clientService.getAllClients();
    var cargo = cargoService.findAll();
    Random r = new Random();

    DeliveryCreateRequest deliveryCreateRequest = new DeliveryCreateRequest(1L, clients.get(r.nextInt(clients.size())).getId(), cargo.get(0));
    // DeliveryCreateRequest deliveryCreateRequest = new DeliveryCreateRequest(1L, clients.get(r.nextInt(clients.size())).getId(), cargo.get(r.nextInt(cargo.size())));
    var d = deliveryService.createDelivery(deliveryCreateRequest);

    var pickup = Instant.now().plus(1, ChronoUnit.DAYS);
    var arrival = Instant.now().plus(4, ChronoUnit.DAYS);

    deliveryService.acceptDelivery(d.getId(), pickup, arrival, 15.6);

  }
  public static void acceptTestDelivery() {
    var pickup = Instant.now().plus(1, ChronoUnit.DAYS);
    var arrival = Instant.now().plus(4, ChronoUnit.DAYS);

    deliveryService.acceptDelivery(1L, pickup, arrival, 15.6);
  }


  private static void createClients(int clientCount) {
    for ( int i = 0 ; i < clientCount ; i++ ) {
      Client client = new Client();
      client.setName("CLIENT " + i);
      clientService.createClient(client);
    }
  }

  private static void reportTest() {
    ReportExporter.writeToFile("report.txt", new ReportDao().getWeeklyEarningsRanking());
  }

  private static void deletionTest() {
    //companyService.delete(1L);
    new DeletionDao().deleteCompanyById(1L);
  }
}
