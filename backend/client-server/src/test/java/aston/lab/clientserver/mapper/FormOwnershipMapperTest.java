package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.dto.response.FormOwnershipDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class FormOwnershipMapperTest {

    private final FormOwnershipMapper mapper = Mappers.getMapper(FormOwnershipMapper.class);

    @Test
    void formOwnershipDto_ShouldMapAllFields() {
        UUID id = UUID.randomUUID();
        FormOwnership formOwnership = FormOwnership.builder()
                .id(id)
                .fullName("Общество с ограниченной ответственностью")
                .name("ООО")
                .build();

        FormOwnershipDto dto = mapper.formOwnershipDto(formOwnership);

        assertNotNull(dto);
        assertEquals(id.toString(), dto.getId());
        assertEquals("Общество с ограниченной ответственностью", dto.getFullName());
        assertEquals("ООО", dto.getName());
    }

    @Test
    void formOwnershipDto_WithNullEntity_ShouldReturnNull() {
        FormOwnershipDto dto = mapper.formOwnershipDto(null);

        assertNull(dto);
    }

    @Test
    void mapFormOwnershipId_ShouldReturnEntityWithIdOnly() {
        UUID id = UUID.randomUUID();

        FormOwnership entity = mapper.mapFormOwnershipId(id);

        assertNotNull(entity);
        assertEquals(id, entity.getId());
        assertNull(entity.getFullName());
        assertNull(entity.getName());
    }

}
