package dao;

import entity.Client;
import entity.Company;
import entity.Delivery;
import entity.Driver;
import entity.Vehicle;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

@Slf4j
public class DeletionDao {
  public void deleteCompanyById(Long id) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      var company = session.find(Company.class, id);

      Query<Driver> driverQuery =
          session.createQuery("FROM Driver WHERE company = :c", Driver.class);
      driverQuery.setParameter("c", company);
      var drivers = driverQuery.getResultList();

      Query<Vehicle> vehicleQuery =
          session.createQuery("FROM Vehicle WHERE company = :c", Vehicle.class);
      vehicleQuery.setParameter("c", company);
      var vehicles = vehicleQuery.getResultList();

      Query<Delivery> deliveryQuery =
          session.createQuery("FROM Delivery WHERE company = :c", Delivery.class);
      deliveryQuery.setParameter("c", company);
      var deliveries = deliveryQuery.getResultList();

      for (var d : deliveries) {
        d.setCompany(null);
        d.setDriver(null);
        d.setVehicle(null);
        session.persist(d);
      }

      for (var v : vehicles) {
        session.remove(v);
      }

      for (var driver : drivers) {
        session.remove(driver);
      }

      session.remove(company);

      transaction.commit();
    } catch (Exception e) {
      log.error("Error while deleting company {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

  public void deleteClientById(Long id) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      var client = session.find(Client.class, id);

      Query<Delivery> deliveryQuery =
          session.createQuery("FROM Delivery WHERE client = :c", Delivery.class);
      deliveryQuery.setParameter("c", client);
      var deliveries = deliveryQuery.getResultList();

      for (var d : deliveries) {
        d.setClient(null);
        session.persist(d);
      }

      session.remove(client);

      transaction.commit();
    } catch (Exception e) {
      log.error("Error while deleting client {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

  public void deleteDriverById(Long id) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      var driver = session.find(Driver.class, id);

      Query<Delivery> deliveryQuery =
              session.createQuery("FROM Delivery WHERE driver = :c", Delivery.class);
      deliveryQuery.setParameter("c", driver);
      var deliveries = deliveryQuery.getResultList();

      for (var d : deliveries) {
        d.setDriver(null);
        session.persist(d);
      }

      session.remove(driver);

      transaction.commit();
    } catch (Exception e) {
      log.error("Error while deleting driver {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

  public void deleteVehicleById(Long id) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      var vehicle = session.find(Vehicle.class, id);

      Query<Delivery> deliveryQuery =
              session.createQuery("FROM Delivery WHERE vehicle = :c", Delivery.class);
      deliveryQuery.setParameter("c", vehicle);
      var deliveries = deliveryQuery.getResultList();

      for (var d : deliveries) {
        d.setVehicle(null);
        session.persist(d);
      }

      session.remove(vehicle);

      transaction.commit();
    } catch (Exception e) {
      log.error("Error while deleting vehicle {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }
}
