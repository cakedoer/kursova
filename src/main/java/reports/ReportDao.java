package reports;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.NativeQuery;
import util.HibernateUtil;

public class ReportDao {
  private static final String WEEKLY_EARNINGS_RANKING =
"""
      SELECT c.id, count(d), sum(d.price) FROM company c
      LEFT JOIN delivery d ON d.company_id = c.id AND d.createdate >= NOW() - interval '7 days' AND COALESCE(payment_status, '') = 'PAID'
      GROUP BY c.id
      ORDER BY SUM(d.price)
""";

  private static final String COMPANY_EMPLOYEE_REPORT =
      """
    select d.id, d."name" , d.wage, dl.allowedanimals , dl.allowedflammable,
    dl.allowedfood , dl.maxallowedcargo , dl.maxallowedpassengers from driver d
    inner join driver_license dl on dl.id = d.driverlicense_id
    where d.company_id = ?
    order by d.wage  desc;
 """;

  private static final String WEEKLY_DELIVERY_BY_DESTINATION_REPORT =
"""
    select d.destinationaddress, count(1) from delivery d
    where d.createdate >= NOW() - interval '7 days'
    group by d.destinationaddress
""";

  private static final String DELIVERIES_PER_RIVER_REPORT =
"""
    select dr.id, count(de), sum(de.price) from driver dr
    left join delivery de on de.driver_id  = dr.id AND payment_status = 'PAID'
    group by dr.id
""";

  public List<DeliveriesPerDriver> getDeliveriesPerDriver() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      NativeQuery<Object[]> query =
              session.createNativeQuery(DELIVERIES_PER_RIVER_REPORT, Object[].class);

      return query.getResultList().stream()
          .map(
              row -> {
                var driverId = ((Number) row[0]).longValue();
                var deliveryCount = ((Number) row[1]).intValue();
                var totalMoney = row[1] != null ? (Double) row[1] : 0.0;

                return new DeliveriesPerDriver(driverId, deliveryCount, totalMoney);
              })
          .toList();
    }
  }

  public List<WeeklyEarning> getWeeklyEarningsRanking() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      NativeQuery<Object[]> query =
          session.createNativeQuery(WEEKLY_EARNINGS_RANKING, Object[].class);

      return query.getResultList().stream()
          .map(
              row -> {
                var companyId = ((Number) row[0]).longValue();
                var deliveryCount = ((Number) row[1]).intValue();
                var totalMoney = row[2] != null ? (Double) row[2] : 0.0;

                return new WeeklyEarning(companyId, deliveryCount, totalMoney);
              })
          .toList();
    }
  }

  public List<EmployeeReport> getCompanyEmployeeReport(Long companyId) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      NativeQuery<Object[]> query =
          session.createNativeQuery(COMPANY_EMPLOYEE_REPORT, Object[].class);
      query.setParameter("companyId", companyId);

      return query.getResultList().stream()
          .map(
              row ->
                  new EmployeeReport(
                      ((Number) row[0]).longValue(),
                      (String) row[1],
                      (Double) row[2],
                      (Boolean) row[3],
                      (Boolean) row[4],
                      (Boolean) row[5],
                      row[6] != null ? ((Number) row[6]).intValue() : null,
                      row[7] != null ? ((Number) row[7]).intValue() : null))
          .toList();
    }
  }

  public List<DeliveryDestination> getWeeklyDeliveryByDestination() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      NativeQuery<Object[]> query =
          session.createNativeQuery(WEEKLY_DELIVERY_BY_DESTINATION_REPORT, Object[].class);

      return query.getResultList().stream()
          .map(row -> new DeliveryDestination((String) row[0], ((Number) row[1]).longValue()))
          .toList();
    }
  }
}
