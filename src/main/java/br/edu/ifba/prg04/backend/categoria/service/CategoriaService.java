package br.edu.ifba.prg04.backend.categoria.service;

import br.edu.ifba.prg04.backend.categoria.dao.CategoriaDao;
import br.edu.ifba.prg04.backend.categoria.dto.CategoriaDto;
import br.edu.ifba.prg04.backend.categoria.entity.Categoria;
import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaDao categoriaDao;

    public List<CategoriaDto> listar(Usuario usuario) {
        return categoriaDao.findByUsuarioOrderByNome(usuario).stream().map(CategoriaDto::de).toList();
    }

    @Transactional
    public CategoriaDto criar(Usuario usuario, CategoriaDto dto) {
        return CategoriaDto.de(categoriaDao.save(new Categoria(usuario, dto.nome().trim())));
    }

    /** As missões da categoria apagada ficam sem categoria (SET NULL no banco). */
    @Transactional
    public void excluir(Usuario usuario, Long id) {
        categoriaDao.delete(categoriaDao.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada.")));
    }
}
