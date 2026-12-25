package io.github.blueprintplatform.samples.generationcoverage;

import io.github.blueprintplatform.contracts.customer.CustomerDto;
import io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse;
import io.github.blueprintplatform.openapi.generics.contract.paging.Page;
import io.github.blueprintplatform.samples.generationcoverage.customer.api.CustomerControllerApi;
import io.github.blueprintplatform.samples.generationcoverage.customer.dto.ServiceResponseCustomerDto;
import io.github.blueprintplatform.samples.generationcoverage.customer.dto.ServiceResponsePageCustomerDto;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.api.AsyncPayloadControllerApi;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.api.ScalarPayloadControllerApi;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponseCoverageStatus;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponseListTypeSummaryDto;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponsePageCoverageStatus;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponsePageTypeSummaryDto;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponseString;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.ServiceResponseWindowTypeSummaryDto;
import io.github.blueprintplatform.samples.generationcoverage.serviceresponse.dto.TypeSummaryDto;
import io.github.blueprintplatform.samples.typecoverage.contract.CoverageState;
import java.util.List;

/**
 * Compile-time proof that both OpenAPI Generator executions contributed isolated, usable API and
 * model source trees to the same Maven module.
 *
 * <p>The selected types intentionally cover representative contract shapes rather than every
 * generated class:
 *
 * <ul>
 *   <li>customer API and same-name BYOC in direct and paged wrappers
 *   <li>different-name BYOC in direct and paged wrappers, plus a mapped ordinary DTO property
 *   <li>service-response API
 *   <li>scalar, list, page, and application-owned container wrappers
 *   <li>async-controller-generated API surface
 * </ul>
 */
public final class MultiSpecGenerationProbe {

  private MultiSpecGenerationProbe() {}

  public static List<Class<?>> generatedTypes() {
    Class<? extends ServiceResponse<CustomerDto>> directCustomer = ServiceResponseCustomerDto.class;
    Class<? extends ServiceResponse<Page<CustomerDto>>> pagedCustomers =
        ServiceResponsePageCustomerDto.class;
    Class<? extends ServiceResponse<CoverageState>> directStatus =
        ServiceResponseCoverageStatus.class;
    Class<? extends ServiceResponse<Page<CoverageState>>> pagedStatuses =
        ServiceResponsePageCoverageStatus.class;

    return List.of(
        CustomerControllerApi.class,
        directCustomer,
        pagedCustomers,
        ScalarPayloadControllerApi.class,
        AsyncPayloadControllerApi.class,
        directStatus,
        pagedStatuses,
        ServiceResponseString.class,
        ServiceResponseListTypeSummaryDto.class,
        ServiceResponsePageTypeSummaryDto.class,
        ServiceResponseWindowTypeSummaryDto.class);
  }

  public static CoverageState summaryStatus(TypeSummaryDto summary) {
    return summary.getStatus();
  }
}
