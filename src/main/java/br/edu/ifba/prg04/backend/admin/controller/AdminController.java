package br.edu.ifba.prg04.backend.admin.controller;

import br.edu.ifba.prg04.backend.admin.dto.EstatisticasDto;
import br.edu.ifba.prg04.backend.admin.service.AdminService;
import br.edu.ifba.prg04.backend.cenario.dto.CenarioDto;
import br.edu.ifba.prg04.backend.conquista.dto.ConquistaDto;
import br.edu.ifba.prg04.backend.mensagem.dto.MensagemDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Área do ADMIN: conteúdo do jogo e números gerais.
 * O AuthInterceptor barra quem não é ADMIN em todo caminho que começa com /admin.
 *
 *   /admin/conquistas  /admin/mensagens  /admin/cenarios   → GET, POST, PUT /{id}, DELETE /{id}
 *   /admin/estatisticas                                    → GET
 */
@RestController
@RequestMapping(path = "/admin", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ---- Conquistas
    @GetMapping("/conquistas")
    public ResponseEntity<List<ConquistaDto>> listarConquistas() {
        return ResponseEntity.ok(adminService.listarConquistas());
    }

    @PostMapping(path = "/conquistas", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConquistaDto> criarConquista(@RequestBody @Valid ConquistaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.salvarConquista(null, dto));
    }

    @PutMapping(path = "/conquistas/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConquistaDto> editarConquista(@PathVariable Long id, @RequestBody @Valid ConquistaDto dto) {
        return ResponseEntity.ok(adminService.salvarConquista(id, dto));
    }

    @DeleteMapping("/conquistas/{id}")
    public ResponseEntity<Void> excluirConquista(@PathVariable Long id) {
        adminService.excluirConquista(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Mensagens
    @GetMapping("/mensagens")
    public ResponseEntity<List<MensagemDto>> listarMensagens() {
        return ResponseEntity.ok(adminService.listarMensagens());
    }

    @PostMapping(path = "/mensagens", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MensagemDto> criarMensagem(@RequestBody @Valid MensagemDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.salvarMensagem(null, dto));
    }

    @PutMapping(path = "/mensagens/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MensagemDto> editarMensagem(@PathVariable Long id, @RequestBody @Valid MensagemDto dto) {
        return ResponseEntity.ok(adminService.salvarMensagem(id, dto));
    }

    @DeleteMapping("/mensagens/{id}")
    public ResponseEntity<Void> excluirMensagem(@PathVariable Long id) {
        adminService.excluirMensagem(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Cenários
    @GetMapping("/cenarios")
    public ResponseEntity<List<CenarioDto>> listarCenarios() {
        return ResponseEntity.ok(adminService.listarCenarios());
    }

    @PostMapping(path = "/cenarios", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CenarioDto> criarCenario(@RequestBody @Valid CenarioDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.salvarCenario(null, dto));
    }

    @PutMapping(path = "/cenarios/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CenarioDto> editarCenario(@PathVariable Long id, @RequestBody @Valid CenarioDto dto) {
        return ResponseEntity.ok(adminService.salvarCenario(id, dto));
    }

    @DeleteMapping("/cenarios/{id}")
    public ResponseEntity<Void> excluirCenario(@PathVariable Long id) {
        adminService.excluirCenario(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Números gerais
    @GetMapping("/estatisticas")
    public ResponseEntity<EstatisticasDto> estatisticas() {
        return ResponseEntity.ok(adminService.estatisticas());
    }
}
