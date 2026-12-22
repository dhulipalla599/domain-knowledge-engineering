package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.CustomerVersion;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.VersionStatus;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract.CustomerRow;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.CustomerVersionRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.DimensionService.Change;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

class DimensionServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 21);

    private final CustomerVersionRepository versions = mock(CustomerVersionRepository.class);
    private final DimensionService service = new DimensionService(versions, mock(ApplicationEventPublisher.class));

    @Test
    void regionChangeClosesTheOpenVersionAndStartsANewOneWithoutAGap() {
        CustomerVersion open = existing(CustomerVersion.first("C-1", "Ann", "ann@example.com", "North", "GOLD"));

        assertThat(service.apply(new CustomerRow("C-1", "Ann", "ann@example.com", "South", "GOLD"), DAY))
                .isEqualTo(Change.VERSIONED);

        ArgumentCaptor<CustomerVersion> saved = ArgumentCaptor.forClass(CustomerVersion.class);
        verify(versions).save(saved.capture());
        assertThat(open.getStatus()).isEqualTo(VersionStatus.EXPIRED);
        assertThat(open.getRegion()).isEqualTo("North");
        assertThat(open.getValidTo()).isEqualTo(DAY).isEqualTo(saved.getValue().getValidFrom());
        assertThat(saved.getValue().getRegion()).isEqualTo("South");
        assertThat(saved.getValue().getStatus()).isEqualTo(VersionStatus.CURRENT);
    }

    @Test
    void emailChangeOverwritesInPlace() {
        CustomerVersion open = existing(CustomerVersion.first("C-1", "Ann", "old@example.com", "North", "GOLD"));

        assertThat(service.apply(new CustomerRow("C-1", "Ann", "new@example.com", "North", "GOLD"), DAY))
                .isEqualTo(Change.CORRECTED);

        assertThat(open.getEmail()).isEqualTo("new@example.com");
        assertThat(open.getStatus()).isEqualTo(VersionStatus.CURRENT);
        verify(versions, never()).save(any());
    }

    @Test
    void placeholderIsCompletedInPlace() {
        CustomerVersion open = existing(CustomerVersion.inferred("C-1"));

        assertThat(service.apply(new CustomerRow("C-1", "Ann", "ann@example.com", "North", "GOLD"), DAY))
                .isEqualTo(Change.COMPLETED);

        assertThat(open.getRegion()).isEqualTo("North");
        assertThat(open.getStatus()).isEqualTo(VersionStatus.CURRENT);
    }

    @Test
    void expiredVersionCannotBeSupersededAgain() {
        CustomerVersion version = CustomerVersion.first("C-1", "Ann", "ann@example.com", "North", "GOLD");
        version.supersede("South", "GOLD", DAY);

        assertThatThrownBy(() -> version.supersede("East", "GOLD", DAY.plusDays(1)))
                .isInstanceOf(IllegalStateException.class);
    }

    private CustomerVersion existing(CustomerVersion version) {
        when(versions.findByCustomerIdOrderByValidFrom("C-1")).thenReturn(List.of(version));
        return version;
    }
}
