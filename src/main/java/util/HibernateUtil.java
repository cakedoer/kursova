package util;

import entity.Cargo;
import entity.Client;
import entity.Company;
import entity.Delivery;
import entity.Driver;
import entity.DriverLicense;
import entity.Vehicle;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class HibernateUtil {

  private static final SessionFactory sessionFactory = buildSessionFactory();

  private static SessionFactory buildSessionFactory() {
    Map<String, Object> settings = new HashMap<>();

    settings.put("hibernate.connection.driver_class", "org.postgresql.Driver");
    settings.put("hibernate.connection.url", "jdbc:postgresql://localhost:5432/alen_db");
    settings.put("hibernate.connection.username", "user");
    settings.put("hibernate.connection.password", "pass");

    settings.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
    settings.put("hibernate.hbm2ddl.auto", "update");

    settings.put("hibernate.show_sql", true);
    settings.put("hibernate.format_sql", true);

    //settings.put("hibernate.archive.autodetection", "class");

    StandardServiceRegistry registry =
            new StandardServiceRegistryBuilder()
                    .applySettings(settings)
                    .build();

    Metadata metadata = new MetadataSources(registry)
            .addAnnotatedClass(Cargo.class)
            .addAnnotatedClass(Company.class)
            .addAnnotatedClass(Delivery.class)
            .addAnnotatedClass(Driver.class)
            .addAnnotatedClass(DriverLicense.class)
            .addAnnotatedClass(Vehicle.class)
            .addAnnotatedClass(Client.class)
            .buildMetadata();

    return metadata.buildSessionFactory();
  }

  public static SessionFactory getSessionFactory() {
    return sessionFactory;
  }

  public static void shutdown() {
    sessionFactory.close();
    System.out.println("Closing Session Factory");
  }
}

