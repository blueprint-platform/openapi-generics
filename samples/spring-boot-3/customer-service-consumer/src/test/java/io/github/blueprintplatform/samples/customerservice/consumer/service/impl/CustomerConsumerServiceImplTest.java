package io.github.blueprintplatform.samples.customerservice.consumer.service.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import io.github.blueprintplatform.samples.customerservice.consumer.service.client.CustomerServiceClient;
import org.junit.jupiter.api.Test;

class CustomerConsumerServiceImplTest {

  @Test
  void delegatesDeletionToCustomerServiceClient() {
    CustomerServiceClient client = mock(CustomerServiceClient.class);

    new CustomerConsumerServiceImpl(client).deleteCustomer(42);

    verify(client).deleteCustomer(42);
  }
}
