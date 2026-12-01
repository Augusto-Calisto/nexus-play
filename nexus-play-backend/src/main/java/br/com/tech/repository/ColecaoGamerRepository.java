package br.com.tech.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.tech.entity.ColecaoGamer;

public interface ColecaoGamerRepository extends JpaRepository<ColecaoGamer, Integer> {
	List<ColecaoGamer> findByUsuarioIdOrderByNomeAsc(String usuarioId);

	@Query(value ="SELECT cg FROM ColecaoGamer cg WHERE cg.usuario.id = :usuarioId")
	Page<ColecaoGamer> buscarColecoesUsuarioId(@Param(value = "usuarioId") String usuarioId, Pageable pageable);

	@Query(value = "SELECT cg FROM ColecaoGamer cg JOIN cg.jogos j WHERE j.id = :jogoId AND cg.usuario.id = :usuarioId")
	List<ColecaoGamer> buscarColecoesGamerContemJogoIdUsuarioId(@Param(value="jogoId") int idJogo, @Param(value="usuarioId") String idUsuario);
}