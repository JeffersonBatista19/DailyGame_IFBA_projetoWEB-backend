package br.edu.ifba.prg04.backend.mensagem.service;

import br.edu.ifba.prg04.backend.mensagem.dao.MensagemDao;
import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.entity.Mensagem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Sorteia uma mensagem de motivação ativa e troca os {campos} pelos valores reais. */
@Service
@RequiredArgsConstructor
public class MensagemService {

    private final MensagemDao mensagemDao;

    public String montar(Gatilho gatilho, Map<String, Object> valores) {
        List<Mensagem> opcoes = mensagemDao.findByGatilhoAndAtivaTrue(gatilho);
        if (opcoes.isEmpty()) {
            return null;
        }
        String texto = opcoes.get(ThreadLocalRandom.current().nextInt(opcoes.size())).getTexto();
        for (Map.Entry<String, Object> v : valores.entrySet()) {
            texto = texto.replace("{" + v.getKey() + "}", String.valueOf(v.getValue()));
        }
        return texto;
    }
}
