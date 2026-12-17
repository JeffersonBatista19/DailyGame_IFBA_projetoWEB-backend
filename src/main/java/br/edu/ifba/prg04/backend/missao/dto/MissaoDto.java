package br.edu.ifba.prg04.backend.missao.dto;

import br.edu.ifba.prg04.backend.missao.entity.Missao;
import br.edu.ifba.prg04.backend.missao.entity.Passo;
import br.edu.ifba.prg04.backend.missao.entity.Tipo;

import java.time.LocalDate;
import java.util.List;

/**
 * Missão como a API devolve. "tipo" já vem calculado (MAIN ou SIDE),
 * "escolhaManual" diz se foi a pessoa que escolheu e "vencendo" avisa que o prazo é hoje ou já passou.
 */
public record MissaoDto(Long id, String titulo, Long categoriaId, String categoria, LocalDate prazo, int impacto,
                        Tipo tipo, boolean escolhaManual, boolean vencendo, LocalDate concluidaEm, int xpPrevisto,
                        List<PassoDto> passos) {

    public static MissaoDto de(Missao m, boolean main, boolean vencendo, List<Passo> passos) {
        Tipo tipo = m.getConcluidaEm() != null ? m.getTipoConcluida() : (main ? Tipo.MAIN : Tipo.SIDE);
        return new MissaoDto(m.getId(), m.getTitulo(),
                m.getCategoria() == null ? null : m.getCategoria().getId(),
                m.getCategoria() == null ? null : m.getCategoria().getNome(),
                m.getPrazo(), m.getImpacto(), tipo, m.getForcado() != null, vencendo, m.getConcluidaEm(),
                tipo == Tipo.MAIN ? 30 : 15, passos.stream().map(PassoDto::de).toList());
    }
}
