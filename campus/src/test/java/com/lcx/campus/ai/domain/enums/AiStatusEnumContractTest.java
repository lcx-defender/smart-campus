package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiStatusEnumContractTest {

    @Test
    void aiStatusEnumsUseExplicitUniqueIntegerCodes() throws Exception {
        assertEnumContract(KnowledgeBaseStatus.class, List.of(0, 1, 2));
        assertEnumContract(KnowledgeDocumentStatus.class, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
        assertEnumContract(KnowledgeIngestionStage.class, List.of(0, 1, 2, 3, 4, 5, 6));
        assertEnumContract(KnowledgeJobStatus.class, List.of(0, 1, 2, 3, 4));
        assertEnumContract(AiConversationStatus.class, List.of(0, 1, 2));
        assertEnumContract(AiMessageStatus.class, List.of(0, 1, 2, 3, 4));
    }

    @Test
    void unknownOrNullCodesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> KnowledgeBaseStatus.fromCode(99));
        assertThrows(IllegalArgumentException.class, () -> KnowledgeBaseStatus.fromCode(null));
    }

    private <E extends Enum<E> & IntegerCodeEnum> void assertEnumContract(
            Class<E> enumType, List<Integer> expectedCodes) throws Exception {
        Field codeField = enumType.getDeclaredField("code");
        Method getCode = enumType.getMethod("getCode");
        Method fromCode = enumType.getMethod("fromCode", Integer.class);

        assertEquals(Integer.class, codeField.getType());
        assertEquals(Integer.class, getCode.getReturnType());
        assertEquals(enumType, fromCode.getReturnType());

        List<Integer> actualCodes = Arrays.stream(enumType.getEnumConstants())
                .map(IntegerCodeEnum::getCode)
                .toList();
        assertEquals(expectedCodes, actualCodes);
        assertEquals(actualCodes.size(), actualCodes.stream().distinct().count());

        for (E enumValue : enumType.getEnumConstants()) {
            assertEquals(enumValue, fromCode.invoke(null, enumValue.getCode()));
        }
        assertTrue(IntegerCodeEnum.class.isAssignableFrom(enumType));
    }
}
