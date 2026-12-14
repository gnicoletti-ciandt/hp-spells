package com.example.potterconsumer.controller;

import com.example.potterconsumer.dto.PerformSpellRequestDto;
import com.example.potterconsumer.dto.PerformSpellResultDto;
import com.example.potterconsumer.dto.SpellDto;
import com.example.potterconsumer.service.SpellService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SpellController {

    private final SpellService spellService;

    public SpellController(SpellService spellService) {
        this.spellService = spellService;
    }

    @GetMapping("/spell")
    public SpellDto getSpell(@RequestParam(required = false) String name) {
        return spellService.getSpell(name);
    }

    @GetMapping("/spells")
    public List<SpellDto> listSpells() {
        return spellService.listSpells();
    }

    @PostMapping("/spell/perform")
    public PerformSpellResultDto performSpell(@RequestBody(required = false) PerformSpellRequestDto request) {
        return spellService.performSpell(request);
    }
}
