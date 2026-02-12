package dao;

import entity.Delivery;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

public class DeliveryDao {

  private static final Logger log = LoggerFactory.getLogger(DeliveryDao.class);

  public Delivery save(Delivery delivery) {
    Transaction transaction = null;
    Delivery managedDelivery = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession() ) {

      transaction = session.beginTransaction();
      managedDelivery = session.merge(delivery);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while saving delivery {}", e.getMessage());

      if (transaction != null ) {
        transaction.rollback();
      }

      return null;
    }

    return managedDelivery;
  }

  public Optional<Delivery> findById(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      var result = session.find(Delivery.class, id);
      return Optional.ofNullable(result);
    } catch (Exception e) {
      log.error("Error while finding driver by id {}: {}", id, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public void update(Delivery delivery) {
    Transaction transaction = null;

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction();
      session.merge(delivery);
      transaction.commit();

    } catch (Exception e) {
      log.error("Error while updating delivery: {}", e.getMessage());

      if (transaction != null) {
        transaction.rollback();
      }

      throw new RuntimeException(e);
    }
  }

}
