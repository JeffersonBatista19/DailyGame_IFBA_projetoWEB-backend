package br.edu.ifba.prg04.backend.auth.service;

import br.edu.ifba.prg04.backend.auth.dto.LoginRequestDto;
import br.edu.ifba.prg04.backend.auth.dto.LoginResponseDto;
import br.edu.ifba.prg04.backend.auth.dto.PerfilDto;
import br.edu.ifba.prg04.backend.auth.dto.RegistroRequestDto;
import br.edu.ifba.prg04.backend.infrastructure.exception.ForbiddenException;
import br.edu.ifba.prg04.backend.infrastructure.exception.UnauthorizedException;
import br.edu.ifba.prg04.backend.infrastructure.security.TokenService;
import br.edu.ifba.prg04.backend.personagem.dto.PersonagemDto;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import br.edu.ifba.prg04.backend.usuario.service.UsuarioIService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Login, cadastro e perfil de quem está logado. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioIDao usuarioDao;
    private final UsuarioIService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final PersonagemService personagemService;

    public LoginResponseDto login(LoginRequestDto dto) {
        Usuario usuario = usuarioDao.findByEmail(dto.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(dto.senha(), u.getSenha()))
                .orElseThrow(() -> new UnauthorizedException("E-mail ou senha inválidos."));
        if ("Inativo".equals(usuario.getStatus())) {
            throw new ForbiddenException("Conta inativa. Fale com o administrador.");
        }
        return new LoginResponseDto(tokenService.criar(usuario.getId()), perfil(usuario.getId()));
    }

    /** Cadastro pelo site: sempre cria um usuário comum (USER). Admin só é criado por outro admin. */
    public LoginResponseDto registrar(RegistroRequestDto dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(dto.email());
        usuario.setSenha(dto.senha());
        usuario.setStatus("Ativo");
        usuario.setPapel(Papel.USER);
        usuarioService.save(usuario);
        return login(new LoginRequestDto(dto.email(), dto.senha()));
    }

    public void logout(String token) {
        tokenService.remover(token);
    }

    public PerfilDto perfil(Long usuarioId) {
        Usuario u = usuarioDao.findById(usuarioId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado."));
        return new PerfilDto(u.getId(), u.getNome(), u.getEmail(), u.getPapel(),
                u.getCenario() == null ? null : u.getCenario().getId(),
                PersonagemDto.de(personagemService.buscar(u)));
    }
}
