package br.edu.ifba.prg04.backend.categoria.dao;

import br.edu.ifba.prg04.backend.categoria.entity.Categoria;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaDao extends JpaRepository<Categoria, Long> {

    List<Categoria> findByUsuarioOrderByNome(Usuario usuario);

    Optional<Categoria> findByIdAndUsuario(Long id, Usuario usuario);
}
