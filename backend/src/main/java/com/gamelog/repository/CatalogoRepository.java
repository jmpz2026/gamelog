package com.gamelog.repository;

import com.gamelog.model.JuegoCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CatalogoRepository extends JpaRepository<JuegoCatalogo, Long> {

    List<JuegoCatalogo> findAllByOrderByTituloAsc();
}
