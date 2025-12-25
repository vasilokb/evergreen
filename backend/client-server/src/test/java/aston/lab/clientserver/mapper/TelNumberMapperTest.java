package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.TelNumber;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TelNumberMapperTest {

    private final TelNumberMapper mapper = Mappers.getMapper(TelNumberMapper.class);

    @Test
    void toEntity_ShouldMapClientAndNumber() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .nameClient("Test client")
                .build();

        String number = "1234567890";

        TelNumber telNumber = mapper.toEntity(client, number);

        assertNotNull(telNumber);
        assertNull(telNumber.getId(), "id должен игнорироваться маппером");
        assertEquals(number, telNumber.getNumber());
        assertEquals(client, telNumber.getClient());
    }

    @Test
    void toListEntity_WithValidList_ShouldReturnMappedList() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .nameClient("Test client")
                .build();

        List<String> numbers = Arrays.asList("111", "222", "333");

        List<TelNumber> telNumbers = mapper.toListEntity(client, numbers);

        assertNotNull(telNumbers);
        assertEquals(3, telNumbers.size());
        assertEquals("111", telNumbers.get(0).getNumber());
        assertEquals("222", telNumbers.get(1).getNumber());
        assertEquals("333", telNumbers.get(2).getNumber());
        assertTrue(telNumbers.stream().allMatch(t -> t.getClient().equals(client)));
    }

    @Test
    void toListEntity_WithNullList_ShouldReturnEmptyList() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .build();

        List<TelNumber> telNumbers = mapper.toListEntity(client, null);

        assertNotNull(telNumbers);
        assertTrue(telNumbers.isEmpty());
    }

    @Test
    void toListEntity_WithEmptyList_ShouldReturnEmptyList() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .build();

        List<TelNumber> telNumbers = mapper.toListEntity(client, Collections.emptyList());

        assertNotNull(telNumbers);
        assertTrue(telNumbers.isEmpty());
    }

}
