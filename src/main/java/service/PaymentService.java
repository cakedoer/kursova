package service;

import dao.ClientDao;
import dao.DeliveryDao;
import dto.PaymentRequest;
import entity.Client;
import entity.Delivery;
import entity.enums.DeliveryPaymentStatus;
import entity.enums.DeliveryStatus;
import exceptions.BusinessError;
import exceptions.MissingEntityException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class PaymentService {

  private final DeliveryDao deliveryDao;
  private final ClientDao clientDao;

  public void pay(PaymentRequest paymentRequest) {
    var client = clientDao.findById(paymentRequest.customerId())
            .orElseThrow(() -> new MissingEntityException(paymentRequest.customerId(), Client.class));

    var delivery = deliveryDao.findById(paymentRequest.deliveryId())
            .orElseThrow(() -> new MissingEntityException(paymentRequest.deliveryId(), Delivery.class));


    // fictional call to payment provider :)

    if(delivery.getPaymentStatus().equals(DeliveryPaymentStatus.PAID)) {
      throw new BusinessError("Delivery already paid");
    }

    delivery.setPaymentStatus(DeliveryPaymentStatus.PAID);
    deliveryDao.update(delivery);
  }


}
