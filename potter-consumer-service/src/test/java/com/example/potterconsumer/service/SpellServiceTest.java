package com.example.potterconsumer.service;

import com.example.potterconsumer.client.PotterApiClient;
import com.example.potterconsumer.client.SpellPerformerClient;
import com.example.potterconsumer.dto.PerformSpellRequestDto;
import com.example.potterconsumer.dto.PerformSpellResultDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpellServiceTest {

    private final SpellPerformerClient performer = mock(SpellPerformerClient.class);
    private final SpellService service = new SpellService(mock(PotterApiClient.class), performer);

    @Test
    void performSpellTrimsAndDelegatesToClient() {
        PerformSpellResultDto ok = new PerformSpellResultDto("SUCCESS", "done");
        when(performer.perform(new PerformSpellRequestDto("Lumos", "Light"))).thenReturn(ok);
        assertEquals(ok, service.performSpell(new PerformSpellRequestDto(" Lumos ", " Light ")));
    }

    @Test
    void performSpellDefaultsMissingDescriptionToEmpty() {
        service.performSpell(new PerformSpellRequestDto("Lumos", null));
        verify(performer).perform(new PerformSpellRequestDto("Lumos", ""));
    }

    @Test
    void performSpellRejectsMissingName() {
        assertThrows(InvalidSpellRequestException.class, () -> service.performSpell(null));
        assertThrows(InvalidSpellRequestException.class, () -> service.performSpell(new PerformSpellRequestDto("  ", "x")));
        verify(performer, never()).perform(any());
    }

    @Test
    void performSpellRefusesUnforgivableCurses() {
        for (String name : new String[] {"Avada Kedavra", " crucio ", "IMPERIO"}) {
            assertThrows(ForbiddenSpellException.class, () -> service.performSpell(new PerformSpellRequestDto(name, "x")));
        }
        verify(performer, never()).perform(any());
    }
}
