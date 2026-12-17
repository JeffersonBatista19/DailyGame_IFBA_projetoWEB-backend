package br.edu.ifba.prg04.backend.cenario.service;

import br.edu.ifba.prg04.backend.cenario.dao.CenarioDao;
import br.edu.ifba.prg04.backend.cenario.dto.CenarioDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Cenários que o usuário pode escolher (só os ativos). */
@Service
@RequiredArgsConstructor
public class CenarioService {

    private final CenarioDao cenarioDao;

    public List<CenarioDto> listarAtivos() {
        return cenarioDao.findByAtivaTrueOrderByIdAsc().stream().map(CenarioDto::de).toList();
    }
}
