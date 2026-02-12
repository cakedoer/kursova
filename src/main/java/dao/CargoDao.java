package dao;

import entity.Cargo;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class CargoDao {

  private static final Logger log = LoggerFactory.getLogger(CargoDao.class);

  public Cargo save(Cargo cargo) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      session.persist(cargo);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving cargo {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return cargo;
  }

  public List<Cargo> findAll() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Cargo", Cargo.class).getResultList();
    } catch (Exception e) {
      log.error("Error while retrieving all cargo: {}", e.getMessage());
      return Collections.emptyList();
    }
  }

  public Optional<Cargo> findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return Optional.of(session.find(Cargo.class, id));
    } catch (Exception e) {
      log.error("Error while finding cargo by id {}: {}", id, e.getMessage());
      return Optional.empty();
    }
  }

  public void update(Cargo cargo) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      session.merge(cargo);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while updating cargo: {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }
    }
  }

}
